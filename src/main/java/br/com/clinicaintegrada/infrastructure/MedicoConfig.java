package br.com.clinicaintegrada.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.clinicaintegrada.infrastructure.persistence.JpaMedicoRepository;
import br.com.clinicaintegrada.infrastructure.persistence.SpringDataMedicoRepository;
import br.com.clinicaintegrada.medico.domain.MedicoRepository;
import br.com.clinicaintegrada.medico.service.CadastroMedicoService;
import br.com.clinicaintegrada.medico.service.ConsultaMedicoService;

/**
 * Configuração de beans do módulo de médicos.
 * Registra o adaptador JPA e fornece o mesmo repositório
 * aos serviços de cadastro e de consulta.
 */
@Configuration
public class MedicoConfig {

    // 1. Bean para o repositório de médicos persistindo no PostgreSQL via JPA.
    @Bean
    public MedicoRepository medicoRepository(SpringDataMedicoRepository springDataRepository) {
        return new JpaMedicoRepository(springDataRepository);
    }

    // 2. Bean para o serviço de cadastro de médicos (Escrita - C, U, D).
    @Bean
    public CadastroMedicoService cadastroMedicoService(MedicoRepository medicoRepository) {
        return new CadastroMedicoService(medicoRepository);
    }

    // 3. Bean para o serviço de consulta de médicos (Leitura - R).
    @Bean
    public ConsultaMedicoService consultaMedicoService(MedicoRepository medicoRepository) {
        return new ConsultaMedicoService(medicoRepository);
    }
}
