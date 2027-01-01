package br.com.clinicaintegrada.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;

/**
 * DTO de resposta para informações do paciente.
 * Representa os dados que serão retornados ao cliente após uma operação relacionada a pacientes.
 */
public record PacienteResponse(
        UUID id,
        String nomeCompleto,
        LocalDate dataNascimento,
        String sexo,
        String telefone,
        String email,
        String endereco,
        LocalDateTime criadoEm
) {

    /**
     * Converte uma entidade de domínio Paciente para o DTO de resposta HTTP.
     */
    public static PacienteResponse from(Paciente paciente) {
        return new PacienteResponse(
                paciente.getId(),
                paciente.getNomeCompleto(),
                paciente.getDataNascimento(),
                paciente.getSexo(),
                paciente.getTelefone(),
                paciente.getEmail(),
                paciente.getEndereco(),
                paciente.getCriadoEm()
        );
    }
}