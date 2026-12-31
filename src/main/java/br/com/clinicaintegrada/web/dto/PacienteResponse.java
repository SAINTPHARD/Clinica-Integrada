package br.com.clinicaintegrada.web.dto;

import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;

/**
 * DTO de resposta para informações do paciente.
 * Representa os dados que serão retornados ao cliente após uma operação relacionada a pacientes.
 */
public record PacienteResponse(
		UUID id,
		String nomeCompleto
		) {
	public static PacienteResponse from(Paciente paciente) {
		return new PacienteResponse(paciente.getId(), paciente.getNomeCompleto());
	}
}