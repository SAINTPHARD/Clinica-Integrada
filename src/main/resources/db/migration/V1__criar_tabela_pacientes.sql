-- Alinha a tabela pacientes ao domínio atual (UUID e nome_completo),
-- preservando as colunas futuras como opcionais para as próximas etapas.
DROP TABLE IF EXISTS public.pacientes;

CREATE TABLE public.pacientes (
    id UUID PRIMARY KEY,
    nome_completo VARCHAR(255) NOT NULL,				-- Nome completo do paciente (obrigatório)
    data_nascimento DATE,
    sexo VARCHAR(10),
    telefone VARCHAR(20),
    email VARCHAR(255),
    endereco VARCHAR(255),
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);