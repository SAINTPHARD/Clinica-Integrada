// Pacote responsável pela camada Web da aplicação.
package br.com.clinicaintegrada.web;

// Representa o endereço de um recurso.
import java.net.URI;

// Representa uma coleção de médicos.
import java.util.List;

// Representa o identificador único do médico.
import java.util.UUID;

// Permitem devolver os erros de domínio no formato padrão da API.
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

// Permite construir respostas HTTP completas.
import org.springframework.http.ResponseEntity;

// Anotação utilizada para exclusão de recursos.
import org.springframework.web.bind.annotation.DeleteMapping;

// Trata as validações do domínio que complementam as regras do DTO.
import org.springframework.web.bind.annotation.ExceptionHandler;

// Anotação utilizada para consultar recursos.
import org.springframework.web.bind.annotation.GetMapping;

// Permite alterar apenas a situação do cadastro.
import org.springframework.web.bind.annotation.PatchMapping;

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

// Importa a classe de domínio Medico.
import br.com.clinicaintegrada.medico.domain.Medico;

// Importa o serviço responsável pelas operações de escrita.
import br.com.clinicaintegrada.medico.service.CadastroMedicoService;

// Importa o serviço responsável pelas operações de leitura.
import br.com.clinicaintegrada.medico.service.ConsultaMedicoService;

// Importa o DTO utilizado para receber dados.
import br.com.clinicaintegrada.web.dto.MedicoRequest;

// Importa o DTO utilizado para devolver dados.
import br.com.clinicaintegrada.web.dto.MedicoResponse;

// Importa a anotação de validação do Jakarta Validation.
import jakarta.validation.Valid;

/**
 * Controller responsável pelas operações REST
 * relacionadas ao cadastro de médicos.
 *
 * Responsabilidades:
 * - Receber requisições HTTP.
 * - Solicitar a validação dos dados de entrada.
 * - Encaminhar as operações aos serviços.
 * - Converter objetos de domínio em DTOs.
 * - Construir respostas HTTP.
 */
@RestController
@RequestMapping("/api/medicos")
public class MedicoController {

    // ==================================================
    // 1. DEPENDÊNCIAS
    // ==================================================

    // Serviço responsável pelas operações de leitura.
    private final ConsultaMedicoService consultaMedicoService;

    // Serviço responsável pelas operações de escrita.
    private final CadastroMedicoService cadastroMedicoService;

    // ==================================================
    // 2. CONSTRUTOR
    // ==================================================

    /**
     * Recebe os serviços fornecidos pelo Spring
     * através da injeção de dependências.
     */
    public MedicoController(
            ConsultaMedicoService consultaMedicoService,
            CadastroMedicoService cadastroMedicoService
    ) {

        // Armazena a referência do serviço de consulta.
        this.consultaMedicoService = consultaMedicoService;

        // Armazena a referência do serviço de cadastro.
        this.cadastroMedicoService = cadastroMedicoService;
    }

    // ==================================================
    // 3. CREATE — CADASTRAR MÉDICO
    // ==================================================

    /**
     * POST /api/medicos
     *
     * Cadastra um novo médico com todos os dados informados.
     */
    @PostMapping
    public ResponseEntity<MedicoResponse> cadastrar(

            // Valida e recebe o corpo da requisição.
            @Valid @RequestBody MedicoRequest request

    ) {

        // Encaminha os dados validados ao serviço de cadastro.
        Medico medico = cadastroMedicoService.cadastrar(
                request.nomeCompleto(),
                request.crm(),
                request.ufCrm(),
                request.especialidade(),
                request.telefone(),
                request.email()
        );

        // Cria o endereço do novo recurso.
        URI location = URI.create(
                "/api/medicos/" + medico.getId()
        );

        // Converte o domínio em DTO de resposta.
        MedicoResponse response =
                MedicoResponse.from(medico);

        // Retorna HTTP 201 Created.
        return ResponseEntity
                .created(location)
                .body(response);
    }

    // ==================================================
    // 4. READ — CONSULTAR MÉDICO POR ID
    // ==================================================

