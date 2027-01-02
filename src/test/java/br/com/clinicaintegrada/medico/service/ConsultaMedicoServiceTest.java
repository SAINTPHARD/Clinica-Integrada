package br.com.clinicaintegrada.medico.service;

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

import br.com.clinicaintegrada.infrastructure.InMemoryMedicoRepository;
import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;

/** Testes unitários de {@link ConsultaMedicoService} com dados fictícios em memória. */
public class ConsultaMedicoServiceTest {

    // O serviço e o teste compartilham o mesmo repositório em cada cenário.
    private MedicoRepository medicoRepository;
    private ConsultaMedicoService consultaService;

    @BeforeEach
    void setUp() {
        // Reinicia os dados antes de cada teste, independentemente da ordem de execução.
        medicoRepository = new InMemoryMedicoRepository();
        consultaService = new ConsultaMedicoService(medicoRepository);
    }

    @Test
    void deveRetornarMedicoExistente() {
        // Preparar: fornecer ao médico o mesmo UUID que será usado na consulta.
        UUID id = UUID.randomUUID();
        Medico medico = new Medico(id, "Maria Souza", "123", "SP",
                "Cardiologia", "11999999999", "maria@example.com");
        medicoRepository.salvar(medico);

        // Executar: consultar o cadastro pelo identificador.
        Optional<Medico> resultado = consultaService.buscarPorId(id);

        // Verificar: conferir a identidade e o nome do médico encontrado.
        Medico encontrado = resultado.orElseThrow(
                () -> new AssertionError("Maria Souza deveria ter sido encontrada.")
        );
        assertEquals(id, encontrado.getId());
        assertEquals("Maria Souza", encontrado.getNomeCompleto());
    }

    @Test
    void deveRetornarVazioParaMedicoInexistente() {
        UUID idCadastrado = UUID.fromString("00000000-0000-4000-8000-000000000001");
        UUID idInexistente = UUID.fromString("00000000-0000-4000-8000-000000000002");
        medicoRepository.salvar(new Medico(idCadastrado, "Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com"));

        assertTrue(consultaService.buscarPorId(idInexistente).isEmpty());
    }

    @Test
    void deveDistinguirOMesmoNumeroDeCrmEmEstadosDiferentes() {
        // Preparar: o número se repete, mas cada registro pertence a uma UF.
        Medico ana = new Medico("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");
        Medico joao = new Medico("João Souza", "123", "RJ",
                "Pediatria", "21988888888", "joao@example.com");
        medicoRepository.salvar(ana);
        medicoRepository.salvar(joao);

        // Executar: informar zeros à esquerda, espaços e siglas em minúsculas.
        Medico paulista = consultaService.buscarPorCrmEUf(" 00123 ", " sp ").orElseThrow();
        Medico fluminense = consultaService.buscarPorCrmEUf("123", "rj").orElseThrow();

        // Verificar: tanto o número quanto o estado precisam coincidir.
        assertEquals(ana.getId(), paulista.getId());
        assertEquals(joao.getId(), fluminense.getId());
        assertTrue(consultaService.buscarPorCrmEUf("123", "MG").isEmpty());
        assertTrue(consultaService.buscarPorCrmEUf("456", "SP").isEmpty());
    }

    @Test
    void deveRejeitarCrmOuUfInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> consultaService.buscarPorCrmEUf("0", "SP"));
        assertThrows(IllegalArgumentException.class, () -> consultaService.buscarPorCrmEUf("123", "XX"));
    }

    @Test
    void deveBuscarPorEmailIgnorandoMaiusculasEEspacosNasExtremidades() {
        Medico medico = new Medico("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");
        medicoRepository.salvar(medico);

        Medico encontrado = consultaService.buscarPorEmail(" ANA@Example.COM ").orElseThrow();

        assertEquals(medico.getId(), encontrado.getId());
        assertTrue(consultaService.buscarPorEmail("outro@example.com").isEmpty());
    }

    @Test
    void deveListarTodosOsMedicosEFiltrarApenasOsAtivos() {
        assertTrue(consultaService.listarTodos().isEmpty());
        assertTrue(consultaService.listarAtivos().isEmpty());

        Medico ativo = new Medico("Ana Silva", "123", "SP",
                "Cardiologia", "11999999999", "ana@example.com");
        Medico inativo = new Medico("João Souza", "456", "RJ",
                "Pediatria", "21988888888", "joao@example.com");
        inativo.inativar();
        medicoRepository.salvar(ativo);
        medicoRepository.salvar(inativo);

        // A listagem geral não depende da ordem de iteração do mapa.
        List<UUID> todos = consultaService.listarTodos().stream().map(Medico::getId).toList();
        assertEquals(2, todos.size());
        assertTrue(todos.containsAll(List.of(ativo.getId(), inativo.getId())));

        // Filtrar os ativos deve manter o histórico acessível pelo UUID.
        assertEquals(List.of(ativo.getId()), consultaService.listarAtivos().stream()
                .map(Medico::getId)
                .toList());
        assertTrue(consultaService.buscarPorId(inativo.getId()).isPresent());
    }

    @Test
    void deveRejeitarIdNulo() {
        assertThrows(NullPointerException.class, () -> consultaService.buscarPorId(null));
    }

    @Test
    void deveRejeitarEmailNulo() {
        assertThrows(NullPointerException.class, () -> consultaService.buscarPorEmail(null));
    }

    @Test
    void deveRejeitarRepositorioNulo() {
        assertThrows(NullPointerException.class, () -> new ConsultaMedicoService(null));
    }
}
