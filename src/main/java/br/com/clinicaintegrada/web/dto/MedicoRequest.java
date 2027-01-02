// Define o pacote dos objetos de transferência de dados da camada Web.
package br.com.clinicaintegrada.web.dto;

// Permite converter a sigla do estado sem depender do idioma do servidor.
import java.util.Locale;

// Reutiliza a lista de UFs válidas definida pelo domínio.
import br.com.clinicaintegrada.medico.domain.Medico;

// Verifica o formato do endereço de e-mail.
import jakarta.validation.constraints.Email;

// Impede valores nulos, vazios ou formados apenas por espaços.
import jakarta.validation.constraints.NotBlank;

// Valida o formato do CRM e a sigla da UF.
import jakarta.validation.constraints.Pattern;

// Limita o tamanho dos campos de acordo com a tabela medicos.
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para cadastrar ou atualizar um médico.
 *
 * Recebe apenas os dados cadastrais. O domínio controla o UUID,
 * a situação do cadastro e a data de criação.
 */
public record MedicoRequest(

        // 1. Nome completo do médico (obrigatório).
        @NotBlank(
                message = "O nome completo do médico é obrigatório."
        )
        @Size(
                max = 255,
                message = "O nome completo deve possuir no máximo 255 caracteres."
        )
        String nomeCompleto,

        // 2. Número do CRM. Permite zeros à esquerda, mas exige um número positivo.
        @NotBlank(
                message = "O CRM é obrigatório."
        )
        @Pattern(
                regexp = "(?!0+$)[0-9]{1,15}",
                message = "O CRM deve ser positivo e possuir de 1 a 15 dígitos."
        )
        String crm,

        // 3. Estado de emissão do registro profissional.
        @NotBlank(
                message = "A UF do CRM é obrigatória."
        )
        @Pattern(
                regexp = Medico.UFS,
                message = "Informe uma UF válida para o CRM."
        )
        String ufCrm,

        // 4. Especialidade principal de atuação do médico.
        @NotBlank(
                message = "A especialidade é obrigatória."
        )
        @Size(
                max = 120,
                message = "A especialidade deve possuir no máximo 120 caracteres."
        )
        String especialidade,

        // 5. Telefone para contato.
        @NotBlank(
                message = "O telefone é obrigatório."
        )
        @Size(
                max = 20,
                message = "O telefone deve possuir no máximo 20 caracteres."
        )
        String telefone,

        // 6. E-mail de contato, único por cadastro.
        @NotBlank(
                message = "O e-mail é obrigatório."
        )
        @Email(
                message = "Informe um e-mail válido."
        )
        @Size(
                max = 255,
                message = "O e-mail deve possuir no máximo 255 caracteres."
        )
        String email

) {

    /**
     * Construtor compacto do record.
     * Remove espaços das extremidades antes da validação do DTO
     * e aceita siglas de estados informadas em letras minúsculas.
     */
    public MedicoRequest {
        nomeCompleto = limpar(nomeCompleto);
        crm = limpar(crm);
        ufCrm = ufCrm == null ? null : ufCrm.strip().toUpperCase(Locale.ROOT);
        especialidade = limpar(especialidade);
        telefone = limpar(telefone);
        email = limpar(email);
    }

    /** Preserva valores nulos para que o @NotBlank indique os campos ausentes. */
    private static String limpar(String valor) {
        return valor == null ? null : valor.strip();
    }
}
