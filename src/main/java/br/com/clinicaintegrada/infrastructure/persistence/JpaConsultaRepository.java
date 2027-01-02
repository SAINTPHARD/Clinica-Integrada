package br.com.clinicaintegrada.infrastructure.persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;
import br.com.clinicaintegrada.consulta.domain.StatusConsulta;

/** Adapta o contrato do domínio às operações do Spring Data JPA. */
public class JpaConsultaRepository implements ConsultaRepository {

    private final SpringDataConsultaRepository springDataRepository;

    public JpaConsultaRepository(SpringDataConsultaRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    /** CRUD: C e U (Escrita). Persiste o agendamento ou suas alterações. */
    @Override
    public Consulta salvar(Consulta consulta) {
        return springDataRepository.save(consulta);
    }

    /** CRUD: R (Leitura). Busca pelo UUID da consulta. */
    @Override
    public Optional<Consulta> buscarPorId(UUID id) {
        return springDataRepository.findById(id);
    }

    /** CRUD: R (Leitura). Inclui todos os status no histórico. */
    @Override
    public List<Consulta> listarTodas() {
        return springDataRepository.findAll();
    }

    /** CRUD: R (Leitura). Filtra pelo identificador do paciente. */
    @Override
    public List<Consulta> listarPorPaciente(UUID pacienteId) {
        return springDataRepository.findByPacienteId(pacienteId);
    }

    /** CRUD: R (Leitura). Filtra pelo identificador do médico. */
    @Override
    public List<Consulta> listarPorMedico(UUID medicoId) {
        return springDataRepository.findByMedicoId(medicoId);
    }

    /**
     * CRUD: R (Leitura).
     * Apenas consultas agendadas bloqueiam o horário do médico.
     */
    @Override
    public boolean existeConflitoHorario(UUID medicoId, LocalDateTime dataHora, UUID consultaIdIgnorada) {
        if (consultaIdIgnorada == null) {
            return springDataRepository.existsByMedicoIdAndDataHoraAndStatus(
                    medicoId, dataHora, StatusConsulta.AGENDADA);
        }

        // Permite manter o mesmo horário quando apenas os demais dados mudam.
        return springDataRepository.existsByMedicoIdAndDataHoraAndStatusAndIdNot(
                medicoId, dataHora, StatusConsulta.AGENDADA, consultaIdIgnorada);
    }
}
