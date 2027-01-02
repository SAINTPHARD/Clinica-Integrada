package br.com.clinicaintegrada.consulta.domain;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Contrato de persistência (Port) do módulo de consultas. */
public interface ConsultaRepository {

    /** Salva uma nova consulta ou atualiza o registro com o mesmo UUID. */
    Consulta salvar(Consulta consulta);

    /** Busca a consulta pelo seu identificador único. */
    Optional<Consulta> buscarPorId(UUID id);

    /** Retorna todas as consultas, independentemente do status. */
    List<Consulta> listarTodas();

    /** Retorna o histórico e os agendamentos do paciente. */
    List<Consulta> listarPorPaciente(UUID pacienteId);

    /** Retorna o histórico e os agendamentos do médico. */
    List<Consulta> listarPorMedico(UUID medicoId);

    /**
     * Verifica se outra consulta AGENDADA ocupa o horário do médico.
     * No cadastro, o ID ignorado é nulo. No reagendamento, é o da própria consulta.
     */
    boolean existeConflitoHorario(UUID medicoId, LocalDateTime dataHora, UUID consultaIdIgnorada);
}
