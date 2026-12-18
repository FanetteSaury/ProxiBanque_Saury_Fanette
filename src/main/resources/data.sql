INSERT INTO conseiller (nom, prenom) VALUES ('Augustine', 'Grace');
INSERT INTO compte (type_compte, numero, solde, date_ouverture, decouvert_autorise, taux_remuneration)
VALUES ('COURANT', '1ABCDE001234', -1000.00, CURRENT_DATE, 1000.00, NULL),
       ('EPARGNE', '3KLMNO009012', 11475.00, CURRENT_DATE, NULL,    0.0300),
       ('COURANT', '2FGHIJ005678',  2500.00, CURRENT_DATE, 1000.00, NULL);

INSERT INTO client (nom, prenom, adresse, code_postal, ville, telephone, actif,
                    conseiller_id, compte_courant_id, compte_epargne_id)
VALUES ('Saury', 'Fanette', '14 rue de Rivoli', '75004', 'Paris', '061122344', TRUE,
        (SELECT id FROM conseiller WHERE nom = 'Augustine'),
        (SELECT id FROM compte WHERE numero = '1ABCDE001234'),
        (SELECT id FROM compte WHERE numero = '3KLMNO009012')),
       ('Bobi', 'Bob', '350 Fifth Avenue', '10118', 'New York', '0609090909', TRUE,
        (SELECT id FROM conseiller WHERE nom = 'Augustine'),
        (SELECT id FROM compte WHERE numero = '2FGHIJ005678'),
        NULL);

INSERT INTO carte (numero, type, active, compte_courant_id)
VALUES ('4970-0000-0000-0001', 'VISA_PREMIER', TRUE,
        (SELECT id FROM compte WHERE numero = '1ABCDE001234'));