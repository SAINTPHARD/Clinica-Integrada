package br.com.clinicaintegrada.paciente.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
/**
 * Interface PacienteRepository
 * Define os métodos para persistência e recuperação de objetos Paciente.
 */
public interface PacienteRepository {

    Paciente salvar(Paciente paciente);

    Optional<Paciente> buscarPorId(UUID id);
    
    List<Paciente> listarTodos();

	void excluirPorId(UUID id);
}
