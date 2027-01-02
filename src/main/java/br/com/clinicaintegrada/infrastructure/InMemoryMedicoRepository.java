package br.com.clinicaintegrada.infrastructure;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;

/**
 * Repositório em memória para os testes unitários do módulo de médicos.
 * As restrições de unicidade do PostgreSQL são verificadas nos testes de integração.
 */
public class InMemoryMedicoRepository implements MedicoRepository {

	// Cada instância mantém os próprios cadastros, identificados pelo UUID.
	private final Map<UUID, Medico> medicos = new ConcurrentHashMap<>();

	/**
	 * CRUD: C (Create) e U (Update) - Escrita.
	 * Adiciona o médico ou substitui o cadastro com o mesmo UUID.
	 */
	@Override
	public Medico salvar(Medico medico) {
		medicos.put(medico.getId(), medico);
		return medico;
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Busca pelo UUID, inclusive quando o médico está inativo.
	 */
	@Override
	public Optional<Medico> buscarPorId(UUID id) {
		return Optional.ofNullable(medicos.get(id));
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Compara o número e a UF já normalizados pelo serviço de consulta.
	 */
	@Override
	public Optional<Medico> buscarPorCrmEUf(String crm, String ufCrm) {
		return medicos.values().stream()
				.filter(medico -> medico.getCrm().equals(crm) && medico.getUfCrm().equals(ufCrm))
				.findFirst();
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Busca o e-mail conforme armazenado no cadastro.
	 */
	@Override
	public Optional<Medico> buscarPorEmail(String email) {
		return medicos.values().stream()
				.filter(medico -> medico.getEmail().equals(email))
				.findFirst();
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Retorna uma cópia da lista de médicos ativos e inativos.
	 */
	@Override
	public List<Medico> listarTodos() {
		return new ArrayList<>(medicos.values());
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Filtra os médicos ativos sem remover os inativos do mapa.
	 */
	@Override
	public List<Medico> listarAtivos() {
		return medicos.values().stream()
				.filter(Medico::isAtivo)
				.toList();
	}

	/**
	 * CRUD: D (Delete) - Escrita.
	 * Remove fisicamente o registro. A exclusão lógica cabe ao serviço de cadastro.
	 */
	@Override
	public void excluirPorId(UUID id) {
		medicos.remove(id);
	}
}
