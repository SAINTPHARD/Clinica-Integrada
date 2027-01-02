package br.com.clinicaintegrada.medico.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Contrato de persistência (Port) do módulo de médicos.
 * O domínio define O QUE precisa ser feito, sem conhecer JPA ou PostgreSQL.
 */
public interface MedicoRepository {

    /**
     * Salva um novo médico ou atualiza um existente.
     */
    Medico salvar(Medico medico);

    /**
     * Busca um médico pelo seu identificador único (UUID).
     */
    Optional<Medico> buscarPorId(UUID id);

    /**
     * Busca um médico pela combinação única (CRM + UF).
     */
    Optional<Medico> buscarPorCrmEUf(String crm, String ufCrm);

    /**
     * Busca um médico pelo e-mail único.
     */
    Optional<Medico> buscarPorEmail(String email);

    /**
     * Retorna todos os médicos cadastrados (ativos e inativos).
     */
    List<Medico> listarTodos();

    /**
     * Retorna apenas os médicos ativos no sistema.
     */
    List<Medico> listarAtivos();

    /**
     * Remove fisicamente um médico pelo ID (caso necessário em testes ou admin).
     */
    void excluirPorId(UUID id);
}