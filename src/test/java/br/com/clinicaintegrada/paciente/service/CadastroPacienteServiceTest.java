package br.com.clinicaintegrada.paciente.service;

// Importa o método que compara o valor esperado com o valor obtido.
import static org.junit.jupiter.api.Assertions.assertEquals;

// Importa o método que verifica se um valor não é nulo.
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Importa o método que verifica se uma exceção esperada foi lançada.
import static org.junit.jupiter.api.Assertions.assertThrows;

// Importa o método que verifica se uma condição é verdadeira.
import static org.junit.jupiter.api.Assertions.assertTrue;

// HashMap será usado para armazenar pacientes temporariamente nos testes.
import java.util.HashMap;
import java.util.List;
// Map representa uma coleção de pares: chave e valor.
import java.util.Map;

// Optional representa um resultado que pode ou não existir.
import java.util.Optional;

// UUID será usado como identificador dos pacientes.
import java.util.UUID;

// A anotação @Test identifica um método de teste do JUnit.
import org.junit.jupiter.api.Test;

// Importa a classe de domínio que representa um paciente.
import br.com.clinicaintegrada.paciente.domain.Paciente;

// Importa o contrato que define operações do repositório de pacientes.
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Testa o comportamento do serviço de cadastro de pacientes.
 *
 * Esta classe usa um repositório em memória para executar os testes
 * sem conectar a aplicação ao PostgreSQL.
 */
class CadastroPacienteServiceTest {

    /**
     * Verifica se um paciente com nome válido recebe um identificador
     * e é salvo no repositório.
     */
    @Test
    void deveCadastrarPacienteComNomeValido() {

        // Cria uma implementação temporária do repositório.
        RepositorioEmMemoria pacienteRepository =
                new RepositorioEmMemoria();

        // Entrega o repositório ao serviço pelo construtor.
        CadastroPacienteService cadastroService =
                new CadastroPacienteService(pacienteRepository);

        // Executa a operação de cadastro com um nome fictício.
        Paciente cadastrado = cadastroService.cadastrar("João da Silva");

        // Confirma que o serviço criou um identificador para o paciente.
        assertNotNull(cadastrado.getId());

        // Confirma que o nome retornado corresponde ao nome cadastrado.
        assertEquals("João da Silva", cadastrado.getNomeCompleto());

        // Confirma que o paciente pode ser encontrado pelo identificador.
        assertTrue(
                pacienteRepository.buscarPorId(cadastrado.getId()).isPresent()
        );
    }

    /**
     * Verifica se um nome formado apenas por espaços é rejeitado
     * e se nenhum paciente é salvo nessa tentativa.
     */
    @Test
    void deveRejeitarCadastroComNomeEmBranco() {

        // Cria um repositório vazio para este teste.
        RepositorioEmMemoria pacienteRepository =
                new RepositorioEmMemoria();

        // Cria o serviço usando o repositório de teste.
        CadastroPacienteService cadastroService =
                new CadastroPacienteService(pacienteRepository);

        // Verifica se o cadastro inválido lança a exceção esperada.
        assertThrows(
                IllegalArgumentException.class,
                () -> cadastroService.cadastrar("   ")
        );

        // Confirma que a tentativa inválida não salvou nenhum paciente.
        assertEquals(0, pacienteRepository.quantidadePacientes());
    }

    /**
     * Implementação simples de PacienteRepository usada somente nos testes.
     *
     * Os pacientes são guardados em memória enquanto o teste está sendo
     * executado. Esta classe não grava informações no PostgreSQL.
     */
    private static class RepositorioEmMemoria implements PacienteRepository {

        // Associa o UUID de cada paciente ao respectivo objeto Paciente.
        private final Map<UUID, Paciente> pacientes = new HashMap<>();

        /**
         * Armazena o paciente no mapa usando seu identificador como chave.
         *
         * @param paciente paciente que será armazenado
         * @return o mesmo paciente armazenado
         */
        @Override
        public Paciente salvar(Paciente paciente) {

            // Adiciona o paciente ao mapa.
            pacientes.put(paciente.getId(), paciente);

            // Devolve o paciente para quem chamou o método.
            return paciente;
        }

        /**
         * Procura um paciente pelo seu identificador.
         *
         * @param id identificador do paciente
         * @return Optional com o paciente encontrado ou vazio, caso não exista
         */
        @Override
        public Optional<Paciente> buscarPorId(UUID id) {

            // ofNullable cria um Optional vazio quando o mapa retorna null.
            return Optional.ofNullable(pacientes.get(id));
        }

        /**
         * Informa quantos pacientes estão armazenados durante o teste.
         *
         * @return quantidade de pacientes no mapa
         */
        int quantidadePacientes() {

            // size() retorna o número de entradas do mapa.
            return pacientes.size();
        }

		@Override
		public List<Paciente> ListarTodos() {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		public void excluirPorId(UUID id) {
			// TODO Auto-generated method stub
			
		}
    }
}