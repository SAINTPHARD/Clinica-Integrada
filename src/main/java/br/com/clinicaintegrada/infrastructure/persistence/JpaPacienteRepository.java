package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Implementação de {@link PacienteRepository} persistindo os dados no PostgreSQL via Spring Data JPA.
 * Adaptador (Adapter) que implementa a interface PacienteRepository do domínio
 * usando o SpringDataPacienteRepository.
 */
public class JpaPacienteRepository implements PacienteRepository {

    private final SpringDataPacienteRepository springDataRepository;

    public JpaPacienteRepository(SpringDataPacienteRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    /**
     * CRUD: C (Create) e U (Update) - Escrita.
     * Salva um novo paciente ou atualiza o existente se o UUID já existir no banco.
     */
    @Override
    public Paciente salvar(Paciente paciente) {
        return springDataRepository.save(paciente);
    }

    /**
     * CRUD: R (Read) - Leitura.
     */
    @Override
    public Optional<Paciente> buscarPorId(UUID id) {
        return springDataRepository.findById(id);
    }

    /**
     * CRUD: R (Read) - Leitura.
     */
    @Override
    public List<Paciente> listarTodos() {
        return springDataRepository.findAll();
    }

    /**
     * CRUD: D (Delete) - Escrita.
     */
    @Override
    public void excluirPorId(UUID id) {
        springDataRepository.deleteById(id);
    }
}
