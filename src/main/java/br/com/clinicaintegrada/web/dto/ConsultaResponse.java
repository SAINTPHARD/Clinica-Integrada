package br.com.clinicaintegrada.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.StatusConsulta;

/** DTO de resposta com os dados da consulta e a situação atual do agendamento. */
public record ConsultaResponse(
        UUID id,
        UUID pacienteId,
        UUID medicoId,
        LocalDateTime dataHora,
        StatusConsulta status,
        String observacoes,
        LocalDateTime criadoEm
) {

    /** Converte a entidade de domínio para o DTO, mantendo a versão interna ao JPA. */
    public static ConsultaResponse from(Consulta consulta) {
        return new ConsultaResponse(
                consulta.getId(),
                consulta.getPacienteId(),
                consulta.getMedicoId(),
                consulta.getDataHora(),
                consulta.getStatus(),
                consulta.getObservacoes(),
                consulta.getCriadoEm()
        );
    }
}
