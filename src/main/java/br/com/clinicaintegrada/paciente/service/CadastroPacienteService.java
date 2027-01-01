package br.com.clinicaintegrada.paciente.service;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Responsável pelas operações que modificam o estado do sistema — o "C", "U" e "D" do CRUD.
 * Por que é Escrita: cria novos registros, altera dados existentes ou remove pacientes.
 */
public class CadastroPacienteService {

    private final PacienteRepository pacienteRepository;

    public CadastroPacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = Objects.requireNonNull(
                pacienteRepository,
                "PacienteRepository não pode ser nulo."
        );
    }

    /** Mantém o cadastro apenas pelo nome quando os demais dados não estão disponíveis. */
    public Paciente cadastrar(String nomeCompleto) {
        return cadastrar(nomeCompleto, null, null, null, null, null);
    }

    /**
     * CRUD: C (Create - Escrita).
     * Por que é escrita: cria uma nova instância de Paciente com um novo UUID
     * e grava esse registro no repositório.
     */
    public Paciente cadastrar(
            String nomeCompleto,
            LocalDate dataNascimento,
            String sexo,
            String telefone,
            String email,
            String endereco) {

        Paciente paciente = new Paciente(
                nomeCompleto,
                dataNascimento,
                sexo,
                telefone,
                email,
                endereco);

        return pacienteRepository.salvar(paciente);
    }

    /**
     * CRUD: U (Update - Escrita).
     * Por que é escrita: busca o paciente existente (mesmo UUID), atualiza seus dados
     * preservando o ID e a data de criação originais, e salva no repositório.
     */
    @Transactional
    public Paciente atualizar(
            UUID id,
            String nomeCompleto,
            LocalDate dataNascimento,
            String sexo,
            String telefone,
            String email,
            String endereco) {

        Objects.requireNonNull(id, "ID do paciente não pode ser nulo.");

        Paciente paciente = pacienteRepository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Paciente não encontrado para o ID: " + id));

        paciente.atualizarDados(
                nomeCompleto,
                dataNascimento,
                sexo,
                telefone,
                email,
                endereco);

        return pacienteRepository.salvar(paciente);
    }

    /**
     * CRUD: D (Delete - Escrita).
     * Por que é escrita: remove um paciente do repositório,
     * alterando o conjunto de dados armazenados.
     */
    public void excluir(UUID id) {
        Objects.requireNonNull(id, "ID do paciente não pode ser nulo.");
        pacienteRepository.excluirPorId(id);
    }
}
