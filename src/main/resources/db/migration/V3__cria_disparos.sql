CREATE TABLE disparos (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    alerta_id      BIGINT         NOT NULL REFERENCES alertas (id) ON DELETE CASCADE,
    valor          NUMERIC(12, 4) NOT NULL,
    data_indicador DATE           NOT NULL,
    disparado_em   TIMESTAMPTZ    NOT NULL
);

CREATE INDEX idx_disparos_alerta ON disparos (alerta_id);
