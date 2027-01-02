package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;

public class JpaMedicoRepository implements MedicoRepository {

	private final SpringDataMedicoRepository springDataRepository;

	public JpaMedicoRepository(SpringDataMedicoRepository springDataRepository) {
		this.springDataRepository = springDataRepository;
	}

	/**
	 * CRUD: C (Create) e U (Update) - Escrita.
	 * Salva um novo médico ou atualiza o existente se o UUID já existir no banco.
	 */
	@Override
	public Medico salvar(Medico medico) {
		return springDataRepository.save(medico);
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Busca um médico pelo seu identificador único (UUID).
	 */
	@Override
	public Optional<Medico> buscarPorId(UUID id) {
		return springDataRepository.findById(id);
	}

	/**
	 * CRUD: R (Read) - Leitura. 
	 * Busca um médico pela combinação única (CRM + UF).
	 */
	@Override
	public Optional<Medico> buscarPorCrmEUf(String crm, String ufCrm) {
		return springDataRepository.findByCrmAndUfCrm(crm, ufCrm);
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Busca um médico pelo e-mail único.
	 */
	@Override
	public Optional<Medico> buscarPorEmail(String email) {
		return springDataRepository.findByEmail(email);
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Retorna todos os médicos cadastrados (ativos e inativos).
	 */
	@Override
	public List<Medico> listarTodos() {
		return springDataRepository.findAll();
	}

	/**
	 * CRUD: R (Read) - Leitura.
	 * Retorna apenas os médicos ativos no sistema.
	 */
	@Override
	public List<Medico> listarAtivos() {
		return springDataRepository.findByAtivoTrue();
	}

	/**
	 * CRUD: D (Delete) - Escrita.
	 * Remove fisicamente um médico pelo ID (caso necessário em testes ou admin).
	 */
	@Override
	public void excluirPorId(UUID id) {
		springDataRepository.deleteById(id);
	}
}
