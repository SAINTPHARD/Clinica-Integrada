package br.com.clinicaintegrada.paciente.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Classe Paciente
 * Representa um paciente no sistema de clínica integrada.
 * Responsável por armazenar informações e comportamentos relacionados a um paciente.
 */
public class Paciente {

	// 1. Atributos do paciente
	/**
	 * @UUID id é um identificador do paciente dentro do sistema. O final indica que, após a criação do objeto, essa referência não será trocada.
	 * @private : indica que o atributo é privado, ou seja, só pode ser acessado dentro da própria classe Paciente.
	 * @Objects.requireNonNull(id, "O ID do paciente não pode ser nulo.") : é uma verificação para garantir que o ID fornecido não seja nulo. Se for nulo, uma exceção será lançada com a mensagem especificada.
	 * @alterarNomeCompleto concentra a regra de que o nome não pode ser vazio ou conter apenas espaços.
	 * @trim() : remove espaços em branco no início e no final do nome completo.
	 */
	private final UUID id; // Identificador único do paciente
	private String nomeCompleto; // Nome do paciente
	
	public Paciente(UUID id, String nomeCompleto) {
		this.id = Objects.requireNonNull(id, "O ID do paciente não pode ser nulo.");
		alterarNomeCompleto(nomeCompleto);
	}
	
	public UUID getId() {
		return id;
	}
	
	public String getNomeCompleto() {
		return nomeCompleto;
	}
	
	public void alterarNomeCompleto(String nomeCompleto) {
		if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
			throw new IllegalArgumentException("O nome completo do paciente não pode ser nulo ou vazio.");
		}
		this.nomeCompleto = nomeCompleto.trim();
	}
}
