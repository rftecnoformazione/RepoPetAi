INSERT INTO cliente (nome_cliente, cognome_cliente, codice_fiscale_cliente, email_cliente, password_cliente)
SELECT 'Carmine', 'Leo', 'TESTCARMINELEO01', 'carmineleo@gmail.com', 'Leo'
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE email_cliente = 'carmineleo@gmail.com');
