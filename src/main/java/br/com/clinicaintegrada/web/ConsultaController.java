// Pacote responsável pela camada Web da aplicação.
package br.com.clinicaintegrada.web;

// Representa o endereço do novo agendamento.
import java.net.URI;

// Representam as listagens e os identificadores recebidos na URL.
import java.util.List;
import java.util.UUID;

// Permitem construir respostas HTTP de sucesso e de erro.
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

// Tratamento dos erros de negócio e mapeamento das operações HTTP.
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Entidade e serviços de escrita e leitura do módulo de consultas.
import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.service.CadastroConsultaService;
import br.com.clinicaintegrada.consulta.service.ConsultaQueryService;

// DTOs utilizados na entrada e na saída da API.
import br.com.clinicaintegrada.web.dto.ConsultaRequest;
import br.com.clinicaintegrada.web.dto.ConsultaResponse;

// Solicita a validação dos dados enviados pelo cliente.
import jakarta.validation.Valid;

/**
 * Controller responsável pelo agendamento de consultas.
 * Valida a entrada, encaminha as operações aos serviços
 * e converte as entidades em respostas HTTP.
 */
@RestController
@RequestMapping("/api/consultas")
public class ConsultaController {

    // ==================================================
    // 1. DEPENDÊNCIAS
    // ==================================================

    // Serviço responsável pela leitura da agenda e do histórico.
    private final ConsultaQueryService consultaQueryService;

    // Serviço responsável pelas alterações nos agendamentos.
    private final CadastroConsultaService cadastroConsultaService;

    // ==================================================
    // 2. CONSTRUTOR
    // ==================================================

    /** Recebe os serviços registrados em ConsultaConfig. */
    public ConsultaController(
            ConsultaQueryService consultaQueryService,
            CadastroConsultaService cadastroConsultaService
    ) {
        this.consultaQueryService = consultaQueryService;
        this.cadastroConsultaService = cadastroConsultaService;
    }

    // ==================================================
    // 3. CREATE — AGENDAR CONSULTA
    // ==================================================

    /** POST /api/consultas */
    @PostMapping
    public ResponseEntity<ConsultaResponse> agendar(
            @Valid @RequestBody ConsultaRequest request
    ) {
        // Encaminha os dados validados ao serviço de escrita.
        Consulta consulta = cadastroConsultaService.agendar(
                request.pacienteId(),
                request.medicoId(),
                request.dataHora(),
                request.observacoes()
        );

        // Retorna HTTP 201 com a localização e os dados do novo agendamento.
        URI location = URI.create("/api/consultas/" + consulta.getId());
        return ResponseEntity.created(location).body(ConsultaResponse.from(consulta));
    }

    // ==================================================
    // 4. READ — CONSULTAR POR ID E LISTAR AGENDAMENTOS
    // ==================================================

    /** GET /api/consultas/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<ConsultaResponse> buscarPorId(@PathVariable("id") UUID id) {
        // Retorna HTTP 200 para a consulta encontrada ou HTTP 404 para um UUID inexistente.
        return consultaQueryService.buscarPorId(id)
                .map(ConsultaResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** GET /api/consultas */
    @GetMapping
    public ResponseEntity<List<ConsultaResponse>> listarTodas() {
        return ResponseEntity.ok(converterParaRespostas(consultaQueryService.listarTodas()));
    }

    /** GET /api/consultas/paciente/{pacienteId} */
    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<ConsultaResponse>> listarPorPaciente(
            @PathVariable("pacienteId") UUID pacienteId
    ) {
        // Inclui o histórico do paciente com todos os médicos.
        return ResponseEntity.ok(converterParaRespostas(consultaQueryService.listarPorPaciente(pacienteId)));
    }

    /** GET /api/consultas/medico/{medicoId} */
    @GetMapping("/medico/{medicoId}")
    public ResponseEntity<List<ConsultaResponse>> listarPorMedico(
            @PathVariable("medicoId") UUID medicoId
    ) {
        // Inclui o histórico do médico com todos os pacientes.
        return ResponseEntity.ok(converterParaRespostas(consultaQueryService.listarPorMedico(medicoId)));
    }

    /** Converte as três listagens para o mesmo formato de resposta. */
    private List<ConsultaResponse> converterParaRespostas(List<Consulta> consultas) {
        return consultas.stream()
                .map(ConsultaResponse::from)
                .toList();
    }

    // ==================================================
    // 5. UPDATE — REAGENDAR CONSULTA
    // ==================================================

    /** PUT /api/consultas/{id} */
    @PutMapping("/{id}")
    public ResponseEntity<ConsultaResponse> reagendar(
            @PathVariable("id") UUID id,
            @Valid @RequestBody ConsultaRequest request
    ) {
        // Mantém o UUID original mesmo quando o paciente, o médico ou o horário mudam.
        Consulta atualizada = cadastroConsultaService.reagendar(
                id,
                request.pacienteId(),
                request.medicoId(),
                request.dataHora(),
                request.observacoes()
        );

        return ResponseEntity.ok(ConsultaResponse.from(atualizada));
    }

    // ==================================================
    // 6. UPDATE — ALTERAR A SITUAÇÃO DA CONSULTA
    // ==================================================

    /** PATCH /api/consultas/{id}/cancelar */
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable("id") UUID id) {
        // Libera o horário e devolve HTTP 204 sem corpo.
        cadastroConsultaService.cancelar(id);
        return ResponseEntity.noContent().build();
    }

    /** PATCH /api/consultas/{id}/realizar */
    @PatchMapping("/{id}/realizar")
    public ResponseEntity<Void> realizar(@PathVariable("id") UUID id) {
        // Registra o atendimento e devolve HTTP 204 sem corpo.
        cadastroConsultaService.realizar(id);
        return ResponseEntity.noContent().build();
    }

    // ==================================================
    // 7. TRATAMENTO DOS ERROS DE NEGÓCIO
    // ==================================================

    /** Retorna HTTP 400 quando o domínio rejeita os dados recebidos. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail tratarDadosInvalidos(IllegalArgumentException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Erro de validação");
        return problema;
    }

    /** Retorna HTTP 409 para horário ocupado, médico inativo ou mudança de status inválida. */
    @ExceptionHandler(IllegalStateException.class)
    public ProblemDetail tratarConflito(IllegalStateException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Conflito de agendamento");
        return problema;
    }
}
