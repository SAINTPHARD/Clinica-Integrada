package br.com.clinicaintegrada.infrastructure;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import br.com.clinicaintegrada.consulta.domain.Consulta;
import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;
import br.com.clinicaintegrada.consulta.domain.StatusConsulta;

/** Repositório em memória exclusivo dos testes unitários de consultas. */
public class InMemoryConsultaRepository implements ConsultaRepository {

    // Cada teste cria sua própria agenda, sem compartilhar dados com os demais.
    private final Map<UUID, Consulta> consultas = new ConcurrentHashMap<>();

    /** CRUD: C e U (Escrita). Adiciona ou atualiza a consulta pelo UUID. */
    @Override
    public Consulta salvar(Consulta consulta) {
        consultas.put(consulta.getId(), consulta);
        return consulta;
    }

    /** CRUD: R (Leitura). Busca o registro sem alterar o mapa. */
    @Override
    public Optional<Consulta> buscarPorId(UUID id) {
        return Optional.ofNullable(consultas.get(id));
    }

    /** CRUD: R (Leitura). Devolve uma cópia da lista de consultas. */
    @Override
    public List<Consulta> listarTodas() {
        return new ArrayList<>(consultas.values());
    }

    /** Filtra o histórico pelo paciente, independentemente do médico. */
    @Override
    public List<Consulta> listarPorPaciente(UUID pacienteId) {
        return consultas.values().stream()
                .filter(consulta -> consulta.getPacienteId().equals(pacienteId))
                .toList();
    }

    /** Filtra o histórico pelo médico, independentemente do paciente. */
    @Override
    public List<Consulta> listarPorMedico(UUID medicoId) {
        return consultas.values().stream()
                .filter(consulta -> consulta.getMedicoId().equals(medicoId))
                .toList();
    }

    /** Reproduz a regra do índice parcial e a exclusão do próprio UUID no reagendamento. */
    @Override
    public boolean existeConflitoHorario(UUID medicoId, LocalDateTime dataHora, UUID consultaIdIgnorada) {
        return consultas.values().stream()
                .anyMatch(consulta -> consulta.getStatus() == StatusConsulta.AGENDADA
                        && consulta.getMedicoId().equals(medicoId)
                        && consulta.getDataHora().equals(dataHora)
                        && !consulta.getId().equals(consultaIdIgnorada));
    }
}
