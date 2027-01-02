package br.com.clinicaintegrada.consulta.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;

/**
 * Serviço de LEITURA (Query) do módulo de consultas.
 * Recupera agendamentos e histórico sem alterar os dados armazenados.
 */
public class ConsultaQueryService {

    private final ConsultaRepository consultaRepository;

    public ConsultaQueryService(ConsultaRepository consultaRepository) {
        this.consultaRepository = Objects.requireNonNull(
                consultaRepository,
                "ConsultaRepository não pode ser nulo."
        );
    }

    /** CRUD: R (Read - Leitura). Busca pelo identificador da consulta. */
    public Optional<Consulta> buscarPorId(UUID id) {
        Objects.requireNonNull(id, "ID da consulta não pode ser nulo.");
        return consultaRepository.buscarPorId(id);
    }

    /** CRUD: R (Read - Leitura). Inclui consultas agendadas, canceladas e realizadas. */
    public List<Consulta> listarTodas() {
        return consultaRepository.listarTodas();
    }

    /** CRUD: R (Read - Leitura). Recupera as consultas de um paciente. */
    public List<Consulta> listarPorPaciente(UUID pacienteId) {
        Objects.requireNonNull(pacienteId, "ID do paciente não pode ser nulo.");
        return consultaRepository.listarPorPaciente(pacienteId);
    }

    /** CRUD: R (Read - Leitura). Recupera as consultas de um médico. */
    public List<Consulta> listarPorMedico(UUID medicoId) {
        Objects.requireNonNull(medicoId, "ID do médico não pode ser nulo.");
        return consultaRepository.listarPorMedico(medicoId);
    }
}
