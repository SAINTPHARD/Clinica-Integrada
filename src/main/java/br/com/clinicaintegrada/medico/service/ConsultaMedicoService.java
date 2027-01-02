package br.com.clinicaintegrada.medico.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;

/**
 * Serviço de LEITURA (Query) do módulo de médicos.
 *
 * Responsável pelas consultas do CRUD, sem modificar
 * os dados cadastrais nem a situação do médico.
 */
public class ConsultaMedicoService {

    private final MedicoRepository medicoRepository;

    public ConsultaMedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = Objects.requireNonNull(
                medicoRepository,
                "MedicoRepository não pode ser nulo."
        );
    }

    /**
     * CRUD: R (Read - Leitura).
     * Busca o médico pelo UUID, inclusive quando o cadastro está inativo.
     */
    public Optional<Medico> buscarPorId(UUID id) {
        Objects.requireNonNull(id, "ID do médico não pode ser nulo.");
        return medicoRepository.buscarPorId(id);
    }

    /**
     * CRUD: R (Read - Leitura).
     * O mesmo número de CRM pode existir em estados diferentes.
     * Normaliza os dois valores da mesma forma que no cadastro.
     */
    public Optional<Medico> buscarPorCrmEUf(String crm, String ufCrm) {
        return medicoRepository.buscarPorCrmEUf(
                Medico.normalizarCrm(crm),
                Medico.normalizarUf(ufCrm)
        );
    }

    /**
     * CRUD: R (Read - Leitura).
     * Consulta o e-mail em minúsculas, conforme armazenado pelo domínio.
     */
    public Optional<Medico> buscarPorEmail(String email) {
        Objects.requireNonNull(email, "E-mail do médico não pode ser nulo.");
        return medicoRepository.buscarPorEmail(email.strip().toLowerCase(Locale.ROOT));
    }

    /**
     * CRUD: R (Read - Leitura).
     * Retorna todos os médicos cadastrados, tanto ativos quanto inativos.
     */
    public List<Medico> listarTodos() {
        return medicoRepository.listarTodos();
    }

    /**
     * CRUD: R (Read - Leitura).
     * Filtra os médicos ativos diretamente no repositório.
     */
    public List<Medico> listarAtivos() {
        return medicoRepository.listarAtivos();
    }
}
