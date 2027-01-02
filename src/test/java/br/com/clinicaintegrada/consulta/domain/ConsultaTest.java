package br.com.clinicaintegrada.consulta.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** Testa as regras de negócio da consulta diretamente na entidade. */
class ConsultaTest {

    private final UUID pacienteId = UUID.randomUUID();
    private final UUID medicoId = UUID.randomUUID();
    private final LocalDateTime horario = LocalDateTime.now().plusDays(1).withNano(123456000);

    @Test
    void deveCriarConsultaAgendadaComPrecisaoDeMicrossegundos() {
        UUID id = UUID.randomUUID();
        Consulta consulta = new Consulta(id, pacienteId, medicoId, horario.plusNanos(999), " Retorno ");

        assertEquals(id, consulta.getId());
        assertEquals(pacienteId, consulta.getPacienteId());
        assertEquals(medicoId, consulta.getMedicoId());
        assertEquals(StatusConsulta.AGENDADA, consulta.getStatus());
        assertEquals(horario, consulta.getDataHora());
        assertEquals("Retorno", consulta.getObservacoes());
        assertNotNull(consulta.getCriadoEm());
        assertEquals(0, consulta.getCriadoEm().getNano() % 1000);
    }

    @Test
    void deveExigirOsIdentificadoresDaConsultaDoPacienteEDoMedico() {
        assertThrows(NullPointerException.class, () -> new Consulta(null, pacienteId, medicoId, horario, null));
        assertThrows(NullPointerException.class, () -> new Consulta(null, medicoId, horario, null));
        assertThrows(NullPointerException.class, () -> new Consulta(pacienteId, null, horario, null));
    }

    @Test
    void deveRejeitarHorarioAusenteOuNoPassado() {
        assertThrows(IllegalArgumentException.class, () -> new Consulta(pacienteId, medicoId, null, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Consulta(pacienteId, medicoId, horario.minusDays(2), null));
    }

    @Test
    void deveAceitarObservacoesOpcionaisComAteQuinhentosCaracteres() {
        Consulta consulta = new Consulta(pacienteId, medicoId, horario, "   ");
        assertNull(consulta.getObservacoes());

        String limite = "a".repeat(500);
        consulta.reagendar(pacienteId, medicoId, horario, limite);
        assertEquals(limite, consulta.getObservacoes());

        // Um erro no último campo não pode aplicar as demais alterações.
        assertThrows(IllegalArgumentException.class, () ->
                consulta.reagendar(UUID.randomUUID(), UUID.randomUUID(), horario.plusDays(1), limite + "b"));
        assertEquals(pacienteId, consulta.getPacienteId());
        assertEquals(medicoId, consulta.getMedicoId());
        assertEquals(horario, consulta.getDataHora());
        assertEquals(limite, consulta.getObservacoes());
    }

    @Test
    void devePreservarHorarioOriginalAoTentarReagendarParaOPassado() {
        Consulta consulta = new Consulta(pacienteId, medicoId, horario, "Retorno");

        assertThrows(IllegalArgumentException.class, () ->
                consulta.reagendar(pacienteId, medicoId, horario.minusDays(2), null));

        assertEquals(horario, consulta.getDataHora());
        assertEquals("Retorno", consulta.getObservacoes());
    }

    @Test
    void deveCancelarSomenteUmaVezEImpedirNovasAlteracoes() {
        Consulta consulta = new Consulta(pacienteId, medicoId, horario, null);
        consulta.cancelar();

        verificarEstadoFinal(consulta, StatusConsulta.CANCELADA);
    }

    @Test
    void deveRealizarSomenteUmaVezEImpedirNovasAlteracoes() {
        Consulta consulta = new Consulta(pacienteId, medicoId, horario, null);
        consulta.realizar();

        verificarEstadoFinal(consulta, StatusConsulta.REALIZADA);
    }

    /** Os dois estados finais preservam o histórico e rejeitam as mesmas operações. */
    private void verificarEstadoFinal(Consulta consulta, StatusConsulta esperado) {
        assertEquals(esperado, consulta.getStatus());
        assertThrows(IllegalStateException.class, consulta::cancelar);
        assertThrows(IllegalStateException.class, consulta::realizar);
        assertThrows(IllegalStateException.class, () ->
                consulta.reagendar(UUID.randomUUID(), UUID.randomUUID(), horario.plusHours(1), "Alteração"));

        assertEquals(esperado, consulta.getStatus());
        assertEquals(pacienteId, consulta.getPacienteId());
        assertEquals(medicoId, consulta.getMedicoId());
        assertEquals(horario, consulta.getDataHora());
        assertNull(consulta.getObservacoes());
    }
}
