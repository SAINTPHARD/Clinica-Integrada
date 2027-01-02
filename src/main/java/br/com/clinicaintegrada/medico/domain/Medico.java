package br.com.clinicaintegrada.medico.domain;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

/**
 * Classe de domínio responsável por representar
 * um médico no sistema Clínica Integrada.
 *
 * Encapsula os dados cadastrais e as regras
 * de negócio relacionadas ao médico.
 */
@Entity
@Table(
    name = "medicos",
    schema = "public",
    // Garante que a combinação (crm + uf_crm) seja única no banco de dados.
    // Dois estados diferentes podem ter o mesmo número, mas nunca o mesmo número na mesma UF.
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_medicos_crm_uf", columnNames = {"crm", "uf_crm"}),
        @UniqueConstraint(name = "uk_medicos_email", columnNames = {"email"})
    }
)
public class Medico {

    // ==================================================
    // 1. ATRIBUTOS DO MÉDICO (o que cada atributo faz)
    // ==================================================

    // Identificador único (UUID) do médico no sistema. Chave primária no PostgreSQL.
    @Id
    private UUID id;

    // Nome completo do médico exibido em cadastros, prontuários e agendamentos.
    @Column(name = "nome_completo", nullable = false, length = 255)
    private String nomeCompleto;

    // Especialidade principal de atuação (ex.: Cardiologia, Pediatria, Clínica Geral).
    @Column(nullable = false, length = 120)
    private String especialidade;

    // Número do registro no Conselho Regional de Medicina (apenas dígitos, sem zeros à esquerda).
    @Column(nullable = false, length = 15)
    private String crm;

    // Sigla do estado (UF) onde o CRM foi emitido (ex.: SP, RJ, MG).
    @Column(name = "uf_crm", nullable = false, length = 2)
    private String ufCrm;

    @Column(nullable = false, length = 20)
    private String telefone;

    // E-mail único do médico (armazenado sempre em minúsculas).
    @Column(nullable = false, length = 255)
    private String email;

    // Controla exclusão lógica (soft delete): true = ativo, false = inativo (preserva histórico).
    @Column(nullable = false)
    private boolean ativo;

    // Data e hora de criação do registro, truncada em microssegundos para bater com o PostgreSQL.
    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    // Controle de concorrência otimista do JPA: evita que duas edições simultâneas se sobrescrevam.
    @Version
    @Column(nullable = false)
    private Long versao;

    // Expressão regular com as 27 siglas de UFs brasileiras válidas para o CRM.
    public static final String UFS =
            "AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO";


    // ==================================================
    // 2. CONSTRUTORES
    // ==================================================

    /**
     * Construtor sem argumentos exigido pelo JPA/Hibernate.
     */
    protected Medico() {
    }

    /**
     * Construtor utilizado pelo serviço de cadastro.
     * Gera automaticamente o UUID do novo médico.
     */
    public Medico(
            String nomeCompleto,
            String crm,
            String ufCrm,
            String especialidade,
            String telefone,
            String email
    ) {
        this(
                UUID.randomUUID(),
                nomeCompleto,
                crm,
                ufCrm,
                especialidade,
                telefone,
                email
        );
    }

    /**
     * Construtor completo.
     * Permite fornecer um identificador explicitamente,
     * o que é útil em testes unitários e reconstituição de dados.
     */
    public Medico(
            UUID id,
            String nomeCompleto,
            String crm,
            String ufCrm,
            String especialidade,
            String telefone,
            String email
    ) {
        // Garante que o identificador existe.
        this.id = Objects.requireNonNull(
                id,
                "O identificador do médico não pode ser nulo."
        );

        // Valida e inicializa os dados cadastrais.
        atualizarDados(
                nomeCompleto,
                crm,
                ufCrm,
                especialidade,
                telefone,
                email
        );

        // Inicializa o novo médico como ativo.
        this.ativo = true;

        // Registra o momento da criação alinhado à precisão do PostgreSQL.
        this.criadoEm = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    /**
     * Garante que criadoEm seja preenchido antes do INSERT caso não tenha sido definido.
     */
    @PrePersist
    public void prePersist() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
        }
    }


    // ==================================================
    // 3. COMPORTAMENTOS E REGRAS DE NEGÓCIO
    // ==================================================

    /**
     * Atualiza os dados cadastrais do médico,
     * preservando sua identidade (id) e data de criação (criadoEm).
     */
    public void atualizarDados(
            String nomeCompleto,
            String crm,
            String ufCrm,
            String especialidade,
            String telefone,
            String email
    ) {
        // Primeiro valida os dados em variáveis locais (garante atomicidade).
        String nomeValidado = obrigatorio(nomeCompleto, 255, "Nome completo");
        String crmValidado = normalizarCrm(crm);
        String ufValidada = normalizarUf(ufCrm);
        String especialidadeValidada = obrigatorio(especialidade, 120, "Especialidade");
        String telefoneValidado = obrigatorio(telefone, 20, "Telefone");
        String emailValidado = obrigatorio(email, 255, "E-mail").toLowerCase(Locale.ROOT);

        // Verifica o formato básico do e-mail.
        if (!emailValidado.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new IllegalArgumentException("O e-mail informado é inválido.");
        }

        // Somente modifica o objeto após todas as validações passarem.
        this.nomeCompleto = nomeValidado;
        this.crm = crmValidado;
        this.ufCrm = ufValidada;
        this.especialidade = especialidadeValidada;
        this.telefone = telefoneValidado;
        this.email = emailValidado;
    }

    /**
     * Valida e normaliza o número do CRM (exige apenas dígitos, positivo e sem zeros à esquerda).
     */
    public static String normalizarCrm(String valor) {
        String crm = obrigatorio(valor, 15, "CRM");

        if (!crm.matches("[0-9]{1,15}") || crm.matches("0+")) {
            throw new IllegalArgumentException("O CRM deve conter dígitos e ser positivo.");
        }

        return crm.replaceFirst("^0+", "");
    }

    /**
     * Valida a UF do registro profissional e converte para maiúsculas.
     */
    public static String normalizarUf(String valor) {
        String uf = obrigatorio(valor, 2, "UF do CRM").toUpperCase(Locale.ROOT);

        if (!uf.matches(UFS)) {
            throw new IllegalArgumentException("UF do CRM inválida.");
        }

        return uf;
    }

    /**
     * Valida um atributo textual obrigatório (não nulo, não vazio e dentro do limite de tamanho).
     */
    private static String obrigatorio(String valor, int limite, String campo) {
        if (valor == null || valor.isBlank() || valor.strip().length() > limite) {
            throw new IllegalArgumentException(campo + " inválido.");
        }

        return valor.strip();
    }

    /**
     * Inativa o médico sem apagar seu cadastro (soft delete).
     */
    public void inativar() {
        this.ativo = false;
    }

    /**
     * Reativa um médico previamente inativado.
     */
    public void ativar() {
        this.ativo = true;
    }


    // ==================================================
    // 4. GETTERS
    // ==================================================

    public UUID getId() {
        return id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public String getCrm() {
        return crm;
    }

    public String getUfCrm() {
        return ufCrm;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public Long getVersao() {
        return versao;
    }
}