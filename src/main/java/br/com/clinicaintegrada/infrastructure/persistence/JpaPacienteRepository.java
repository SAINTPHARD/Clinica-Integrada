package br.com.clinicaintegrada.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.com.clinicaintegrada.paciente.domain.Paciente;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/**
 * Implementação de {@link PacienteRepository} persistindo os dados no PostgreSQL via Spring Data JPA.
 * o Adaptador (Adapter) que implementa a interface PacienteRepository do seu domínio 
 * usando o SpringDataPacienteRepository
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
        PacienteEntity entity = PacienteEntity.fromDomain(paciente);
        PacienteEntity salva = springDataRepository.save(entity);
        return salva.toDomain();
    }

    /**
     * CRUD: R (Read) - Leitura.
     */
    @Override
    public Optional<Paciente> buscarPorId(UUID id) {
        return springDataRepository.findById(id)
                .map(PacienteEntity::toDomain);
    }

    /**
     * CRUD: R (Read) - Leitura.
     */
    @Override
    public List<Paciente> ListarTodos() {
        return springDataRepository.findAll().stream()
                .map(PacienteEntity::toDomain)
                .toList();
    }

    /**
     * CRUD: D (Delete) - Escrita.
     */
    @Override
    public void excluirPorId(UUID id) {
        springDataRepository.deleteById(id);
    }
}