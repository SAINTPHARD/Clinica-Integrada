package br.com.clinicaintegrada.medico.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

/** Testa as regras de negócio do médico diretamente na entidade. */
class MedicoTest {

    @Test
    void deveCriarMedicoAtivoComDadosNormalizados() {
        UUID id = UUID.randomUUID();

        Medico medico = new Medico(id, "  Ana Silva  ", " 00123 ", " sp ",
                " Cardiologia ", " 11999999999 ", " ANA@Example.com ");

        assertEquals(id, medico.getId());
        assertEquals("Ana Silva", medico.getNomeCompleto());
        assertEquals("123", medico.getCrm());
        assertEquals("SP", medico.getUfCrm());
        assertEquals("Cardiologia", medico.getEspecialidade());
        assertEquals("11999999999", medico.getTelefone());
        assertEquals("ana@example.com", medico.getEmail());
        assertTrue(medico.isAtivo());
    }

    @Test
    void deveRejeitarIdentificadorNulo() {
        assertThrows(NullPointerException.class, () -> new Medico(
                null, "Ana Silva", "123", "SP", "Cardiologia", "11999999999", "ana@example.com"));
    }

    @Test
    void deveRejeitarNomeNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                null, "123", "SP", "Cardiologia", "11999999999", "ana@example.com"));
    }

    @Test
    void deveRejeitarNomeComApenasEspacos() {
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "   ", "123", "SP", "Cardiologia", "11999999999", "ana@example.com"));
    }

    @Test
    void deveRejeitarCrmAusenteOuSemNumeroPositivo() {
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarCrm(null));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarCrm("   "));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarCrm("000"));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarCrm("12A"));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarCrm("-123"));
    }

    @Test
    void deveAceitarNoMaximoQuinzeDigitosNoCrm() {
        String crm = "123456789012345";

        assertEquals(crm, Medico.normalizarCrm(crm));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarCrm(crm + "6"));
    }

    @Test
    void deveRejeitarUfAusenteOuInvalida() {
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarUf(null));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarUf("XX"));
        assertThrows(IllegalArgumentException.class, () -> Medico.normalizarUf("SPX"));
    }

    @Test
    void deveExigirEspecialidadeTelefoneEEmail() {
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "Ana Silva", "123", "SP", "   ", "11999999999", "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "Ana Silva", "123", "SP", "Cardiologia", null, "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "Ana Silva", "123", "SP", "Cardiologia", "11999999999", ""));
    }

    @Test
    void deveRejeitarCamposAcimaDoTamanhoPermitido() {
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "A".repeat(256), "123", "SP", "Cardiologia", "11999999999", "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "Ana Silva", "123", "SP", "A".repeat(121), "11999999999", "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "Ana Silva", "123", "SP", "Cardiologia", "1".repeat(21), "ana@example.com"));
        assertThrows(IllegalArgumentException.class, () -> new Medico(
                "Ana Silva", "123", "SP", "Cardiologia", "11999999999", "a".repeat(244) + "@example.com"));
    }

    @Test
    void devePreservarTodosOsDadosQuandoOEmailDaAtualizacaoForInvalido() {
        Medico medico = new Medico("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");

        // O último campo é inválido. Nenhuma das alterações anteriores pode ser aplicada.
        assertThrows(IllegalArgumentException.class, () -> medico.atualizarDados(
                "Ana Souza", "456", "RJ", "Pediatria", "21988888888", "ana@exemplo"));

        assertEquals("Ana Silva", medico.getNomeCompleto());
        assertEquals("123", medico.getCrm());
        assertEquals("SP", medico.getUfCrm());
        assertEquals("Cardiologia", medico.getEspecialidade());
        assertEquals("11999999999", medico.getTelefone());
        assertEquals("ana@example.com", medico.getEmail());
    }

    @Test
    void devePermitirInativarEReativarOMedico() {
        Medico medico = new Medico("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");

        medico.inativar();
        assertFalse(medico.isAtivo());

        medico.ativar();
        assertTrue(medico.isAtivo());
    }
}
