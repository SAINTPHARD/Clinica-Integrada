// Pacote responsável pelo tratamento
// das exceções da camada Web.
package br.com.clinicaintegrada.web.exception;

// Implementação de Map que preserva
// a ordem de inserção dos elementos.
import java.util.LinkedHashMap;

// Interface utilizada para armazenar
// informações no formato chave e valor.
import java.util.Map;

// Indica que a busca pelo identificador não encontrou o cadastro.
import java.util.NoSuchElementException;

// Identificam conflitos de integridade e de atualização simultânea no banco.
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

// Representa os códigos de status HTTP.
import org.springframework.http.HttpStatus;

// Representa uma resposta padronizada
// contendo informações sobre um erro.
import org.springframework.http.ProblemDetail;

// Representa um erro de validação
// associado a um campo específico.
import org.springframework.validation.FieldError;

// Exceção lançada quando um argumento
// recebido pelo controller falha na validação.
import org.springframework.web.bind.MethodArgumentNotValidException;

// Identifica o método responsável por tratar
// determinado tipo de exceção.
import org.springframework.web.bind.annotation.ExceptionHandler;

// Permite centralizar o tratamento de exceções
// dos controllers REST da aplicação.
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Classe responsável pelo tratamento global de exceções da camada Web.
 *
 * Responsabilidades:
 * - Capturar exceções de validação e de recurso não encontrado.
 * - Identificar os campos inválidos.
 * - Recuperar as mensagens personalizadas.
 * - Construir respostas HTTP padronizadas (ProblemDetail - RFC 7807/9457).
 *
 * Esta classe permite compartilhar o tratamento de erros entre os controllers
 * da aplicação.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Trata os erros de validação dos DTOs recebidos pelos controllers.
	 *
	 * @param ex exceção contendo os erros de validação
	 * @return resposta HTTP 400 com os detalhes do erro
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ProblemDetail tratarValidacao(MethodArgumentNotValidException ex) {

		// ============================================
		// 1. CRIAR A ESTRUTURA DE ARMAZENAMENTO
		// ============================================

		// A chave representa o nome do campo inválido.
		// O valor representa a mensagem de validação.
		Map<String, String> erros = new LinkedHashMap<>();

		// ============================================
		// 2. PERCORRER OS ERROS DE VALIDAÇÃO
		// ============================================

		// Recupera todos os erros associados
		// aos campos do DTO recebido.
		for (FieldError erro : ex.getBindingResult().getFieldErrors()) {

			// Recupera o nome do campo inválido.
			// Exemplo: nomeCompleto.
			String campo = erro.getField();

			// Recupera a mensagem definida na anotação
			// @NotBlank, @Size ou outra restrição.
			String mensagem = erro.getDefaultMessage();

			// Define uma mensagem alternativa caso
			// não exista uma mensagem disponível.
			if (mensagem == null) {
				mensagem = "Valor inválido.";
			}

			// Armazena a mensagem associada ao campo.
			// Se o campo já possuir um erro registrado,
			// preserva a primeira mensagem encontrada.
			erros.putIfAbsent(campo, mensagem);
		}

		// ============================================
		// 3. CONSTRUIR A RESPOSTA DE ERRO
		// ============================================

		// Cria uma resposta padronizada com o status HTTP 400 Bad Request.
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(
				HttpStatus.BAD_REQUEST,
				"Revise os campos indicados.");

		// Define o título do problema.
		problema.setTitle("Erro de validação");

		// Adiciona uma propriedade personalizada contendo os campos e suas mensagens.
		problema.setProperty("erros", erros);

		// ============================================
		// 4. DEVOLVER A RESPOSTA AO CLIENTE
		// ============================================

		// O Spring converte o objeto em JSON e utiliza o status definido no ProblemDetail.
		return problema;
	}

	/**
	 * Trata casos em que um recurso (ex.: paciente) não é encontrado pelo ID.
	 *
	 * @param ex exceção lançada pelo serviço
	 * @return resposta HTTP 404 com os detalhes do erro
	 */
	@ExceptionHandler({IllegalArgumentException.class, NoSuchElementException.class})
	public ProblemDetail tratarNaoEncontrado(RuntimeException ex) {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(
				HttpStatus.NOT_FOUND,
				ex.getMessage());

		problema.setTitle("Recurso não encontrado");
		return problema;
	}

	/**
	 * Retorna HTTP 409 quando a gravação viola uma restrição do banco,
	 * como a unicidade do e-mail ou do CRM na mesma UF.
	 * Preserva os dados do cadastro existente e os detalhes internos do SQL.
	 */
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ProblemDetail tratarConflitoDeCadastro() {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,
				"Os dados informados entram em conflito com um cadastro existente.");

		problema.setTitle("Conflito de cadastro");
		return problema;
	}

	/**
	 * Retorna HTTP 409 se outra transação alterou a versão do cadastro
	 * entre a consulta e a gravação dos dados.
	 */
	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ProblemDetail tratarAtualizacaoSimultanea() {
		ProblemDetail problema = ProblemDetail.forStatusAndDetail(
				HttpStatus.CONFLICT,
				"O cadastro foi alterado. Consulte os dados atuais antes de tentar novamente.");

		problema.setTitle("Conflito de atualização");
		return problema;
	}
}
