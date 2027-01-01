package br.com.clinicaintegrada.paciente.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Serviço de LEITURA (Query) do módulo de pacientes.
 *
 * Responsável apenas pelas operações de consulta — o "R" (Read) do CRUD.
 * Por que é Leitura: apenas busca e devolve dados já existentes,
 * sem criar, alterar ou excluir registros no sistema.
 */
public class ConsultaPacienteService {

    private final PacienteRepository pacienteRepository;

    public ConsultaPacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = Objects.requireNonNull(
                pacienteRepository,
                "PacienteRepository não pode ser nulo."
        );
    }

    /**
     * CRUD: R (Read - Leitura).
     * Por que é leitura: consulta um paciente específico pelo seu UUID
     * sem modificar o estado armazenado no repositório.
     */
    public Optional<Paciente> buscarPorId(UUID id) {
        Objects.requireNonNull(id, "ID do paciente não pode ser nulo.");
        return pacienteRepository.buscarPorId(id);
    }

    /**
     * CRUD: R (Read - Leitura).
     * Por que é leitura: retorna a lista de pacientes cadastrados
     * sem criar, alterar ou remover nenhum registro.
     */
    public List<Paciente> listarTodos() {
        return pacienteRepository.listarTodos();
    }
}
