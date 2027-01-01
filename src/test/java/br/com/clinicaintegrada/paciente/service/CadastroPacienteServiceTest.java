package br.com.clinicaintegrada.paciente.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.infrastructure.InMemoryPacienteRepository;
import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/** Testa a escrita sem depender do PostgreSQL. */
class CadastroPacienteServiceTest {

    private final PacienteRepository pacienteRepository = new InMemoryPacienteRepository();
    private final CadastroPacienteService cadastroService = new CadastroPacienteService(pacienteRepository);

    @Test
    void deveCadastrarPacienteComNomeValido() {
        Paciente cadastrado = cadastroService.cadastrar("João da Silva");

        assertNotNull(cadastrado.getId());
        assertNotNull(cadastrado.getCriadoEm());
        assertEquals("João da Silva", cadastrado.getNomeCompleto());
        assertTrue(pacienteRepository.buscarPorId(cadastrado.getId()).isPresent());
    }

    @Test
    void deveRejeitarCadastroComNomeEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> cadastroService.cadastrar("   "));
        assertTrue(pacienteRepository.listarTodos().isEmpty());
    }

    @Test
    void deveAtualizarOsDadosPreservandoIdEDataDeCriacao() {
        UUID id = UUID.randomUUID();
        LocalDateTime criadoEm = LocalDateTime.of(2020, 1, 2, 10, 30);
        pacienteRepository.salvar(new Paciente(id, "Ana", null, null, null, null, null, criadoEm));
        LocalDate nascimento = LocalDate.of(1990, 5, 20);

        Paciente atualizado = cadastroService.atualizar(id, "Ana Silva", nascimento,
                "Feminino", "11999999999", "ana@example.com", "Rua A, 10");

        assertEquals(id, atualizado.getId());
        assertEquals(criadoEm, atualizado.getCriadoEm());
        assertEquals("Ana Silva", atualizado.getNomeCompleto());
        assertEquals(nascimento, atualizado.getDataNascimento());
        assertEquals("Feminino", atualizado.getSexo());
        assertEquals("11999999999", atualizado.getTelefone());
        assertEquals("ana@example.com", atualizado.getEmail());
        assertEquals("Rua A, 10", atualizado.getEndereco());
        assertEquals(1, pacienteRepository.listarTodos().size());
    }

    @Test
    void deveRejeitarAtualizacaoDePacienteInexistente() {
        assertThrows(IllegalArgumentException.class, () -> cadastroService.atualizar(
                UUID.randomUUID(), "Ana", null, null, null, null, null));
        assertTrue(pacienteRepository.listarTodos().isEmpty());
    }

    @Test
    void deveExcluirPacienteCadastrado() {
        Paciente paciente = cadastroService.cadastrar("Ana Silva");

        cadastroService.excluir(paciente.getId());

        assertTrue(pacienteRepository.buscarPorId(paciente.getId()).isEmpty());
    }
}
