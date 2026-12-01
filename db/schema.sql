-- Schema der Café-Kasse. Wird von docker-compose beim ersten Start automatisch ausgeführt.

CREATE TABLE produkte (
    id        INT          NOT NULL AUTO_INCREMENT,
    name      VARCHAR(100) NOT NULL,
    kategorie VARCHAR(30)  NOT NULL,
    preis     DECIMAL(5,2) NOT NULL,
    bestand   INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_produkt_name (name)
);

CREATE TABLE verkaeufe (
    id           INT          NOT NULL AUTO_INCREMENT,
    zeit         DATETIME     DEFAULT CURRENT_TIMESTAMP,
    gesamtbetrag DECIMAL(6,2) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE verkaufs_details (
    id          INT          NOT NULL AUTO_INCREMENT,
    verkauf_id  INT          NOT NULL,
    produkt_id  INT          NOT NULL,
    menge       INT          NOT NULL,
    einzelpreis DECIMAL(6,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_bon_link     FOREIGN KEY (verkauf_id) REFERENCES verkaeufe (id),
    CONSTRAINT fk_produkt_link FOREIGN KEY (produkt_id) REFERENCES produkte (id)
);

-- Beispielsortiment
INSERT INTO produkte (name, kategorie, preis, bestand) VALUES
    ('Espresso',          'Getränk',    2.50, 100),
    ('Cappuccino',        'Getränk',    3.40, 100),
    ('Latte Macchiato',   'Getränk',    3.80, 100),
    ('Croissant',         'Backware',   2.20,  30),
    ('Zimtschnecke',      'Backware',   2.90,  20),
    ('Laugenbrezel',      'Backware',   1.40,  40),
    ('Bagel Frischkäse',  'Speise',     4.90,  15),
    ('Tomaten-Mozzarella','Speise',     5.50,  15),
    ('Rührei mit Toast',  'Frühstück',  6.80,  20),
    ('Müsli mit Joghurt', 'Frühstück',  5.20,  20);
