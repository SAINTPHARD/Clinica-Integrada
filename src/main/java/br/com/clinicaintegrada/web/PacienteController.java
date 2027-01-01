// Pacote responsável pela camada Web da aplicação.
package br.com.clinicaintegrada.web;

// Representa o endereço de um recurso.
import java.net.URI;

// Representa uma coleção de pacientes.
import java.util.List;

// Representa o identificador único do paciente.
import java.util.UUID;

// Permite construir respostas HTTP completas.
import org.springframework.http.ResponseEntity;

// Anotação utilizada para exclusão de recursos.
import org.springframework.web.bind.annotation.DeleteMapping;

// Anotação utilizada para consultar recursos.
import org.springframework.web.bind.annotation.GetMapping;

// Captura parâmetros presentes na URL.
import org.springframework.web.bind.annotation.PathVariable;

// Anotação utilizada para cadastrar recursos.
import org.springframework.web.bind.annotation.PostMapping;

// Anotação utilizada para atualizar recursos.
import org.springframework.web.bind.annotation.PutMapping;

// Converte o corpo JSON em objeto Java.
import org.springframework.web.bind.annotation.RequestBody;

// Define o endereço base do controller.
import org.springframework.web.bind.annotation.RequestMapping;

// Identifica a classe como um controller REST.
import org.springframework.web.bind.annotation.RestController;

// Importa a classe de domínio Paciente.
import br.com.clinicaintegrada.paciente.domain.Paciente;

// Importa o serviço responsável pelas operações de escrita.
import br.com.clinicaintegrada.paciente.service.CadastroPacienteService;

// Importa o serviço responsável pelas operações de leitura.
import br.com.clinicaintegrada.paciente.service.ConsultaPacienteService;

// Importa o DTO utilizado para receber dados.
import br.com.clinicaintegrada.web.dto.PacienteRequest;

// Importa o DTO utilizado para devolver dados.
import br.com.clinicaintegrada.web.dto.PacienteResponse;

// Importa a anotação de validação do Jakarta Validation.
import jakarta.validation.Valid;

/**
 * Controller responsável pelas operações REST
 * relacionadas ao cadastro de pacientes.
 *
 * Responsabilidades:
 * - Receber requisições HTTP.
 * - Solicitar a validação dos dados de entrada.
 * - Encaminhar as operações aos serviços.
 * - Converter objetos de domínio em DTOs.
 * - Construir respostas HTTP.
 */
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    // ==================================================
    // 1. DEPENDÊNCIAS
    // ==================================================

    // Serviço responsável pelas operações de leitura.
    private final ConsultaPacienteService consultaPacienteService;

    // Serviço responsável pelas operações de escrita.
    private final CadastroPacienteService cadastroPacienteService;

    // ==================================================
    // 2. CONSTRUTOR
    // ==================================================

    /**
     * Recebe os serviços fornecidos pelo Spring
     * através da injeção de dependências.
     */
    public PacienteController(
            ConsultaPacienteService consultaPacienteService,
            CadastroPacienteService cadastroPacienteService
    ) {

        // Armazena a referência do serviço de consulta.
        this.consultaPacienteService = consultaPacienteService;

        // Armazena a referência do serviço de cadastro.
        this.cadastroPacienteService = cadastroPacienteService;
    }

    // ==================================================
    // 3. CREATE — CADASTRAR PACIENTE
    // ==================================================

    /**
     * POST /api/pacientes
     *
     * Cadastra um novo paciente com todos os dados informados.
     */
    @PostMapping
    public ResponseEntity<PacienteResponse> cadastrar(

            // Valida e recebe o corpo da requisição.
            @Valid @RequestBody PacienteRequest request

    ) {

        // Encaminha os dados validados ao serviço de cadastro.
        Paciente paciente = cadastroPacienteService.cadastrar(
                request.nomeCompleto(),
                request.dataNascimento(),
                request.sexo(),
                request.telefone(),
                request.email(),
                request.endereco()
        );

        // Cria o endereço do novo recurso.
        URI location = URI.create(
                "/api/pacientes/" + paciente.getId()
        );

        // Converte o domínio em DTO de resposta.
        PacienteResponse response =
                PacienteResponse.from(paciente);

        // Retorna HTTP 201 Created.
        return ResponseEntity
                .created(location)
                .body(response);
    }

    // ==================================================
    // 4. READ — CONSULTAR PACIENTE POR ID
    // ==================================================

    /**
     * GET /api/pacientes/{id}
     *
     * Consulta um paciente pelo UUID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PacienteResponse> buscarPorId(

            // Obtém o UUID informado na URL.
            @PathVariable("id") UUID id

    ) {

        // Solicita a consulta ao serviço.
        return consultaPacienteService.buscarPorId(id)

                // Converte o paciente encontrado em DTO.
                .map(PacienteResponse::from)

                // Retorna HTTP 200 quando encontrado.
                .map(ResponseEntity::ok)

                // Retorna HTTP 404 quando inexistente.
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    // ==================================================
    // 5. READ — LISTAR TODOS OS PACIENTES
    // ==================================================

    /**
     * GET /api/pacientes
     *
     * Retorna todos os pacientes cadastrados.
     */
    @GetMapping
    public ResponseEntity<List<PacienteResponse>> listarTodos() {

        // Obtém todos os pacientes do serviço de consulta.
        List<PacienteResponse> pacientes =
                consultaPacienteService.listarTodos()

                        // Cria um fluxo de processamento.
                        .stream()

                        // Converte cada paciente em DTO.
                        .map(PacienteResponse::from)

                        // Reúne os resultados em uma lista.
                        .toList();

        // Retorna HTTP 200 com a lista de pacientes.
        return ResponseEntity.ok(pacientes);
    }

    // ==================================================
    // 6. UPDATE — ATUALIZAR PACIENTE
    // ==================================================

    /**
     * PUT /api/pacientes/{id}
     *
     * Atualiza os dados de um paciente existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PacienteResponse> atualizar(

            // Captura o identificador do paciente.
            @PathVariable("id") UUID id,

            // Valida os novos dados recebidos.
            @Valid @RequestBody PacienteRequest request

    ) {

        // Encaminha o ID e todos os novos dados ao serviço.
        Paciente pacienteAtualizado =
                cadastroPacienteService.atualizar(
                        id,
                        request.nomeCompleto(),
                        request.dataNascimento(),
                        request.sexo(),
                        request.telefone(),
                        request.email(),
                        request.endereco()
                );

        // Converte o paciente atualizado em DTO.
        PacienteResponse response =
                PacienteResponse.from(pacienteAtualizado);

        // Retorna HTTP 200 com os dados atualizados.
        return ResponseEntity.ok(response);
    }

    // ==================================================
    // 7. DELETE — EXCLUIR PACIENTE
    // ==================================================

    /**
     * DELETE /api/pacientes/{id}
     *
     * Exclui um paciente pelo identificador.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(

            // Obtém o UUID do paciente.
            @PathVariable("id") UUID id

    ) {

        // Solicita a exclusão ao serviço.
        cadastroPacienteService.excluir(id);

        // Retorna HTTP 204 sem conteúdo no corpo.
        return ResponseEntity.noContent().build();
    }
}