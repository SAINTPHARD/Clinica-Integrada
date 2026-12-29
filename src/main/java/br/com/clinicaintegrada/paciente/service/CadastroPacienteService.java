package br.com.clinicaintegrada.paciente.service;

import java.util.Objects;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Classe CadastroPacienteService
 * Responsável por gerenciar o cadastro de pacientes no sistema de clínica integrada.
 */
public class CadastroPacienteService {

	// 1. Atributos do serviço
	private final PacienteRepository pacienteRepository;
	
	// 2. Construtor do serviço para injetar o repositório de pacientes
	public CadastroPacienteService(PacienteRepository pacienteRepository) {
		this.pacienteRepository = Objects.requireNonNull(
				pacienteRepository, 
				"O repositório de pacientes não pode ser nulo."
		);
	}
	
	// 3. Método para cadastrar um paciente
	public Paciente cadastrar(String nomeCompleto) {
	    Paciente paciente = new Paciente(UUID.randomUUID(), nomeCompleto);

	    return pacienteRepository.salvar(paciente);
	}
}
