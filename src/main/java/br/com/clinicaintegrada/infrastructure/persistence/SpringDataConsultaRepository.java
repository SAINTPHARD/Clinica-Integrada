package br.com.clinicaintegrada.infrastructure.persistence;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.StatusConsulta;

/** O Spring Data JPA gera as consultas a partir dos nomes dos métodos. */
public interface SpringDataConsultaRepository extends JpaRepository<Consulta, UUID> {

    /** Lista os registros vinculados ao paciente. */
    List<Consulta> findByPacienteId(UUID pacienteId);

    /** Lista os registros vinculados ao médico. */
    List<Consulta> findByMedicoId(UUID medicoId);

    /** Verifica a ocupação do horário ao criar um agendamento. */
    boolean existsByMedicoIdAndDataHoraAndStatus(
            UUID medicoId, LocalDateTime dataHora, StatusConsulta status);

    /** Desconsidera o próprio registro ao verificar a disponibilidade no reagendamento. */
    boolean existsByMedicoIdAndDataHoraAndStatusAndIdNot(
            UUID medicoId, LocalDateTime dataHora, StatusConsulta status, UUID id);
}
