package br.com.clinicaintegrada.paciente.service;

import java.util.Objects;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Serviço de ESCRITA (Command) do módulo de pacientes.
 *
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

    /**
     * CRUD: C (Create - Escrita).
     * Por que é escrita: cria uma nova instância de Paciente com um novo UUID
     * e grava esse registro no repositório.
     */
    public Paciente cadastrar(String nomeCompleto) {
        Paciente paciente = new Paciente(UUID.randomUUID(), nomeCompleto);
        return pacienteRepository.salvar(paciente);
    }

    /**
     * CRUD: U (Update - Escrita).
     * Por que é escrita: substitui os dados de um paciente existente (mesmo UUID),
     * alterando o estado atual armazenado no repositório.
     */
    public Paciente atualizar(UUID id, String nomeCompleto) {
        Objects.requireNonNull(id, "ID do paciente não pode ser nulo.");

        if (pacienteRepository.buscarPorId(id).isEmpty()) {
            throw new IllegalArgumentException("Paciente não encontrado para o ID: " + id);
        }

        Paciente pacienteAtualizado = new Paciente(id, nomeCompleto);
        return pacienteRepository.salvar(pacienteAtualizado);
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