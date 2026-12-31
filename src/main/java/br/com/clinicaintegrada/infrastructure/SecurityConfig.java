// Pacote responsável pelas configurações
// de infraestrutura da aplicação.
package br.com.clinicaintegrada.infrastructure;

// Permite declarar objetos gerenciados pelo Spring.
import org.springframework.context.annotation.Bean;

// Identifica uma classe de configuração.
import org.springframework.context.annotation.Configuration;

// Permite configurar as regras de segurança HTTP.
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

// Representa a cadeia de filtros de segurança.
import org.springframework.security.web.SecurityFilterChain;

// Identifica o tipo de encaminhamento da requisição.
import jakarta.servlet.DispatcherType;

/**
 * Classe responsável pela configuração de segurança HTTP da aplicação Clínica
 * Integrada.
 *
 * Configuração temporária para desenvolvimento local.
 */
@Configuration
public class SecurityConfig {

	/**
	 * Registra a cadeia de filtros de segurança no contexto do Spring.
	 *
	 * @param http objeto de configuração da segurança
	 * @return cadeia de filtros configurada
	 * @throws Exception em caso de erro na configuração
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		return http

				// Mantém a configuração atual do projeto para os testes locais da API.
				.csrf(csrf -> csrf.disable())

				// Define as regras de autorização
				// das requisições HTTP.
				.authorizeHttpRequests(auth -> auth

						// 1. Permite o processamento interno de respostas de erro pelo servidor.
						.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

						// 2. Mantém o acesso às rotas utilizadas durante o desenvolvimento.
						.requestMatchers("/api/**", "/actuator/health").permitAll()

						// 3. Exige autenticação para as demais requisições.
						.anyRequest().authenticated())

				// Finaliza a construção da configuração.
				.build();
	}
}