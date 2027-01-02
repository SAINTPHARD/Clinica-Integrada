package br.com.clinicaintegrada.web;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import br.com.clinicaintegrada.medico.domain.MedicoRepository;
import br.com.clinicaintegrada.medico.service.ConsultaMedicoService;

/**
 * Testa a API de médicos com os serviços, o adaptador JPA e o banco do Spring.
 * Cada requisição conclui sua transação para que o PostgreSQL valide as restrições.
 */
@SpringBootTest
class MedicoControllerTest {

    private static final String ROTA = "/api/medicos";

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private ConsultaMedicoService consultaMedicoService;

    private MockMvc api;
    private UUID idCadastrado;

    // Gera valores fictícios independentes para cada cenário de teste.
    private final String crm = String.valueOf(ThreadLocalRandom.current().nextLong(1000000000L, 9999999999L));
    private final String email = UUID.randomUUID() + "@example.com";

    @BeforeEach
    void setUp(@Autowired WebApplicationContext contexto) {
        api = MockMvcBuilders.webAppContextSetup(contexto).build();
    }

    @AfterEach
    void removerCadastroDeTeste() {
        // Remove apenas o registro criado pelo próprio teste, mesmo se estiver inativo.
        if (idCadastrado != null) {
            medicoRepository.excluirPorId(idCadastrado);
        }
    }

    /** Monta o JSON com espaços, UF minúscula e zeros à esquerda no CRM. */
    private String dados(String numero, String uf, String contato) {
        return """
                {
                    "nomeCompleto": " Ana Teste ",
                    "crm": "00%s",
                    "ufCrm": " %s ",
                    "especialidade": " Cardiologia ",
                    "telefone": "11999999999",
                    "email": " %s "
                }
                """.formatted(numero, uf, contato);
    }

    /** Cadastra um médico e recupera o UUID pelo cabeçalho Location. */
    private String cadastrar() throws Exception {
        String endereco = api.perform(post(ROTA).contentType(MediaType.APPLICATION_JSON)
                        .content(dados(crm, "sp", email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        idCadastrado = UUID.fromString(endereco.substring(ROTA.length() + 1));
        assertEquals(ROTA + "/" + idCadastrado, endereco);
        return endereco;
    }

    @Test
    void deveConsultarEAtualizarOMesmoCadastro() throws Exception {
        String endereco = cadastrar();

        // Verifica a normalização e a busca pelo registro profissional completo.
        api.perform(get(ROTA + "/crm/sp/00" + crm))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idCadastrado.toString()))
                .andExpect(jsonPath("$.nomeCompleto").value("Ana Teste"))
                .andExpect(jsonPath("$.crm").value(crm))
                .andExpect(jsonPath("$.ufCrm").value("SP"))
                .andExpect(jsonPath("$.especialidade").value("Cardiologia"))
                .andExpect(jsonPath("$.telefone").value("11999999999"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.criadoEm").exists())
                .andExpect(jsonPath("$.ativo").value(true));

        // A edição mantém o UUID e permite conservar o e-mail do próprio médico.
        api.perform(put(endereco).contentType(MediaType.APPLICATION_JSON)
                        .content(dados(crm, "rj", email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(idCadastrado.toString()));

        api.perform(get(endereco))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ufCrm").value("RJ"));

        assertEquals(idCadastrado, consultaMedicoService.buscarPorEmail(
                " " + email.toUpperCase(Locale.ROOT) + " ").orElseThrow().getId());
    }

    @Test
    void devePreservarHistoricoAoInativarEReativar() throws Exception {
        String endereco = cadastrar();
        String id = idCadastrado.toString();

        // A exclusão lógica retira o médico apenas da lista de ativos.
        api.perform(delete(endereco)).andExpect(status().isNoContent());
        api.perform(get(ROTA)).andExpect(jsonPath("$[*].id", hasItem(id)));
        api.perform(get(ROTA + "/ativos")).andExpect(jsonPath("$[*].id", not(hasItem(id))));
        api.perform(get(endereco)).andExpect(jsonPath("$.ativo").value(false));

        // A reativação recupera o cadastro com o mesmo identificador.
        api.perform(patch(endereco + "/ativar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(true));
        api.perform(get(ROTA + "/ativos")).andExpect(jsonPath("$[*].id", hasItem(id)));
    }

    @Test
    void deveRejeitarCrmNaMesmaUfOuEmailDuplicado() throws Exception {
        cadastrar();

        // Mesmo CRM e UF com outro e-mail.
        api.perform(post(ROTA).contentType(MediaType.APPLICATION_JSON)
                        .content(dados(crm, "SP", "outro-" + email)))
                .andExpect(status().isConflict());

        // Outro estado com o mesmo e-mail em letras maiúsculas.
        api.perform(post(ROTA).contentType(MediaType.APPLICATION_JSON)
                        .content(dados(crm, "RJ", email.toUpperCase(Locale.ROOT))))
                .andExpect(status().isConflict());
    }

    @Test
    void deveIdentificarCamposInvalidos() throws Exception {
        api.perform(post(ROTA).contentType(MediaType.APPLICATION_JSON)
                        .content(dados("0", "XX", "invalido")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.crm").exists())
                .andExpect(jsonPath("$.erros.ufCrm").exists())
                .andExpect(jsonPath("$.erros.email").exists());

        api.perform(get(ROTA + "/crm/XX/123")).andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarNaoEncontradoParaIdInexistente() throws Exception {
        String endereco = ROTA + "/" + UUID.randomUUID();
        api.perform(get(endereco)).andExpect(status().isNotFound());
        api.perform(put(endereco).contentType(MediaType.APPLICATION_JSON)
                        .content(dados(crm, "SP", email)))
                .andExpect(status().isNotFound());
        api.perform(delete(endereco)).andExpect(status().isNotFound());
        api.perform(patch(endereco + "/ativar")).andExpect(status().isNotFound());
    }
}
