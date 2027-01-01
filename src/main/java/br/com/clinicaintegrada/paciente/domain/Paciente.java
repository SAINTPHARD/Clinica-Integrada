package br.com.clinicaintegrada.paciente.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Classe Paciente
 * Representa um paciente no sistema de clínica integrada.
 * Responsável por armazenar informações e comportamentos relacionados a um paciente.
 */
@Entity
@Table(name = "pacientes", schema = "public")
public class Paciente {

	// O identificador é atribuído na criação do paciente.
	@Id
	private UUID id; // Identificador único do paciente

	@Column(name = "nome_completo", nullable = false, length = 255)
	private String nomeCompleto; // Nome do paciente

	@Column(name = "data_nascimento")
	private LocalDate dataNascimento;

	@Column(name = "sexo", length = 10)
	private String sexo;

	@Column(name = "telefone", length = 20)
	private String telefone;

	@Column(name = "email", length = 255)
	private String email;

	@Column(name = "endereco", length = 255)
	private String endereco;

	@Column(name = "criado_em", updatable = false)
	private LocalDateTime criadoEm; // Data e hora de criação do registro

	/**
	 * Construtor padrão sem argumentos exigido pelo JPA/Hibernate.
	 */
	protected Paciente() {
	}

	/**
	 * Construtor da classe Paciente com ID e nome (mantém compatibilidade com os testes existentes).
	 * Gera a data de criação automaticamente.
	 *
	 * @param id           identificador único do paciente
	 * @param nomeCompleto nome completo do paciente
	 */
	public Paciente(UUID id, String nomeCompleto) {
		this(id, nomeCompleto, null, null, null, null, null, null);
	}

	/**
	 * Construtor completo para novos cadastros de paciente.
	 * Gera o UUID e a data de criação automaticamente.
	 */
	public Paciente(
			String nomeCompleto,
			LocalDate dataNascimento,
			String sexo,
			String telefone,
			String email,
			String endereco) {
		this(
				UUID.randomUUID(),
				nomeCompleto,
				dataNascimento,
				sexo,
				telefone,
				email,
				endereco,
				null);
	}

	/**
	 * Construtor completo (útil para reconstituir um paciente ou em testes).
	 */
	public Paciente(
			UUID id,
			String nomeCompleto,
			LocalDate dataNascimento,
			String sexo,
			String telefone,
			String email,
			String endereco,
			LocalDateTime criadoEm) {
		this.id = Objects.requireNonNull(id, "O ID do paciente não pode ser nulo.");
		atualizarDados(nomeCompleto, dataNascimento, sexo, telefone, email, endereco);
		// Usa a precisão do TIMESTAMP do PostgreSQL já na resposta do cadastro.
		this.criadoEm = criadoEm != null ? criadoEm : LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
	}

	// 2. Comportamentos / Regras de negócio

	public void alterarNomeCompleto(String nomeCompleto) {
		if (nomeCompleto == null || nomeCompleto.trim().isEmpty()) {
			throw new IllegalArgumentException("O nome completo do paciente não pode ser nulo ou vazio.");
		}
		this.nomeCompleto = nomeCompleto.trim();
	}

	/**
	 * Atualiza os dados cadastrais do paciente preservando o ID e a data de criação originais.
	 */
	public void atualizarDados(
			String nomeCompleto,
			LocalDate dataNascimento,
			String sexo,
			String telefone,
			String email,
			String endereco) {
		alterarNomeCompleto(nomeCompleto);
		this.dataNascimento = dataNascimento;
		this.sexo = normalizarOpcional(sexo);
		this.telefone = normalizarOpcional(telefone);
		this.email = normalizarOpcional(email);
		this.endereco = normalizarOpcional(endereco);
	}

	private String normalizarOpcional(String valor) {
		return (valor == null || valor.trim().isEmpty()) ? null : valor.trim();
	}

	// 3. Getters

	public UUID getId() {
		return id;
	}

	public String getNomeCompleto() {
		return nomeCompleto;
	}

	public LocalDate getDataNascimento() {
		return dataNascimento;
	}

	public String getSexo() {
		return sexo;
	}

	public String getTelefone() {
		return telefone;
	}

	public String getEmail() {
		return email;
	}

	public String getEndereco() {
		return endereco;
	}

	public LocalDateTime getCriadoEm() {
		return criadoEm;
	}
}
