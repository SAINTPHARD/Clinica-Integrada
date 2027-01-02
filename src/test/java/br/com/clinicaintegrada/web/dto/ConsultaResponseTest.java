package br.com.clinicaintegrada.web.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.StatusConsulta;

class ConsultaResponseTest {

    @Test
    void deveRetornarTodosOsCamposDaConsulta() {
        UUID id = UUID.randomUUID();
        UUID pacienteId = UUID.randomUUID();
        UUID medicoId = UUID.randomUUID();
        LocalDateTime horario = LocalDateTime.now().plusDays(1).withNano(0);
        Consulta consulta = new Consulta(id, pacienteId, medicoId, horario, " Retorno ");

        // A resposta deve refletir o estado atual, inclusive após o atendimento.
        consulta.realizar();
        ConsultaResponse esperado = new ConsultaResponse(id, pacienteId, medicoId, horario,
                StatusConsulta.REALIZADA, "Retorno", consulta.getCriadoEm());

        assertEquals(esperado, ConsultaResponse.from(consulta));
    }
}
