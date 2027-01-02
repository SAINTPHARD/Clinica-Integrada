// Objetos de transferência de dados da camada Web.
package br.com.clinicaintegrada.web.dto;

// Representam a data e hora da consulta e os identificadores dos cadastros.
import java.time.LocalDateTime;
import java.util.UUID;

// Exige que o horário informado esteja no futuro.
import jakarta.validation.constraints.Future;

// Impede a ausência dos campos obrigatórios.
import jakarta.validation.constraints.NotNull;

// Limita o tamanho das observações.
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada utilizado no agendamento e no reagendamento.
 * O status é controlado pelos métodos de negócio da consulta.
 */
public record ConsultaRequest(

        // 1. Identificador do paciente que será atendido.
        @NotNull(message = "O ID do paciente é obrigatório.")
        UUID pacienteId,

        // 2. Identificador do médico responsável pelo atendimento.
        @NotNull(message = "O ID do médico é obrigatório.")
        UUID medicoId,

        // 3. Data e hora pretendidas para a consulta.
        @NotNull(message = "A data e a hora da consulta são obrigatórias.")
        @Future(message = "A data e a hora da consulta devem estar no futuro.")
        LocalDateTime dataHora,

        // 4. Observações opcionais, respeitando o limite da tabela consultas.
        @Size(max = 500, message = "As observações devem possuir no máximo 500 caracteres.")
        String observacoes
) {

    /** Remove espaços das extremidades antes de validar o tamanho do texto. */
    public ConsultaRequest {
        if (observacoes != null) {
            observacoes = observacoes.strip();
            if (observacoes.isEmpty()) {
                observacoes = null;
            }
        }
    }
}
