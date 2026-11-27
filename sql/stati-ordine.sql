INSERT INTO stato_ordine (nome_stato_ordine)
SELECT 'Ordine in preparazione'
WHERE NOT EXISTS (SELECT 1 FROM stato_ordine WHERE nome_stato_ordine = 'Ordine in preparazione');

INSERT INTO stato_ordine (nome_stato_ordine)
SELECT 'Ordine inviato'
WHERE NOT EXISTS (SELECT 1 FROM stato_ordine WHERE nome_stato_ordine = 'Ordine inviato');

INSERT INTO stato_ordine (nome_stato_ordine)
SELECT 'In corso'
WHERE NOT EXISTS (SELECT 1 FROM stato_ordine WHERE nome_stato_ordine = 'In corso');

INSERT INTO stato_ordine (nome_stato_ordine)
SELECT 'Concluso'
WHERE NOT EXISTS (SELECT 1 FROM stato_ordine WHERE nome_stato_ordine = 'Concluso');