    /**
     * GET /api/medicos/{id}
     *
     * Consulta um médico pelo UUID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<MedicoResponse> buscarPorId(

            // Obtém o UUID informado na URL.
            @PathVariable("id") UUID id

    ) {

        // Solicita a consulta ao serviço.
        return consultaMedicoService.buscarPorId(id)

                // Converte o médico encontrado em DTO.
                .map(MedicoResponse::from)

                // Retorna HTTP 200 quando encontrado.
                .map(ResponseEntity::ok)

                // Retorna HTTP 404 quando inexistente.
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    // ==================================================
    // 5. READ — LISTAR TODOS OS MÉDICOS
    // ==================================================

    /**
     * GET /api/medicos
     *
     * Retorna todos os médicos cadastrados, inclusive os inativos.
     */
    @GetMapping
    public ResponseEntity<List<MedicoResponse>> listarTodos() {

        // Inclui os cadastros inativos para permitir a consulta do histórico.
        return ResponseEntity.ok(converterParaRespostas(consultaMedicoService.listarTodos()));
    }

    /**
     * GET /api/medicos/ativos
     *
     * Retorna apenas os médicos com cadastro ativo.
     */
    @GetMapping("/ativos")
    public ResponseEntity<List<MedicoResponse>> listarAtivos() {
        return ResponseEntity.ok(converterParaRespostas(consultaMedicoService.listarAtivos()));
    }

    /**
     * Converte os médicos das duas listagens no mesmo formato de resposta.
     */
    private List<MedicoResponse> converterParaRespostas(List<Medico> medicos) {
        return medicos.stream()
                .map(MedicoResponse::from)
                .toList();
    }

    /**
     * GET /api/medicos/crm/{ufCrm}/{crm}
     *
     * Combina o estado e o número para identificar o registro profissional.
     */
    @GetMapping("/crm/{ufCrm}/{crm}")
    public ResponseEntity<MedicoResponse> buscarPorCrmEUf(
            @PathVariable("ufCrm") String ufCrm,
            @PathVariable("crm") String crm
    ) {
        // Retorna HTTP 200 quando encontrado ou HTTP 404 quando inexistente.
        return ResponseEntity.of(consultaMedicoService.buscarPorCrmEUf(crm, ufCrm)
                .map(MedicoResponse::from));
    }

    // ==================================================
    // 6. UPDATE — ATUALIZAR MÉDICO
    // ==================================================

    /**
     * PUT /api/medicos/{id}
     *
     * Atualiza os dados de um médico existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<MedicoResponse> atualizar(

            // Captura o identificador do médico.
            @PathVariable("id") UUID id,

            // Valida os novos dados recebidos.
            @Valid @RequestBody MedicoRequest request

    ) {

        // Encaminha o ID e todos os novos dados ao serviço.
        Medico medicoAtualizado =
                cadastroMedicoService.atualizar(
                        id,
                        request.nomeCompleto(),
                        request.crm(),
                        request.ufCrm(),
                        request.especialidade(),
                        request.telefone(),
                        request.email()
                );

        // Converte o médico atualizado em DTO.
        MedicoResponse response =
                MedicoResponse.from(medicoAtualizado);

        // Retorna HTTP 200 com os dados atualizados.
        return ResponseEntity.ok(response);
    }

    // ==================================================
    // 7. DELETE — INATIVAR MÉDICO
    // ==================================================

    /**
     * DELETE /api/medicos/{id}
     *
     * Inativa o médico sem apagar o cadastro.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(

            // Obtém o UUID do médico.
            @PathVariable("id") UUID id

    ) {

        // Solicita a exclusão lógica ao serviço.
        cadastroMedicoService.excluir(id);

        // Retorna HTTP 204 sem conteúdo no corpo.
        return ResponseEntity.noContent().build();
    }

    // ==================================================
    // 8. UPDATE — REATIVAR MÉDICO
    // ==================================================

    /**
     * PATCH /api/medicos/{id}/ativar
     *
     * Reativa o cadastro sem exigir o reenvio dos dados pessoais.
     */
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<MedicoResponse> ativar(@PathVariable("id") UUID id) {

        // Retorna HTTP 200 com a situação atualizada.
        Medico medico = cadastroMedicoService.ativar(id);
        return ResponseEntity.ok(MedicoResponse.from(medico));
    }

    /**
     * Trata valores rejeitados pelo domínio, como uma UF inválida na URL.
     * A ausência de um cadastro é tratada separadamente pelo GlobalExceptionHandler.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail tratarDadosInvalidos(IllegalArgumentException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Erro de validação");
        return problema;
    }
}
