package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pacientes")
public class PacienteEntity {

	@Id
	private UUID id;
	
	@Column(name = "nome_completo", nullable = false, length = 255)
	private String nomeCompleto;
	
	// Construtor padrão necessário para o JPA
	protected PacienteEntity() {
	}
	
	// Construtor para criar uma nova entidade de paciente
	public PacienteEntity(UUID id, String nomeCompleto) {
		this.id = id;
		this.nomeCompleto = nomeCompleto;
	}
	
	// Conversão da entidade de domínio para a entidade de persistência (JPA)
	public static PacienteEntity fromDomain(Paciente paciente) {
		return new PacienteEntity(paciente.getId(), paciente.getNomeCompleto());
	}
	
	// Conversão a entidade de persistência (JPA) para o domínio
	public Paciente toDomain() {
		return new Paciente(id, nomeCompleto);
	}
	
	public UUID getId() {
		return id;
	}
	
	public String getNomeCompleto() {
		return nomeCompleto;
	}
}