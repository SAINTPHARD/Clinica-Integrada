package br.com.clinicaintegrada.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.clinicaintegrada.consulta.domain.ConsultaRepository;
import br.com.clinicaintegrada.consulta.service.CadastroConsultaService;
import br.com.clinicaintegrada.consulta.service.ConsultaQueryService;
import br.com.clinicaintegrada.infrastructure.persistence.JpaConsultaRepository;
import br.com.clinicaintegrada.infrastructure.persistence.SpringDataConsultaRepository;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;

/** Configuração de beans do módulo de consultas. */
@Configuration
public class ConsultaConfig {

    // 1. Bean para o adaptador de persistência no PostgreSQL via JPA.
    @Bean
    public ConsultaRepository consultaRepository(SpringDataConsultaRepository springDataRepository) {
        return new JpaConsultaRepository(springDataRepository);
    }

    // 2. O serviço de escrita também verifica os cadastros de pacientes e médicos.
    @Bean
    public CadastroConsultaService cadastroConsultaService(
            ConsultaRepository consultaRepository,
            PacienteRepository pacienteRepository,
            MedicoRepository medicoRepository) {
        return new CadastroConsultaService(consultaRepository, pacienteRepository, medicoRepository);
    }

    // 3. O serviço de leitura precisa apenas do repositório de consultas.
    @Bean
    public ConsultaQueryService consultaQueryService(ConsultaRepository consultaRepository) {
        return new ConsultaQueryService(consultaRepository);
    }
}
