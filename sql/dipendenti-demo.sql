INSERT INTO dipendente (nome_dipendente, cognome_dipendente, user_dipendente, password_dipendente, disponibilita, id_categoria)
SELECT 'daniele', 'vespero', 'danielevespero@gmail.com', 'vespero', FALSE, categoria.id_categoria
FROM categoria_dipendente categoria
WHERE categoria.nome_categoria = 'amministratore'
  AND NOT EXISTS (SELECT 1 FROM dipendente WHERE user_dipendente = 'danielevespero@gmail.com');

INSERT INTO dipendente (nome_dipendente, cognome_dipendente, user_dipendente, password_dipendente, disponibilita, id_categoria)
SELECT 'daniele', 'vitiello', 'danielevitiello@gmail.com', 'vitiello', FALSE, categoria.id_categoria
FROM categoria_dipendente categoria
WHERE categoria.nome_categoria = 'segreteria'
  AND NOT EXISTS (SELECT 1 FROM dipendente WHERE user_dipendente = 'danielevitiello@gmail.com');

INSERT INTO dipendente (nome_dipendente, cognome_dipendente, user_dipendente, password_dipendente, disponibilita, id_categoria)
SELECT 'vincenzo', 'd. donna', 'vincenzoddonna@gmail.com', 'ddonna', FALSE, categoria.id_categoria
FROM categoria_dipendente categoria
WHERE categoria.nome_categoria = 'operatore'
  AND NOT EXISTS (SELECT 1 FROM dipendente WHERE user_dipendente = 'vincenzoddonna@gmail.com');
