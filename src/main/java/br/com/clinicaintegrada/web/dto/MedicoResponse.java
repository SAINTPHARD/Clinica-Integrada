package br.com.clinicaintegrada.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.clinicaintegrada.medico.domain.Medico;

/**
 * DTO de resposta para informações do médico.
 * Inclui a situação do cadastro e mantém o controle de versão interno ao JPA.
 */
public record MedicoResponse(
        UUID id,
        String nomeCompleto,
        String crm,
        String ufCrm,
        String especialidade,
        String telefone,
        String email,
        boolean ativo,
        LocalDateTime criadoEm
) {

    /**
     * Converte a entidade de domínio em uma resposta HTTP
     * com os dados já normalizados pelo domínio.
     */
    public static MedicoResponse from(Medico medico) {
        return new MedicoResponse(
                medico.getId(),
                medico.getNomeCompleto(),
                medico.getCrm(),
                medico.getUfCrm(),
                medico.getEspecialidade(),
                medico.getTelefone(),
                medico.getEmail(),
                medico.isAtivo(),
                medico.getCriadoEm()
        );
    }
}
