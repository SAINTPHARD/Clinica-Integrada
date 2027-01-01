package br.com.clinicaintegrada.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

public class InMemoryPacienteRepository implements PacienteRepository {

	// Armazenamento em memória thread-safe para simular o banco de dados.
	private final Map<UUID, Paciente> pacientes = new ConcurrentHashMap<>();

	/**
	 * CRUD: C (Create) e U (Update) - Escrita.
	 * Se o UUID ainda não existir, adiciona o paciente.
	 * Se o UUID já existir, substitui o registro atual (atualização).
	 */
	@Override
	public Paciente salvar(Paciente paciente) {
		pacientes.put(paciente.getId(), paciente);
		return paciente;
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Busca um paciente pelo seu UUID sem alterar o estado do mapa.
	 */
	@Override
	public Optional<Paciente> buscarPorId(UUID id) {
		return Optional.ofNullable(pacientes.get(id));
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Retorna uma cópia em lista de todos os pacientes armazenados.
	 */
	@Override
	public List<Paciente> listarTodos() {
		return new ArrayList<>(pacientes.values());
	}

	/**
	 * CRUD: D (Delete) - Escrita.
	 * Remove um paciente do mapa pelo seu UUID.
	 */
	@Override
	public void excluirPorId(UUID id) {
		pacientes.remove(id);
	}
}
