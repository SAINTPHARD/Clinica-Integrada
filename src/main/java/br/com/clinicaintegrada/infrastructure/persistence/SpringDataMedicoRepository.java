package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.clinicaintegrada.medico.domain.Medico;

public interface SpringDataMedicoRepository extends JpaRepository<Medico, UUID> {

	// Busca um médico pelo seu CRM e UF do CRM, garantindo que a combinação seja
	// única.
	Optional<Medico> findByCrmAndUfCrm(String crm, String ufCrm);

	/** Busca um médico pelo seu e-mail único. */
	Optional<Medico> findByEmail(String email);

	/** Retorna apenas os médicos ativos no sistema. */
	List<Medico> findByAtivoTrue();

}
