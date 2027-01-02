package br.com.clinicaintegrada.consulta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;
import br.com.clinicaintegrada.consulta.domain.StatusConsulta;
import br.com.clinicaintegrada.infrastructure.InMemoryConsultaRepository;
import br.com.clinicaintegrada.infrastructure.InMemoryMedicoRepository;
import br.com.clinicaintegrada.infrastructure.InMemoryPacienteRepository;
import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;
import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/** Testa a escrita na agenda sem iniciar o Spring ou acessar o PostgreSQL. */
class CadastroConsultaServiceTest {

    private final ConsultaRepository consultas = new InMemoryConsultaRepository();
    private final PacienteRepository pacientes = new InMemoryPacienteRepository();
    private final MedicoRepository medicos = new InMemoryMedicoRepository();
    private final CadastroConsultaService cadastroService = new CadastroConsultaService(consultas, pacientes, medicos);

    private final LocalDateTime horario = LocalDateTime.now().plusDays(1).withNano(123456000);
    private final Paciente paciente = new Paciente(UUID.randomUUID(), "Ana Silva");
    private final Medico medico = new Medico("João Souza", "123", "SP",
            "Cardiologia", "11999999999", "joao@example.com");

    @BeforeEach
    void setUp() {
        // Cada teste começa com um paciente e um médico ativo, sem horário reservado.
        pacientes.salvar(paciente);
        medicos.salvar(medico);
    }

    @Test
    void deveAgendarConsultaParaPacienteEMedicoCadastrados() {
        Consulta consulta = cadastroService.agendar(paciente.getId(), medico.getId(), horario, "Retorno");

        assertNotNull(consulta.getId());
        Consulta salva = consultas.buscarPorId(consulta.getId()).orElseThrow();
        assertEquals(paciente.getId(), salva.getPacienteId());
        assertEquals(medico.getId(), salva.getMedicoId());
        assertEquals(horario, salva.getDataHora());
        assertEquals(StatusConsulta.AGENDADA, salva.getStatus());
        assertEquals("Retorno", salva.getObservacoes());
    }

    @Test
    void deveRejeitarOutroPacienteNoMesmoHorarioDoMedico() {
        Paciente outro = pacientes.salvar(new Paciente(UUID.randomUUID(), "Maria Souza"));
        cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);

