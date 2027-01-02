-- Tabela para armazenar informações sobre médicos
CREATE TABLE public.medicos (
    id UUID PRIMARY KEY,
    nome_completo VARCHAR(255) NOT NULL,
    especialidade VARCHAR(120) NOT NULL,
    crm VARCHAR(15) NOT NULL,
    uf_crm VARCHAR(2) NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    versao BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_medicos_crm_uf UNIQUE (crm, uf_crm),
    CONSTRAINT uk_medicos_email UNIQUE (email)
);