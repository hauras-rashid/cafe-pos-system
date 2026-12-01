import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Kleine SQL-Konsole für die Café-Datenbank. Wird über das Skript ./sql gestartet.
 * Verbindungsdaten wie in DatabaseManager: CAFE_DB_URL, CAFE_DB_USER, CAFE_DB_PASSWORD.
 */
public class Sql {

    public static void main(String[] args) throws Exception {
        String url = env("CAFE_DB_URL", "jdbc:mariadb://localhost:3307/cafe_pos_db");
        String user = env("CAFE_DB_USER", "cafe");
        String pass = env("CAFE_DB_PASSWORD", "cafe");
        // Erlaubt mehrere, durch ; getrennte Befehle auf einmal (z.B. ganze .sql-Dateien)
        url += (url.contains("?") ? "&" : "?") + "allowMultiQueries=true";

        try (Connection con = DriverManager.getConnection(url, user, pass)) {
            if (args.length >= 2 && args[0].equals("-f")) {
                System.exit(ausfuehren(con, Files.readString(Path.of(args[1]))) ? 0 : 1);
            } else if (args.length == 1 && args[0].equals("--interaktiv")) {
                konsole(con);
            } else if (args.length == 0) {
                String sql = new String(System.in.readAllBytes(), StandardCharsets.UTF_8);
                System.exit(ausfuehren(con, sql) ? 0 : 1);
            } else {
                System.exit(ausfuehren(con, String.join(" ", args)) ? 0 : 1);
            }
        } catch (SQLException e) {
            System.err.println("Keine Verbindung zur Datenbank: " + e.getMessage());
            System.err.println("Läuft die Datenbank? (docker compose up -d)");
            System.exit(2);
        }
    }

    private static void konsole(Connection con) throws Exception {
        System.out.println("Verbunden mit " + con.getCatalog() + ". Befehle mit ; abschließen, Ende mit exit oder Strg+D.");
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringBuilder puffer = new StringBuilder();
        while (true) {
            System.out.print(puffer.isEmpty() ? "sql> " : "  -> ");
            System.out.flush();
            String zeile = in.readLine();
            if (zeile == null) {
                System.out.println();
                return;
            }
            String kurz = zeile.trim();
            if (puffer.isEmpty() && (kurz.equalsIgnoreCase("exit") || kurz.equalsIgnoreCase("quit")
                    || kurz.equalsIgnoreCase("exit;") || kurz.equalsIgnoreCase("quit;"))) {
                return;
            }
            puffer.append(zeile).append('\n');
            if (kurz.endsWith(";")) {
                ausfuehren(con, puffer.toString());
                puffer.setLength(0);
            }
        }
    }

    /** Führt einen oder mehrere Befehle aus und gibt die Ergebnisse aus. */
    private static boolean ausfuehren(Connection con, String sql) {
        if (sql.isBlank()) {
            return true;
        }
        try (Statement st = con.createStatement()) {
            boolean istErgebnis = st.execute(sql);
            while (true) {
                if (istErgebnis) {
                    try (ResultSet rs = st.getResultSet()) {
                        tabelleAusgeben(rs);
                    }
                } else {
                    int anzahl = st.getUpdateCount();
                    if (anzahl == -1) {
                        break;
                    }
                    System.out.println("OK, " + anzahl + (anzahl == 1 ? " Zeile" : " Zeilen") + " betroffen");
                }
                istErgebnis = st.getMoreResults();
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Fehler: " + e.getMessage());
            return false;
        }
    }

    private static void tabelleAusgeben(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int spalten = meta.getColumnCount();
        int[] breite = new int[spalten];
        String[] kopf = new String[spalten];
        for (int i = 0; i < spalten; i++) {
            kopf[i] = meta.getColumnLabel(i + 1);
            breite[i] = kopf[i].length();
        }
        List<String[]> zeilen = new ArrayList<>();
        while (rs.next()) {
            String[] zeile = new String[spalten];
            for (int i = 0; i < spalten; i++) {
                String wert = rs.getString(i + 1);
                zeile[i] = wert == null ? "NULL" : wert.replace("\n", "\\n");
                breite[i] = Math.max(breite[i], zeile[i].length());
            }
            zeilen.add(zeile);
        }

        StringBuilder linie = new StringBuilder("+");
        for (int b : breite) {
            linie.append("-".repeat(b + 2)).append('+');
        }
        System.out.println(linie);
        zeileAusgeben(kopf, breite);
        System.out.println(linie);
        for (String[] zeile : zeilen) {
            zeileAusgeben(zeile, breite);
        }
        System.out.println(linie);
        System.out.println(zeilen.size() + (zeilen.size() == 1 ? " Zeile" : " Zeilen"));
    }

    private static void zeileAusgeben(String[] werte, int[] breite) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < werte.length; i++) {
            sb.append(' ').append(werte[i]).append(" ".repeat(breite[i] - werte[i].length())).append(" |");
        }
        System.out.println(sb);
    }

    private static String env(String key, String standard) {
        String wert = System.getenv(key);
        return (wert == null || wert.isBlank()) ? standard : wert;
    }
}
