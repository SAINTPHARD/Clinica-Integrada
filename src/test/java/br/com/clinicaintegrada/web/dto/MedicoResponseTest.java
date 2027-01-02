package br.com.clinicaintegrada.web.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.medico.domain.Medico;

class MedicoResponseTest {

    @Test
    void deveRetornarTodosOsCamposDoMedico() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Ana Silva", "00123", "sp", "Cardiologia",
                "11999999999", "ANA@example.com");

        // A resposta deve refletir a normalização do domínio e a data original de criação.
        MedicoResponse esperado = new MedicoResponse(id, "Ana Silva", "123", "SP", "Cardiologia",
                "11999999999", "ana@example.com", true, medico.getCriadoEm());

        assertEquals(esperado, MedicoResponse.from(medico));
    }

    @Test
    void deveInformarQuandoOMedicoEstiverInativo() {
        Medico medico = new Medico("Ana Silva", "123", "SP", "Cardiologia",
                "11999999999", "ana@example.com");
        medico.inativar();

        assertFalse(MedicoResponse.from(medico).ativo());
    }
}
