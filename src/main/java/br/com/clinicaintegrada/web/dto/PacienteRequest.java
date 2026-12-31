// Define o pacote responsável pelos objetos
// de transferência de dados da camada Web.
package br.com.clinicaintegrada.web.dto;

// Importa a anotação que impede valores nulos,
// textos vazios ou formados apenas por espaços.
import jakarta.validation.constraints.NotBlank;
// Importa a anotação que permite estabelecer
// limites mínimos e máximos de tamanho.
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada responsável por receber os dados necessários para cadastrar ou
 * atualizar um paciente.
 *
 * Responsabilidades:
 *
 * - Receber os dados enviados pelo cliente. - Declarar as regras de validação
 * da entrada. - Remover espaços desnecessários das extremidades. -
 * Disponibilizar os dados para o controller.
 *
 * @param nomeCompleto nome completo do paciente
 */
public record PacienteRequest(

		// 1. Validação de obrigatoriedade.
		//
		// Impede que o nome seja:
		// - Nulo.
		// - Uma String vazia.
		// - Uma String contendo apenas espaços.
		@NotBlank(message = "O nome completo do paciente é obrigatório.")

		// 2. Validação do tamanho máximo.
		//
		// Estabelece o limite de 255 caracteres,
		// seguindo o tamanho definido para a coluna
		// nome da tabela pacientes no PostgreSQL.
		@Size(max = 255, message = "O nome completo deve possuir no máximo 255 caracteres.")

		// 3. Componente do record responsável
		// por armazenar o nome recebido na requisição.
		String nomeCompleto

) {

	/**
	 * 4. Construtor compacto do record.
	 *
	 * Executado durante a criação de uma instância de PacienteRequest.
	 *
	 * Responsável por normalizar o nome recebido antes de armazená-lo no objeto.
	 */
	public PacienteRequest {

		// Verifica se o nome foi informado antes
		// de executar métodos sobre a String.
		//
		// Essa verificação evita NullPointerException.
		if (nomeCompleto != null) {

			// Remove espaços em branco no início
			// e no final do nome completo.
			//
			// Preserva os espaços entre as palavras.
			nomeCompleto = nomeCompleto.trim();

		}

		// O Java realiza automaticamente a atribuição
		// do parâmetro ao componente do record.
	}
}