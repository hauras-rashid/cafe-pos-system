-- Testdaten zum Üben: 12 Verkäufe an drei Tagen (07.–09.11.2026).
-- Wird von docker-compose beim ersten Start nach schema.sql ausgeführt.
-- Von Hand neu laden: mariadb -h127.0.0.1 -P3307 -ucafe -pcafe cafe_pos_db < db/testdaten.sql

DELETE FROM verkaufs_details;
DELETE FROM verkaeufe;

INSERT INTO verkaeufe (id, zeit, gesamtbetrag) VALUES
    ( 1, '2026-11-07 08:15:00', 0),
    ( 2, '2026-11-07 09:40:00', 0),
    ( 3, '2026-11-07 10:05:00', 0),
    ( 4, '2026-11-07 12:30:00', 0),
    ( 5, '2026-11-08 08:05:00', 0),
    ( 6, '2026-11-08 08:50:00', 0),
    ( 7, '2026-11-08 11:20:00', 0),
    ( 8, '2026-11-08 15:45:00', 0),
    ( 9, '2026-11-09 09:10:00', 0),
    (10, '2026-11-09 10:30:00', 0),
    (11, '2026-11-09 13:00:00', 0),
    (12, '2026-11-09 16:20:00', 0);

-- Am 07.11. kostete der Espresso noch 2,30 €, seit dem 08.11. kostet er 2,50 €.
INSERT INTO verkaufs_details (verkauf_id, produkt_id, menge, einzelpreis) VALUES
    ( 1,  1, 2, 2.30),
    ( 1,  4, 1, 2.20),
    ( 2,  2, 1, 3.40),
    ( 2,  5, 2, 2.90),
    ( 3,  1, 1, 2.30),
    ( 3,  2, 1, 3.40),
    ( 3,  3, 1, 3.80),
    ( 4,  7, 2, 4.90),
    ( 4,  3, 2, 3.80),
    ( 5,  9, 1, 6.80),
    ( 5,  2, 1, 3.40),
    ( 6,  4, 3, 2.20),
    ( 6,  1, 3, 2.50),
    ( 7, 10, 1, 5.20),
    ( 8,  5, 1, 2.90),
    ( 8,  3, 1, 3.80),
    ( 9,  1, 2, 2.50),
    ( 9,  2, 2, 3.40),
    ( 9,  3, 1, 3.80),
    ( 9,  6, 4, 1.40),
    (10,  2, 1, 3.40),
    (11,  7, 1, 4.90),
    (11,  9, 1, 6.80),
    (11,  1, 1, 2.50),
    (12,  4, 2, 2.20),
    (12,  2, 2, 3.40);

-- Gesamtbetrag jedes Bons aus seinen Positionen berechnen
UPDATE verkaeufe v
SET gesamtbetrag = (SELECT SUM(d.menge * d.einzelpreis)
                    FROM verkaufs_details d
                    WHERE d.verkauf_id = v.id);
