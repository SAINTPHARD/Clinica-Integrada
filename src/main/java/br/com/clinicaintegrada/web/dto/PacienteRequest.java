// Define o pacote responsável pelos objetos
// de transferência de dados da camada Web.
package br.com.clinicaintegrada.web.dto;

// Representa uma data sem horário (usado na data de nascimento).
import java.time.LocalDate;

// Valida se a String possui formato de e-mail válido.
import jakarta.validation.constraints.Email;

// Importa a anotação que impede valores nulos,
// textos vazios ou formados apenas por espaços.
import jakarta.validation.constraints.NotBlank;

// Valida se a data informada está no passado.
import jakarta.validation.constraints.Past;

// Importa a anotação que permite estabelecer
// limites mínimos e máximos de tamanho.
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada responsável por receber os dados
 * necessários para cadastrar ou atualizar um paciente.
 *
 * Responsabilidades:
 * - Receber os dados enviados pelo cliente.
 * - Declarar as regras de validação da entrada.
 * - Remover espaços desnecessários das extremidades.
 * - Disponibilizar os dados para o controller.
 */
public record PacienteRequest(

        // 1. Nome completo (obrigatório).
        @NotBlank(
                message = "O nome completo do paciente é obrigatório."
        )
        @Size(
                max = 255,
                message = "O nome completo deve possuir no máximo 255 caracteres."
        )
        String nomeCompleto,

        // 2. Data de nascimento (opcional por enquanto, mas se informada deve estar no passado).
        @Past(
                message = "A data de nascimento deve estar no passado."
        )
        LocalDate dataNascimento,

        // 3. Sexo (opcional, respeitando o limite de 10 caracteres da tabela pacientes).
        @Size(
                max = 10,
                message = "O sexo deve possuir no máximo 10 caracteres."
        )
        String sexo,

        // 4. Telefone (opcional, respeitando o limite de 20 caracteres).
        @Size(
                max = 20,
                message = "O telefone deve possuir no máximo 20 caracteres."
        )
        String telefone,

        // 5. E-mail (opcional, mas se informado precisa ter formato válido).
        @Email(
                message = "Informe um e-mail válido."
        )
        @Size(
                max = 255,
                message = "O e-mail deve possuir no máximo 255 caracteres."
        )
        String email,

        // 6. Endereço (opcional, respeitando o limite de 255 caracteres).
        @Size(
                max = 255,
                message = "O endereço deve possuir no máximo 255 caracteres."
        )
        String endereco

) {

    /**
     * Construtor compacto do record.
     *
     * Executado durante a criação de uma instância de PacienteRequest.
     * Responsável por normalizar os textos recebidos antes de armazená-los no objeto.
     */
    public PacienteRequest {
        if (nomeCompleto != null) {
            nomeCompleto = nomeCompleto.trim();
        }
        sexo = normalizarOpcional(sexo);
        telefone = normalizarOpcional(telefone);
        email = normalizarOpcional(email);
        endereco = normalizarOpcional(endereco);
    }

    /**
     * Remove espaços das extremidades e converte strings vazias em null
     * para evitar gravar texto em branco no banco de dados.
     */
    private static String normalizarOpcional(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }
}