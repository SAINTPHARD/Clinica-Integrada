package br.com.clinicaintegrada.consulta.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Representa uma consulta médica e controla as mudanças de horário e situação.
 * Os identificadores vinculam a consulta ao paciente e ao médico cadastrados.
 */
@Entity
@Table(name = "consultas", schema = "public")
public class Consulta {

    // ==================================================
    // 1. ATRIBUTOS DA CONSULTA
    // ==================================================

    // Identificador único do agendamento, preservado mesmo após o cancelamento.
    @Id
    private UUID id;

    // Chaves estrangeiras para os cadastros de paciente e médico.
    @Column(name = "paciente_id", nullable = false)
    private UUID pacienteId;

    @Column(name = "medico_id", nullable = false)
    private UUID medicoId;

    // Data e hora reservadas na agenda do médico.
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    // Grava o nome do status no banco, independentemente da ordem dos valores no enum.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusConsulta status;

    // Informação complementar opcional do agendamento.
    @Column(length = 500)
    private String observacoes;

    // Data original do cadastro. O reagendamento não modifica este campo.
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    // Evita que duas alterações simultâneas sobrescrevam a mesma consulta.
    @Version
    @Column(nullable = false)
    private Long versao;

    // ==================================================
    // 2. CONSTRUTORES
    // ==================================================

    /** Construtor sem argumentos exigido pelo JPA/Hibernate. */
    protected Consulta() {
    }

    /** Gera o UUID de uma nova consulta. */
    public Consulta(UUID pacienteId, UUID medicoId, LocalDateTime dataHora, String observacoes) {
        this(UUID.randomUUID(), pacienteId, medicoId, dataHora, observacoes);
    }

    /** Permite informar explicitamente o identificador nos testes de domínio. */
    public Consulta(UUID id, UUID pacienteId, UUID medicoId, LocalDateTime dataHora, String observacoes) {
        this.id = Objects.requireNonNull(id, "O identificador da consulta não pode ser nulo.");
        this.status = StatusConsulta.AGENDADA;
        reagendar(pacienteId, medicoId, dataHora, observacoes);
        this.criadoEm = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    /** Preenche a data de criação antes do INSERT caso ainda não tenha sido definida. */
    @PrePersist
    public void prePersist() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        }
    }

    // ==================================================
    // 3. COMPORTAMENTOS E REGRAS DE NEGÓCIO
    // ==================================================

    /**
     * Atualiza uma consulta agendada, preservando o UUID e a data de criação.
     * Valida todos os dados antes de alterar o primeiro atributo.
     */
    public void reagendar(UUID pacienteId, UUID medicoId, LocalDateTime dataHora, String observacoes) {
        exigirAgendada();

        UUID pacienteValidado = Objects.requireNonNull(pacienteId, "O ID do paciente é obrigatório.");
        UUID medicoValidado = Objects.requireNonNull(medicoId, "O ID do médico é obrigatório.");
        LocalDateTime horarioValidado = normalizarDataHora(dataHora);
        String observacoesValidadas = normalizarObservacoes(observacoes);

        this.pacienteId = pacienteValidado;
        this.medicoId = medicoValidado;
        this.dataHora = horarioValidado;
        this.observacoes = observacoesValidadas;
    }

    /**
     * Usa a precisão do PostgreSQL tanto na busca de conflitos quanto na gravação.
     * Após o truncamento, o horário ainda precisa estar no futuro.
     */
    public static LocalDateTime normalizarDataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new IllegalArgumentException("A data e a hora da consulta são obrigatórias.");
        }

        LocalDateTime horario = dataHora.truncatedTo(ChronoUnit.MICROS);
        if (!horario.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data e a hora da consulta devem estar no futuro.");
        }
        return horario;
    }

    /** Trata o texto em branco como ausência de observações. */
    private static String normalizarObservacoes(String observacoes) {
        if (observacoes == null || observacoes.isBlank()) {
            return null;
        }

        String texto = observacoes.strip();
        if (texto.length() > 500) {
            throw new IllegalArgumentException("As observações devem possuir no máximo 500 caracteres.");
        }
        return texto;
    }

    /** Libera o horário do médico sem apagar o histórico da consulta. */
    public void cancelar() {
        exigirAgendada();
        status = StatusConsulta.CANCELADA;
    }

    /** Registra a conclusão do atendimento. */
    public void realizar() {
        exigirAgendada();
        status = StatusConsulta.REALIZADA;
    }

    /** Impede novas alterações depois do cancelamento ou da realização. */
    private void exigirAgendada() {
        if (status != StatusConsulta.AGENDADA) {
            throw new IllegalStateException("A consulta não pode ser alterada com o status " + status + ".");
        }
    }

    // ==================================================
    // 4. GETTERS
    // ==================================================

    public UUID getId() {
        return id;
    }

    public UUID getPacienteId() {
        return pacienteId;
    }

    public UUID getMedicoId() {
        return medicoId;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public StatusConsulta getStatus() {
        return status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public Long getVersao() {
        return versao;
    }
}