        // Mesmo com nanossegundos diferentes, as reservas ocupam o mesmo microssegundo.
        assertThrows(IllegalStateException.class, () ->
                cadastroService.agendar(outro.getId(), medico.getId(), horario.plusNanos(999), null));
        assertEquals(1, consultas.listarTodas().size());
    }

    @Test
    void devePermitirOMesmoHorarioParaMedicosDiferentes() {
        Medico outro = medicos.salvar(new Medico("Maria Souza", "456", "RJ",
                "Pediatria", "21988888888", "maria@example.com"));
        cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        cadastroService.agendar(paciente.getId(), outro.getId(), horario, null);

        assertEquals(2, consultas.listarTodas().size());
    }

    @Test
    void deveLiberarHorarioAposCancelamentoEPreservarHistorico() {
        Consulta original = cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        cadastroService.cancelar(original.getId());

        Consulta nova = cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);

        assertEquals(StatusConsulta.CANCELADA, consultas.buscarPorId(original.getId()).orElseThrow().getStatus());
        assertEquals(StatusConsulta.AGENDADA, nova.getStatus());
        assertEquals(2, consultas.listarTodas().size());
    }

    @Test
    void deveRegistrarRealizacaoSemManterReservaAgendada() {
        Consulta consulta = cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        cadastroService.realizar(consulta.getId());

        assertEquals(StatusConsulta.REALIZADA, consultas.buscarPorId(consulta.getId()).orElseThrow().getStatus());
        assertThrows(IllegalStateException.class, () -> cadastroService.cancelar(consulta.getId()));
        cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        assertEquals(2, consultas.listarTodas().size());
    }

    @Test
    void deveRejeitarMedicoInativo() {
        medico.inativar();
        medicos.salvar(medico);

        assertThrows(IllegalStateException.class, () ->
                cadastroService.agendar(paciente.getId(), medico.getId(), horario, null));
        assertTrue(consultas.listarTodas().isEmpty());
    }

    @Test
    void deveRejeitarPacienteInexistente() {
        assertThrows(NoSuchElementException.class, () ->
                cadastroService.agendar(UUID.randomUUID(), medico.getId(), horario, null));
        assertTrue(consultas.listarTodas().isEmpty());
    }

    @Test
    void deveRejeitarMedicoInexistente() {
        assertThrows(NoSuchElementException.class, () ->
                cadastroService.agendar(paciente.getId(), UUID.randomUUID(), horario, null));
        assertTrue(consultas.listarTodas().isEmpty());
    }

    @Test
    void deveIgnorarAPropriaConsultaAoAlterarSomenteObservacoes() {
        Consulta original = cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);

        Consulta atualizada = cadastroService.reagendar(original.getId(),
                paciente.getId(), medico.getId(), horario, "Retorno");

        assertEquals("Retorno", atualizada.getObservacoes());
        assertEquals(horario, atualizada.getDataHora());
        assertEquals(1, consultas.listarTodas().size());
    }

    @Test
    void deveReagendarPreservandoIdentidadeEDataDeCriacao() {
        Consulta original = cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        UUID id = original.getId();
        LocalDateTime criadoEm = original.getCriadoEm();
        Paciente outroPaciente = pacientes.salvar(new Paciente(UUID.randomUUID(), "Maria Souza"));
        Medico outroMedico = medicos.salvar(new Medico("Ana Oliveira", "456", "RJ",
                "Pediatria", "21988888888", "ana@example.com"));

        Consulta atualizada = cadastroService.reagendar(id, outroPaciente.getId(), outroMedico.getId(),
                horario.plusHours(1), "Primeira consulta");

        assertEquals(id, atualizada.getId());
        assertEquals(criadoEm, atualizada.getCriadoEm());
        assertEquals(outroPaciente.getId(), atualizada.getPacienteId());
        assertEquals(outroMedico.getId(), atualizada.getMedicoId());
        assertEquals(horario.plusHours(1), atualizada.getDataHora());
        assertEquals(StatusConsulta.AGENDADA, atualizada.getStatus());

        // O horário anterior deve ficar disponível para uma nova consulta.
        cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        assertEquals(2, consultas.listarTodas().size());
    }

    @Test
    void devePreservarReservaOriginalAoReagendarParaHorarioOcupado() {
        Consulta original = cadastroService.agendar(paciente.getId(), medico.getId(), horario, "Retorno");
        LocalDateTime ocupado = horario.plusHours(1);
        cadastroService.agendar(paciente.getId(), medico.getId(), ocupado, null);

        assertThrows(IllegalStateException.class, () -> cadastroService.reagendar(
                original.getId(), paciente.getId(), medico.getId(), ocupado.plusNanos(1), "Alteração"));

        Consulta preservada = consultas.buscarPorId(original.getId()).orElseThrow();
        assertEquals(horario, preservada.getDataHora());
        assertEquals("Retorno", preservada.getObservacoes());
    }

    @Test
    void deveValidarOsNovosVinculosAntesDeReagendar() {
        Consulta consulta = cadastroService.agendar(paciente.getId(), medico.getId(), horario, null);
        UUID id = consulta.getId();

        assertThrows(NoSuchElementException.class, () ->
                cadastroService.reagendar(id, UUID.randomUUID(), medico.getId(), horario, null));
        assertThrows(NoSuchElementException.class, () ->
                cadastroService.reagendar(id, paciente.getId(), UUID.randomUUID(), horario, null));

        medico.inativar();
        assertThrows(IllegalStateException.class, () ->
                cadastroService.reagendar(id, paciente.getId(), medico.getId(), horario.plusHours(1), null));
        assertEquals(horario, consulta.getDataHora());
    }

    @Test
    void deveRejeitarAlteracoesDeConsultaInexistente() {
        UUID id = UUID.randomUUID();

        assertThrows(NoSuchElementException.class, () ->
                cadastroService.reagendar(id, paciente.getId(), medico.getId(), horario, null));
        assertThrows(NoSuchElementException.class, () -> cadastroService.cancelar(id));
        assertThrows(NoSuchElementException.class, () -> cadastroService.realizar(id));
        assertTrue(consultas.listarTodas().isEmpty());
    }
}
