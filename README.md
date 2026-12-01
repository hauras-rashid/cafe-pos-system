# Café POS System

![Build](https://github.com/Hauras05/cafe-pos-system/actions/workflows/build.yml/badge.svg)

Kassensystem für ein kleines Café: Produkte nach Kategorie auswählen, Menge anpassen, Bon speichern.
Jeder Verkauf landet mit allen Positionen in einer MariaDB, der Lagerbestand wird dabei automatisch reduziert.

Entstanden im 2. Semester Wirtschaftsinformatik an der Hochschule München, danach privat weiterentwickelt.

<!-- TODO: Screenshot einfügen, z.B. ![Kassenansicht](docs/screenshot.png) -->

## Funktionen

- [x] Produkte werden aus der Datenbank geladen und nach Kategorie als Kacheln angezeigt
- [x] Menge per +/− wählen, Bon und Gesamtsumme werden live angezeigt
- [x] Bon speichern: Verkauf + alle Positionen + Bestandsabbuchung in **einer Transaktion**
  (entweder alles oder nichts, bei Fehler Rollback)
- [x] Bestandsprüfung: reicht der Bestand nicht, wird der ganze Bon abgelehnt und die Kasse zeigt den Grund an
- [x] Zeitstempel der Verkäufe in deutscher Zeit (Zeitzone `Europe/Berlin` im Datenbank-Container)
- [ ] Storno als Gegenbeleg (geplant)
- [ ] Tagesübersicht der Umsätze (geplant)

## Technik

Java 17 · JavaFX 21 · MariaDB 11 · JDBC · Maven · JUnit 5 · Docker/Podman Compose · GitHub Actions

```
src/main/java/com/kasse/
├── KassenOberflaeche.java     Oberfläche (JavaFX)
├── Launcher.java              Startklasse
├── model/                     Bon, Bon-Positionen (VerkaufsDetail), Produkte
├── kategorie/                 Produktkategorien
└── db/DatabaseManager.java    Datenbankzugriff (JDBC)
src/main/resources/kasse.css   Gestaltung der Oberfläche
db/schema.sql                  Tabellen und Beispielsortiment
db/testdaten.sql               Beispielverkäufe zum Üben von SQL-Abfragen
sql, tools/Sql.java            kleine SQL-Konsole für die Datenbank
```

## Starten

Voraussetzungen: JDK 17+, Maven, Docker oder Podman.

```bash
# 1. Datenbank starten (legt beim ersten Start Tabellen, Produkte und Testdaten an)
docker compose up -d        # oder: podman-compose up -d

# 2. Anwendung starten
mvn javafx:run

# Tests
mvn test
```

Die Datenbank ist nur lokal auf Port 3307 erreichbar. Benutzer und Passwort in `docker-compose.yml`
sind reine Entwicklungswerte für diesen lokalen Container. Eine andere Datenbank lässt sich über die
Umgebungsvariablen `CAFE_DB_URL`, `CAFE_DB_USER` und `CAFE_DB_PASSWORD` einstellen.

## Datenmodell

```
produkte (id, name, kategorie, preis, bestand)
    ▲
    │ produkt_id
verkaufs_details (id, verkauf_id, produkt_id, menge, einzelpreis)
    │ verkauf_id
    ▼
verkaeufe (id, zeit, gesamtbetrag)
```

`verkaeufe` ist der Bonkopf, `verkaufs_details` sind die Bonpositionen. Der Einzelpreis wird pro Position
mitgespeichert, damit alte Bons stimmen, auch wenn sich der Preis in `produkte` später ändert.

## Wer hat was gemacht

Ich habe das Projekt mit Unterstützung von Claude (KI-Assistent von Anthropic) entwickelt.
Damit klar ist, was von wem stammt:

**Von mir:**
- Datenbankentwurf: Tabellen, Schlüssel, Beziehungen (Bonkopf/Bonpositionen, Fremdschlüssel)
- Gesamter Datenbankzugriff in `DatabaseManager`, darunter das Speichern eines Bons als Transaktion
  mit Commit/Rollback und die Bestandsprüfung direkt im `UPDATE ... WHERE bestand >= ?`
- Datenmodell (`Bon`, `VerkaufsDetail`, `Produkte`, Kategorien)
- Anbindung der Oberfläche an die Datenbank beim Speichern, inklusive Rückmeldung bei Erfolg und Fehler
- Zeitzone der Datenbank auf deutsche Zeit umgestellt

**Von Claude:**
- Projekt-Setup: Maven-Struktur, `docker-compose.yml`, GitHub Actions, `.gitignore`
- `db/schema.sql` nach meinem Entwurf als Datei für den Container aufgeschrieben, `db/testdaten.sql`, die SQL-Konsole (`sql`, `tools/Sql.java`)
- Die JavaFX-Oberfläche (`KassenOberflaeche`, `kasse.css`). Ich habe sie übernommen und an meine Logik angebunden
- Code-Reviews und Aufgabenstellungen. Die Fachlogik habe ich nach den Reviews selbst umgesetzt
- Diese README
