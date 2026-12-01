package com.kasse.db;

import com.kasse.model.Bon;
import com.kasse.model.Produkte;
import com.kasse.model.VerkaufsDetail;

import java.sql.*;
import java.util.List;

/** * JDBC Klasse für die Verbindung zur MariaDB.
 */
public class DatabaseManager {

    // --- DATENBANK KONFIGURATION ---
    // Kommt aus Umgebungsvariablen, die Standardwerte passen zur docker-compose.yml
    private static final String url = env("CAFE_DB_URL", "jdbc:mariadb://localhost:3307/cafe_pos_db");
    private static final String name = env("CAFE_DB_USER", "cafe");
    private static final String pass = env("CAFE_DB_PASSWORD", "cafe");

    private static String env(String key, String standard) {
        String wert = System.getenv(key);
        return (wert == null || wert.isBlank()) ? standard : wert;
    }

    // =========================================================================
    // INFRASTRUKTUR
    // =========================================================================

    /**
     * Baut die Verbindung zur MariaDB-Datenbank auf und gibt das Connection-Objekt zurück.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, name, pass);
    }


    // =========================================================================
    // ANZEIGE-METHODEN
    // =========================================================================

    /**
     * Holt alle Datensätze aus der Tabelle 'produkte' und gibt Name, Preis und Bestand in der Konsole aus.
     */
    public static void zeigeProdukte() {
        String sql = "SELECT * FROM produkte";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            System.out.println("---------- PRODUKTE ----------");

            while (resultSet.next()) {
                String produktName = resultSet.getString("name");
                double produktPreis = resultSet.getDouble("preis");
                int lagerBestand = resultSet.getInt("bestand");

                System.out.println("Kategorie.Produkt: " + produktName + " | Preis: " + produktPreis + " | Lager: " + lagerBestand);
            }
        } catch (SQLException e) {
            System.out.println("Fehler: " + e.getMessage());
        }
    }


    /**
     * Liest die Tabelle 'verkaeufe' aus und listet ID, Zeitstempel sowie den Gesamtbetrag auf.
     */
    public static void zeigeVerkaufe() {
        String sql = "SELECT * FROM verkaeufe";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            System.out.println("---------- VERKÄUFE ----------");

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                Timestamp zeit = resultSet.getTimestamp("zeit");
                double gesamtbetrag = resultSet.getDouble("gesamtbetrag");

                System.out.println("ID: " + id + " | Zeit: " + zeit + " | Gesamtbetrag: " + gesamtbetrag);
            }
        } catch (Exception e) {
            System.out.println("Fehler: " + e.getMessage());
        }
    }


    /**
     * Gibt alle verkauften Einzelpositionen aus der Tabelle 'verkaufs_details' mit den zugehörigen IDs, Mengen und Preisen aus.
     */
    public static void zeigeVerkaufsdeteils() {
        String sql = "SELECT * FROM verkaufs_details";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            System.out.println("---------- VERKAUFS_DETAILS ----------");

            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int v_id = resultSet.getInt("verkauf_id");
                int p_id = resultSet.getInt("produkt_id");
                int menge = resultSet.getInt("menge");
                double preis = resultSet.getDouble("einzelpreis");

                System.out.println("ID: " + id + " | V-ID: " + v_id + " | P-ID: " + p_id + " | Menge: " + menge + " | Preis: " + preis);
            }
        } catch (Exception e) {
            System.out.println("Fehler: " + e.getMessage());
        }
    }


    // =========================================================================
    // ÄNDERUNGS-METHODEN
    // =========================================================================

    /**
     * Fügt ein übergebenes Produkte-Objekt mit Name, Preis und Bestand per INSERT-Befehl der Datenbank hinzu.
     */
    public static void produkteErweitern(Produkte produkte) {
        String sql = "INSERT INTO produkte (name, preis, bestand) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, produkte.getName());
            preparedStatement.setDouble(2, produkte.getPreis());
            preparedStatement.setInt(3, produkte.getBestand());

            preparedStatement.executeUpdate();
            System.out.println(produkte.getName() + " wurde erfolgreich hinzugefügt");

        } catch (Exception e) {
            System.out.println("leider nicht möglich: " + e.getMessage());
        }
    }


    /**
     * Löscht flexibel Daten aus einer angegebenen Tabelle, basierend auf einer frei wählbaren Spalte und dem dazugehörigen Wert.
     */
    public static void zeilenEntfernen(String tabellenName, String vergleich, Object wert) {
        String sql = "DELETE FROM " + tabellenName + " WHERE " + vergleich + " = ?";

        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, wert);
            preparedStatement.executeUpdate();

            System.out.println("Zeile wurde gelöscht, wo " + vergleich + " = " + wert);

        } catch (SQLException e) {
            System.out.println("Spalte konnte nicht gelöscht werden durch: " + e.getMessage());
        }
    }



    /**
     * Speichert alle Informationen über einen Bon in die DB und ist so implementiert, dass entweder alles committet wird
     * oder nichts, damit keine halben Einträge drin sind.
     *
     * @param bon der zu speichernde Bon mit allen Verkaufsdetails
     */
    public static void bonErweitern(Bon bon) throws SQLException{
        String sql1 = "INSERT INTO verkaeufe (gesamtbetrag) VALUES (?)";
        String sql2 = "INSERT INTO verkaufs_details (verkauf_id, produkt_id, menge, einzelpreis) VALUES (?, ?, ?, ?)";
        String sql3 = "UPDATE produkte p SET p.bestand = p.bestand - ? WHERE p.id = ? AND p.bestand >= ?";

        Connection connectionVerkauf = getConnection();
        connectionVerkauf.setAutoCommit(false);

        try (PreparedStatement preparedStatement1 = connectionVerkauf.prepareStatement(sql1, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement preparedStatement2 = connectionVerkauf.prepareStatement(sql2);
             PreparedStatement preparedStatement3 = connectionVerkauf.prepareStatement(sql3)) {

            preparedStatement1.setObject(1, bon.getGesamtpreis());
            preparedStatement1.executeUpdate();
            ResultSet keys = preparedStatement1.getGeneratedKeys();
            keys.next();
            int verkaufId = keys.getInt(1);

            for (VerkaufsDetail v : bon.getVerkaufsDetails()) {
                preparedStatement2.setObject(1, verkaufId);
                preparedStatement2.setObject(2, v.getProdukte().getId());
                preparedStatement2.setObject(3, v.getMenge());
                preparedStatement2.setObject(4, v.getProdukte().getPreis());
                preparedStatement2.executeUpdate();
                preparedStatement3.setObject(1, v.getMenge());
                preparedStatement3.setObject(2, v.getProdukte().getId());
                preparedStatement3.setObject(3, v.getMenge());
                int geaendert = preparedStatement3.executeUpdate();
                if (geaendert <= 0) {
                    throw new SQLException(v.getProdukte().getName() + " reicht nicht aus!");
                }
            }
            connectionVerkauf.commit();
        } catch (SQLException e) {
            connectionVerkauf.rollback();
            throw e;
        } finally {
            connectionVerkauf.close();
        }
    }
}