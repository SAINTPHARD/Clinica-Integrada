package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Interface SpringDataPacienteRepository
 * Extende JpaRepository para fornecer operações de persistência para a entidade PacienteEntity.
 * Interface do Spring Data JPA que gera automaticamente os comandos SQL :
 * (INSERT, UPDATE, SELECT, DELETE) para o PostgreSQL:
 */
public interface SpringDataPacienteRepository extends JpaRepository<PacienteEntity, UUID> {

}
