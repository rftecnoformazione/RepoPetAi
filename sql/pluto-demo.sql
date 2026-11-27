START TRANSACTION;

INSERT INTO cliente (nome_cliente, cognome_cliente, codice_fiscale_cliente, email_cliente, password_cliente)
VALUES ('Giorgio', 'Rossi', 'TESTGIORGIO00001', 'giorgio@gmail.com', 'Giorgio');
SET @id_giorgio = LAST_INSERT_ID();
SET @id_carmine = (SELECT id_cliente FROM cliente WHERE nome_cliente = 'Carmine' AND cognome_cliente = 'Leo');

INSERT INTO pet (nome_pet) VALUES ('Pluto');
SET @id_pluto = LAST_INSERT_ID();

INSERT INTO possiede (id_cliente, id_pet, data_assegnazione, proprietario)
VALUES
    (@id_giorgio, @id_pluto, '2026-10-01', FALSE),
    (@id_carmine, @id_pluto, '2026-10-15', FALSE),
    (@id_giorgio, @id_pluto, '2026-11-01', TRUE);

COMMIT;
