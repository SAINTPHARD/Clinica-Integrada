package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.clinicaintegrada.paciente.domain.Paciente;

/** Usa o mapeamento de Paciente para acessar a tabela public.pacientes. */
public interface SpringDataPacienteRepository extends JpaRepository<Paciente, UUID> {
}
