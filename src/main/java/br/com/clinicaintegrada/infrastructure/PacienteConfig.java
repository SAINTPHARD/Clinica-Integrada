package br.com.clinicaintegrada.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.clinicaintegrada.paciente.domain.PacienteRepository;
import br.com.clinicaintegrada.paciente.service.CadastroPacienteService;
import br.com.clinicaintegrada.paciente.service.ConsultaPacienteService;

/**
 * Configuração de beans do módulo de pacientes.
 * Responsavle por : Registra os serviços puros de domínio/aplicação e o repositório em memória no contexto do Spring.
 */
@Configuration
public class PacienteConfig {

	// 1. Bean para o repositório de pacientes em memória.
    @Bean
    public PacienteRepository pacienteRepository() {
        return new InMemoryPacienteRepository();
    }

    // 2. Bean para o serviço de cadastro de pacientes.
    @Bean
    public CadastroPacienteService cadastroPacienteService(PacienteRepository pacienteRepository) {
        return new CadastroPacienteService(pacienteRepository);
    }

    // 3. Bean para o serviço de consulta de pacientes.
    @Bean
    public ConsultaPacienteService consultaPacienteService(PacienteRepository pacienteRepository) {
        return new ConsultaPacienteService(pacienteRepository);
    }
}