package br.com.clinicaintegrada.paciente.service;

// Asserções para comparar valores, conferir condições e capturar exceções.
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// O JUnit executa setUp antes de cada método anotado com @Test.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.clinicaintegrada.infrastructure.InMemoryPacienteRepository;
import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/** Testes unitários de {@link ConsultaPacienteService} com dados fictícios em memória. */
public class ConsultaPacienteServiceTest {

    // O serviço e o teste compartilham a mesma instância do repositório em cada cenário.
    private PacienteRepository pacienteRepository;
    private ConsultaPacienteService consultaService;

    @BeforeEach
    void setUp() {
        // Reinicia os dados antes de cada teste, independentemente da ordem de execução.
        pacienteRepository = new InMemoryPacienteRepository();
        consultaService = new ConsultaPacienteService(pacienteRepository);
    }

    @Test
    void deveRetornarPacienteExistente() {
        // Preparar: gerar o ID de Maria uma vez e entregá-lo ao construtor.
        UUID id = UUID.randomUUID();
        Paciente paciente = new Paciente(id, "Maria Souza");
        pacienteRepository.salvar(paciente);

        // Executar: consultar pelo mesmo identificador usado no cadastro.
        Optional<Paciente> resultado = consultaService.buscarPorId(id);

        // Verificar: conferir o ID e o nome do paciente encontrado.
        Paciente encontrado = resultado.orElseThrow(
                () -> new AssertionError("Maria Souza deveria ter sido encontrada.")
        );
        assertEquals(id, encontrado.getId());
        assertEquals("Maria Souza", encontrado.getNomeCompleto());
    }

    @Test
    void deveRetornarVazioParaPacienteInexistente() {
        // Preparar: há um paciente no mapa, mas seu ID é diferente do procurado.
        UUID idCadastrado = UUID.fromString("00000000-0000-4000-8000-000000000001");
        UUID idInexistente = UUID.fromString("00000000-0000-4000-8000-000000000002");
        pacienteRepository.salvar(new Paciente(idCadastrado, "Ana Teste"));

        // Executar: uma chave válida, porém ausente, deve produzir Optional.empty().
        Optional<Paciente> resultado = consultaService.buscarPorId(idInexistente);

        // Verificar: a consulta não pode devolver outro paciente.
        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveRejeitarIdNulo() {
        // A consulta exige um UUID. A lambda permite ao JUnit capturar a exceção.
        assertThrows(NullPointerException.class, () -> consultaService.buscarPorId(null));
    }

    @Test
    void deveRejeitarRepositorioNulo() {
        // Verifica diretamente a validação da dependência no construtor.
        assertThrows(NullPointerException.class, () -> new ConsultaPacienteService(null));
    }

    @Test
    void deveListarOsPacientesCadastrados() {
        assertTrue(consultaService.listarTodos().isEmpty());

        Paciente paciente = new Paciente(UUID.randomUUID(), "Ana Teste");
        pacienteRepository.salvar(paciente);

        assertEquals(List.of(paciente.getId()), consultaService.listarTodos().stream()
                .map(Paciente::getId)
                .toList());
    }
}
