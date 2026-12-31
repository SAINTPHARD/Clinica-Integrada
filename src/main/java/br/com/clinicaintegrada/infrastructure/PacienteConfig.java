package br.com.clinicaintegrada.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.clinicaintegrada.infrastructure.persistence.JpaPacienteRepository;
import br.com.clinicaintegrada.infrastructure.persistence.SpringDataPacienteRepository;
import br.com.clinicaintegrada.paciente.domain.PacienteRepository;
import br.com.clinicaintegrada.paciente.service.CadastroPacienteService;
import br.com.clinicaintegrada.paciente.service.ConsultaPacienteService;

/**
 * Configuração de beans do módulo de pacientes.
 * Responsável por registrar os serviços puros de domínio/aplicação
 * e o adaptador JPA de repositório no contexto do Spring.
 */
@Configuration
public class PacienteConfig {

    // 1. Bean para o repositório de pacientes persistindo no PostgreSQL via JPA.
    @Bean
    public PacienteRepository pacienteRepository(SpringDataPacienteRepository springDataRepository) {
        return new JpaPacienteRepository(springDataRepository);
    }

    // 2. Bean para o serviço de cadastro de pacientes (Escrita - C, U, D).
    @Bean
    public CadastroPacienteService cadastroPacienteService(PacienteRepository pacienteRepository) {
        return new CadastroPacienteService(pacienteRepository);
    }

    // 3. Bean para o serviço de consulta de pacientes (Leitura - R).
    @Bean
    public ConsultaPacienteService consultaPacienteService(PacienteRepository pacienteRepository) {
        return new ConsultaPacienteService(pacienteRepository);
    }
}