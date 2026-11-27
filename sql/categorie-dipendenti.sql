INSERT INTO categoria_dipendente (nome_categoria)
SELECT 'segreteria'
WHERE NOT EXISTS (SELECT 1 FROM categoria_dipendente WHERE nome_categoria = 'segreteria');

INSERT INTO categoria_dipendente (nome_categoria)
SELECT 'operatore'
WHERE NOT EXISTS (SELECT 1 FROM categoria_dipendente WHERE nome_categoria = 'operatore');

INSERT INTO categoria_dipendente (nome_categoria)
SELECT 'amministratore'
WHERE NOT EXISTS (SELECT 1 FROM categoria_dipendente WHERE nome_categoria = 'amministratore');
