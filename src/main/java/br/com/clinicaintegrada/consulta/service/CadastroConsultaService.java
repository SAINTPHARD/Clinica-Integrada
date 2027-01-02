package br.com.clinicaintegrada.consulta.service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;
import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Serviço de ESCRITA do módulo de consultas.
 * Coordena as regras que dependem dos cadastros de pacientes e médicos
 * e mantém a verificação da agenda e a gravação na mesma transação.
 */
public class CadastroConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

    public CadastroConsultaService(
            ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository) {

        this.consultaRepository = Objects.requireNonNull(consultaRepository, "ConsultaRepository não pode ser nulo.");
        this.pacienteRepository = Objects.requireNonNull(pacienteRepository, "PacienteRepository não pode ser nulo.");
        this.medicoRepository = Objects.requireNonNull(medicoRepository, "MedicoRepository não pode ser nulo.");
    }

    /**
     * CRUD: C (Create - Escrita).
     * Cria uma consulta AGENDADA e verifica o horário já ajustado para microssegundos.
     */
    @Transactional
    public Consulta agendar(UUID pacienteId, UUID medicoId, LocalDateTime dataHora, String observacoes) {
        Consulta consulta = new Consulta(pacienteId, medicoId, dataHora, observacoes);

        validarAgendamento(pacienteId, medicoId, consulta.getDataHora(), null);
        return consultaRepository.salvar(consulta);
    }

    /**
     * CRUD: U (Update - Escrita).
     * Valida o novo horário antes de modificar a consulta carregada pelo JPA.
     * Assim, um conflito preserva a reserva original.
     */
    @Transactional
    public Consulta reagendar(
            UUID id,
            UUID pacienteId,
            UUID medicoId,
            LocalDateTime dataHora,
            String observacoes) {

        Consulta consulta = buscarConsulta(id);
        LocalDateTime horario = Consulta.normalizarDataHora(dataHora);

        // Desconsidera somente a própria consulta na busca por horários ocupados.
        validarAgendamento(pacienteId, medicoId, horario, id);
        consulta.reagendar(pacienteId, medicoId, horario, observacoes);

        return consultaRepository.salvar(consulta);
    }

    /**
     * CRUD: U (Update - Escrita).
     * O cancelamento libera o horário sem remover o registro do histórico.
     */
    @Transactional
    public void cancelar(UUID id) {
        Consulta consulta = buscarConsulta(id);
        consulta.cancelar();
        consultaRepository.salvar(consulta);
    }

    /** CRUD: U (Update - Escrita). Registra a conclusão do atendimento. */
    @Transactional
    public void realizar(UUID id) {
        Consulta consulta = buscarConsulta(id);
        consulta.realizar();
        consultaRepository.salvar(consulta);
    }

    /** Localiza a consulta antes de alterar seu horário ou status. */
    private Consulta buscarConsulta(UUID id) {
        Objects.requireNonNull(id, "ID da consulta não pode ser nulo.");
        return consultaRepository.buscarPorId(id)
                .orElseThrow(() -> new NoSuchElementException("Consulta não encontrada para o ID: " + id));
    }

    /** Confere os vínculos e a disponibilidade do médico para o horário solicitado. */
    private void validarAgendamento(
            UUID pacienteId, UUID medicoId, LocalDateTime horario, UUID consultaIdIgnorada) {

        Objects.requireNonNull(pacienteId, "O ID do paciente é obrigatório.");
        Objects.requireNonNull(medicoId, "O ID do médico é obrigatório.");

        // 1. O paciente precisa estar cadastrado na clínica.
        if (pacienteRepository.buscarPorId(pacienteId).isEmpty()) {
            throw new NoSuchElementException("Paciente não encontrado para o ID: " + pacienteId);
        }

        // 2. A agenda só aceita reservas para médicos ativos.
        Medico medico = medicoRepository.buscarPorId(medicoId)
                .orElseThrow(() -> new NoSuchElementException("Médico não encontrado para o ID: " + medicoId));

        if (!medico.isAtivo()) {
            throw new IllegalStateException("Não é possível agendar uma consulta para um médico inativo.");
        }

        // 3. O índice único no PostgreSQL também protege contra gravações simultâneas.
        if (consultaRepository.existeConflitoHorario(medicoId, horario, consultaIdIgnorada)) {
            throw new IllegalStateException("O médico já possui uma consulta agendada neste horário.");
        }
    }
}
