package br.com.clinicaintegrada.medico.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.infrastructure.InMemoryMedicoRepository;
import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;

/** Testa a escrita sem depender do PostgreSQL. */
class CadastroMedicoServiceTest {

    private final MedicoRepository medicoRepository = new InMemoryMedicoRepository();
    private final CadastroMedicoService cadastroService = new CadastroMedicoService(medicoRepository);

    @Test
    void deveCadastrarMedicoComDadosValidos() {
        Medico cadastrado = cadastroService.cadastrar("Ana Silva", "00123", "sp",
                "Cardiologia", "11999999999", "ANA@example.com");

        assertNotNull(cadastrado.getId());
        assertNotNull(cadastrado.getCriadoEm());

        // Confere os dados gravados no repositório pelo serviço.
        Medico salvo = medicoRepository.buscarPorId(cadastrado.getId()).orElseThrow();
        assertEquals("Ana Silva", salvo.getNomeCompleto());
        assertEquals("123", salvo.getCrm());
        assertEquals("SP", salvo.getUfCrm());
        assertEquals("ana@example.com", salvo.getEmail());
        assertTrue(salvo.isAtivo());
    }

    @Test
    void deveRejeitarCadastroComCrmInvalido() {
        assertThrows(IllegalArgumentException.class, () -> cadastroService.cadastrar(
                "Ana Silva", "000", "SP", "Cardiologia", "11999999999", "ana@example.com"));

        assertTrue(medicoRepository.listarTodos().isEmpty());
    }

    @Test
    void deveAtualizarOsDadosPreservandoIdDataDeCriacaoESituacao() {
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");
        LocalDateTime criadoEm = medico.getCriadoEm();

        // A edição de dados cadastrais não deve reativar o médico.
        medico.inativar();
        medicoRepository.salvar(medico);

        Medico atualizado = cadastroService.atualizar(id, "Ana Souza", "00456", "rj",
                "Pediatria", "21988888888", "SOUZA@example.com");

        assertEquals(id, atualizado.getId());
        assertEquals(criadoEm, atualizado.getCriadoEm());
        assertFalse(atualizado.isAtivo());
        assertEquals("Ana Souza", atualizado.getNomeCompleto());
        assertEquals("456", atualizado.getCrm());
        assertEquals("RJ", atualizado.getUfCrm());
        assertEquals("Pediatria", atualizado.getEspecialidade());
        assertEquals("21988888888", atualizado.getTelefone());
        assertEquals("souza@example.com", atualizado.getEmail());
        assertEquals(1, medicoRepository.listarTodos().size());
    }

    @Test
    void deveRejeitarAtualizacaoDeMedicoInexistente() {
        assertThrows(NoSuchElementException.class, () -> cadastroService.atualizar(
                UUID.randomUUID(), "Ana Silva", "123", "SP", "Cardiologia", "11999999999", "ana@example.com"));

        assertTrue(medicoRepository.listarTodos().isEmpty());
    }

    @Test
    void deveInativarMedicoSemRemoverOCadastro() {
        Medico medico = cadastroService.cadastrar("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");

        cadastroService.excluir(medico.getId());

        // O UUID continua disponível para consultas de histórico.
        Medico inativo = medicoRepository.buscarPorId(medico.getId()).orElseThrow();
        assertFalse(inativo.isAtivo());
        assertTrue(medicoRepository.listarAtivos().isEmpty());
        assertEquals(1, medicoRepository.listarTodos().size());
    }

    @Test
    void deveReativarOMesmoCadastro() {
        Medico medico = new Medico("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");
        medico.inativar();
        medicoRepository.salvar(medico);

        Medico reativado = cadastroService.ativar(medico.getId());

        assertTrue(reativado.isAtivo());
        assertEquals(medico.getId(), reativado.getId());
        assertEquals(1, medicoRepository.listarAtivos().size());
        assertEquals(1, medicoRepository.listarTodos().size());
    }

    @Test
    void deveRejeitarMudancaDeSituacaoDeMedicoInexistente() {
        UUID id = UUID.randomUUID();

        assertThrows(NoSuchElementException.class, () -> cadastroService.excluir(id));
        assertThrows(NoSuchElementException.class, () -> cadastroService.ativar(id));
        assertTrue(medicoRepository.listarTodos().isEmpty());
    }

    @Test
    void deveRejeitarIdNulo() {
        assertThrows(NullPointerException.class, () -> cadastroService.excluir(null));
        assertThrows(NullPointerException.class, () -> cadastroService.ativar(null));
    }

    @Test
    void deveRejeitarRepositorioNulo() {
        assertThrows(NullPointerException.class, () -> new CadastroMedicoService(null));
    }
}
