INSERT INTO tipo_servizio (nome_servizio, durata_minuti, prezzo_servizio)
SELECT 'Bagno e asciugatura', 60, 25.00
WHERE NOT EXISTS (SELECT 1 FROM tipo_servizio WHERE nome_servizio = 'Bagno e asciugatura');

INSERT INTO tipo_servizio (nome_servizio, durata_minuti, prezzo_servizio)
SELECT 'Toelettatura completa', 90, 48.00
WHERE NOT EXISTS (SELECT 1 FROM tipo_servizio WHERE nome_servizio = 'Toelettatura completa');

INSERT INTO tipo_servizio (nome_servizio, durata_minuti, prezzo_servizio)
SELECT 'Taglio unghie', 30, 10.00
WHERE NOT EXISTS (SELECT 1 FROM tipo_servizio WHERE nome_servizio = 'Taglio unghie');

INSERT INTO tipo_servizio (nome_servizio, durata_minuti, prezzo_servizio)
SELECT 'Spazzolatura e rimozione del sottopelo', 60, 22.00
WHERE NOT EXISTS (SELECT 1 FROM tipo_servizio WHERE nome_servizio = 'Spazzolatura e rimozione del sottopelo');

INSERT INTO tipo_servizio (nome_servizio, durata_minuti, prezzo_servizio)
SELECT 'Pulizia orecchie', 30, 12.00
WHERE NOT EXISTS (SELECT 1 FROM tipo_servizio WHERE nome_servizio = 'Pulizia orecchie');
