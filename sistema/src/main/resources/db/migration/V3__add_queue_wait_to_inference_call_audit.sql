-- Tempo de espera na fila local antes da chamada ao gateway. Só um número: sem conteúdo.
ALTER TABLE inference_call_audit
    ADD COLUMN queue_wait_ms BIGINT DEFAULT 0 NOT NULL;
