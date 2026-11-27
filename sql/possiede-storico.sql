ALTER TABLE possiede
    ADD COLUMN proprietario BIT(1) NOT NULL DEFAULT FALSE,
    ADD INDEX idx_possiede_cliente (id_cliente);

ALTER TABLE possiede
    DROP INDEX id_cliente,
    DROP INDEX UKadu9ys4njffnj4qoge57vqtoj;
