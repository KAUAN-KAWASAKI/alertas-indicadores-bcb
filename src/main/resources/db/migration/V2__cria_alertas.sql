CREATE TABLE alertas (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id         BIGINT        NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    serie              VARCHAR(20)   NOT NULL CHECK (serie IN ('selic', 'ipca', 'dolar')),
    condicao           VARCHAR(10)   NOT NULL CHECK (condicao IN ('ACIMA', 'ABAIXO')),
    limite             NUMERIC(12, 4) NOT NULL,
    ativo              BOOLEAN       NOT NULL DEFAULT TRUE,
    disparado          BOOLEAN       NOT NULL DEFAULT FALSE,
    ultimo_valor       NUMERIC(12, 4),
    ultima_verificacao TIMESTAMPTZ,
    criado_em          TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_alertas_usuario ON alertas (usuario_id);
CREATE INDEX idx_alertas_ativos ON alertas (serie) WHERE ativo;
