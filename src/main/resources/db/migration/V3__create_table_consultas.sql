-- Mantém o histórico das consultas vinculado aos cadastros de pacientes e médicos.
CREATE TABLE public.consultas (
    id UUID PRIMARY KEY,
    paciente_id UUID NOT NULL,
    medico_id UUID NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    observacoes VARCHAR(500),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    versao BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_consultas_paciente FOREIGN KEY (paciente_id) REFERENCES public.pacientes(id),
    CONSTRAINT fk_consultas_medico FOREIGN KEY (medico_id) REFERENCES public.medicos(id),
    CONSTRAINT ck_consultas_status CHECK (status IN ('AGENDADA', 'CANCELADA', 'REALIZADA'))
);

-- Garante a exclusividade do horário mesmo quando duas transações tentam reservá-lo.
-- O cancelamento retira a consulta do índice e libera o horário para outro paciente.
CREATE UNIQUE INDEX uk_consultas_medico_data_agendada
    ON public.consultas (medico_id, data_hora)
    WHERE status = 'AGENDADA';

-- As listagens por paciente e médico também incluem consultas canceladas e realizadas.
CREATE INDEX idx_consultas_paciente ON public.consultas (paciente_id);
CREATE INDEX idx_consultas_medico ON public.consultas (medico_id);
