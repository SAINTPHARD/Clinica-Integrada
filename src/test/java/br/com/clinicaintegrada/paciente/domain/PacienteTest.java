package br.com.clinicaintegrada.paciente.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
/**
 * Classe de teste para a classe Paciente.
 */
class PacienteTest {

    @Test
    void deveCriarPacienteComNomeValido() {
        UUID id = UUID.randomUUID();

        Paciente paciente = new Paciente(id, "  Ana Silva  ");

        assertEquals(id, paciente.getId());
        assertEquals("Ana Silva", paciente.getNomeCompleto());
    }

    @Test
    void deveRejeitarIdentificadorNulo() {
        assertThrows(
            NullPointerException.class,
            () -> new Paciente(null, "Ana Silva")
        );
    }

    @Test
    void deveRejeitarNomeNulo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Paciente(UUID.randomUUID(), null)
        );
    }

    @Test
    void deveRejeitarNomeComApenasEspacos() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Paciente(UUID.randomUUID(), "   ")
        );
    }

    @Test
    void devePermitirAlterarNomeValido() {
        Paciente paciente = new Paciente(UUID.randomUUID(), "Ana Silva");

        paciente.alterarNomeCompleto("Ana Souza");

        assertEquals("Ana Souza", paciente.getNomeCompleto());
    }

    @Test
    void devePreservarNomeAnteriorQuandoAlteracaoForInvalida() {
        Paciente paciente = new Paciente(UUID.randomUUID(), "Ana Silva");

        assertThrows(
            IllegalArgumentException.class,
            () -> paciente.alterarNomeCompleto(" ")
        );

        assertEquals("Ana Silva", paciente.getNomeCompleto());
    }
}