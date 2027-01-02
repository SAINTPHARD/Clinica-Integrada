package br.com.clinicaintegrada.consulta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;
import br.com.clinicaintegrada.infrastructure.InMemoryConsultaRepository;

/** Testa a leitura da agenda com dados fictícios em memória. */
class ConsultaQueryServiceTest {

    private final UUID pacienteId = UUID.randomUUID();
    private final UUID medicoId = UUID.randomUUID();
    private final LocalDateTime horario = LocalDateTime.now().plusDays(1);
    private ConsultaRepository consultaRepository;
    private ConsultaQueryService consultaService;

    @BeforeEach
    void setUp() {
        // Reinicia os dados antes de cada teste e compartilha a agenda com o serviço.
        consultaRepository = new InMemoryConsultaRepository();
        consultaService = new ConsultaQueryService(consultaRepository);
    }

    @Test
    void deveBuscarPorIdERetornarVazioParaConsultaInexistente() {
        Consulta consulta = consultaRepository.salvar(new Consulta(pacienteId, medicoId, horario, "Retorno"));

        Consulta encontrada = consultaService.buscarPorId(consulta.getId()).orElseThrow();

        assertEquals(consulta.getId(), encontrada.getId());
        assertEquals("Retorno", encontrada.getObservacoes());
        assertTrue(consultaService.buscarPorId(UUID.randomUUID()).isEmpty());
    }

    @Test
    void deveListarTodasIncluindoCanceladasERealizadas() {
        assertTrue(consultaService.listarTodas().isEmpty());

        Consulta cancelada = new Consulta(pacienteId, medicoId, horario, null);
        cancelada.cancelar();
        Consulta realizada = new Consulta(pacienteId, medicoId, horario.plusDays(1), null);
        realizada.realizar();
        Consulta agendada = new Consulta(pacienteId, medicoId, horario.plusDays(2), null);

        consultaRepository.salvar(cancelada);
        consultaRepository.salvar(realizada);
        consultaRepository.salvar(agendada);

        List<Consulta> resultado = consultaService.listarTodas();
        assertEquals(3, resultado.size());
        assertTrue(resultado.containsAll(List.of(cancelada, realizada, agendada)));
    }

    @Test
    void deveFiltrarPorPacienteMesmoQuandoOMedicoForOMesmo() {
        Consulta consulta = new Consulta(pacienteId, medicoId, horario, null);
        consulta.cancelar();
        consultaRepository.salvar(consulta);
        consultaRepository.salvar(new Consulta(UUID.randomUUID(), medicoId, horario, null));

        assertEquals(List.of(consulta), consultaService.listarPorPaciente(pacienteId));
        assertTrue(consultaService.listarPorPaciente(UUID.randomUUID()).isEmpty());
    }

    @Test
    void deveFiltrarPorMedicoMesmoQuandoOPacienteForOMesmo() {
        Consulta consulta = new Consulta(pacienteId, medicoId, horario, null);
        consulta.realizar();
        consultaRepository.salvar(consulta);
        consultaRepository.salvar(new Consulta(pacienteId, UUID.randomUUID(), horario.plusHours(1), null));

        assertEquals(List.of(consulta), consultaService.listarPorMedico(medicoId));
        assertTrue(consultaService.listarPorMedico(UUID.randomUUID()).isEmpty());
    }

    @Test
    void deveRejeitarIdentificadoresNulos() {
        assertThrows(NullPointerException.class, () -> consultaService.buscarPorId(null));
        assertThrows(NullPointerException.class, () -> consultaService.listarPorPaciente(null));
        assertThrows(NullPointerException.class, () -> consultaService.listarPorMedico(null));
    }

    @Test
    void deveRejeitarRepositorioNulo() {
        assertThrows(NullPointerException.class, () -> new ConsultaQueryService(null));
    }
}
