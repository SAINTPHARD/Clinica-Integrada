package br.com.clinicaintegrada.paciente.service;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Serviço responsável por gerenciar o cadastro e a consulta de pacientes.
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
     * Cadastra um novo paciente gerando um identificador único (UUID).
     */
    public Paciente cadastrar(String nomeCompleto) {
        Paciente paciente = new Paciente(UUID.randomUUID(), nomeCompleto);
        return pacienteRepository.salvar(paciente);
    }

    /**
     * Consulta um paciente pelo seu identificador único (UUID).
     */
    public Optional<Paciente> buscarPorId(UUID id) {
        Objects.requireNonNull(id, "ID do paciente não pode ser nulo.");
        return pacienteRepository.buscarPorId(id);
    }
}