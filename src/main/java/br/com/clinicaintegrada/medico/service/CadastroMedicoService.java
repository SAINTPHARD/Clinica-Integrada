package br.com.clinicaintegrada.medico.service;

import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import br.com.clinicaintegrada.medico.domain.Medico;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;

/**
 * Serviço de ESCRITA do módulo de médicos.
 *
 * Responsável pelo cadastro, pela atualização dos dados
 * e pelas mudanças de situação do médico.
 */
public class CadastroMedicoService {

    private final MedicoRepository medicoRepository;

    public CadastroMedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = Objects.requireNonNull(
                medicoRepository,
                "MedicoRepository não pode ser nulo."
        );
    }

    /**
     * CRUD: C (Create - Escrita).
     * O domínio valida os dados, gera o UUID e inicia o cadastro como ativo.
     * O banco garante a unicidade do e-mail e da combinação de CRM e UF.
     */
    public Medico cadastrar(
            String nomeCompleto,
            String crm,
            String ufCrm,
            String especialidade,
            String telefone,
            String email) {

        Medico medico = new Medico(
                nomeCompleto,
                crm,
                ufCrm,
                especialidade,
                telefone,
                email);

        return medicoRepository.salvar(medico);
    }

    /**
     * CRUD: U (Update - Escrita).
     * Atualiza os dados na mesma transação da consulta, preservando
     * o UUID, a data de criação e a situação atual do médico.
     */
    @Transactional
    public Medico atualizar(
            UUID id,
            String nomeCompleto,
            String crm,
            String ufCrm,
            String especialidade,
            String telefone,
            String email) {

        Medico medico = buscarMedico(id);

        medico.atualizarDados(
                nomeCompleto,
                crm,
                ufCrm,
                especialidade,
                telefone,
                email);

        return medicoRepository.salvar(medico);
    }

    /**
     * CRUD: D (Delete - Escrita).
     * Realiza a exclusão lógica. O cadastro deixa de aparecer na lista
     * de médicos ativos, mas permanece disponível para consulta.
     */
    @Transactional
    public void excluir(UUID id) {
        Medico medico = buscarMedico(id);
        medico.inativar();
        medicoRepository.salvar(medico);
    }

    /**
     * CRUD: U (Update - Escrita).
     * Reativa o cadastro original sem criar outro registro para o mesmo CRM.
     */
    @Transactional
    public Medico ativar(UUID id) {
        Medico medico = buscarMedico(id);
        medico.ativar();
        return medicoRepository.salvar(medico);
    }

    /**
     * Localiza o cadastro antes de qualquer alteração.
     * Interrompe a operação quando o UUID não existe no repositório.
     */
    private Medico buscarMedico(UUID id) {
        Objects.requireNonNull(id, "ID do médico não pode ser nulo.");

        return medicoRepository.buscarPorId(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Médico não encontrado para o ID: " + id));
    }
}
