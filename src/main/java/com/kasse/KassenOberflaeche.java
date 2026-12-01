package com.kasse;

import com.kasse.db.DatabaseManager;
import com.kasse.model.Bon;
import com.kasse.model.Produkte;
import com.kasse.model.VerkaufsDetail;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Vorläufige Kassen-Oberfläche (mit KI-Unterstützung erstellt), bis die eigene Oberfläche steht.
 *
 * Sie zeigt das Sortiment aus der Datenbank, sammelt die angeklickten Produkte
 * und übergibt beim Speichern einen fertigen Bon an DatabaseManager.bonErweitern(bon).
 * Was beim Speichern in der Datenbank passiert, entscheidet allein der DatabaseManager.
 */
public class KassenOberflaeche extends Application {

    /** Ein Produkt zusammen mit seiner Kategorie aus der Datenbank. */
    private record Artikel(Produkte produkt, String kategorie) {}

    private static final String ALLE = "Alle";

    private final List<Artikel> sortiment = new ArrayList<>();
    private final Map<Produkte, Integer> warenkorb = new LinkedHashMap<>();

    private final HBox kategorieLeiste = new HBox(8);
    private final FlowPane kacheln = new FlowPane(12, 12);
    private final VBox bonZeilen = new VBox(6);
    private final Label summe = new Label();
    private final Label status = new Label();
    private final Button speichern = new Button("Bon speichern");
    private final Button leeren = new Button("Leeren");

    private String aktiveKategorie = ALLE;

    @Override
    public void start(Stage fenster) {
        String ladeFehler = ladeSortiment();

        BorderPane wurzel = new BorderPane();
        wurzel.setTop(baueKopf());
        wurzel.setCenter(baueProduktBereich(ladeFehler));
        wurzel.setRight(baueBonBereich());

        zeigeKategorien();
        zeigeKacheln();
        zeigeBon();

        Scene szene = new Scene(wurzel, 1100, 700);
        szene.getStylesheets().add(getClass().getResource("/kasse.css").toExternalForm());

        fenster.setTitle("Café POS");
        fenster.setMinWidth(860);
        fenster.setMinHeight(520);
        fenster.setScene(szene);
        fenster.show();
    }

    // =========================================================================
    // DATEN
    // =========================================================================

    /** Liest das Sortiment aus der Datenbank. Gibt eine Fehlermeldung zurück oder null, wenn alles geklappt hat. */
    private String ladeSortiment() {
        String sql = "SELECT id, name, kategorie, preis, bestand FROM produkte ORDER BY kategorie, name";

        try (Connection verbindung = DatabaseManager.getConnection();
             PreparedStatement befehl = verbindung.prepareStatement(sql);
             ResultSet zeilen = befehl.executeQuery()) {

            while (zeilen.next()) {
                Produkte produkt = new Produkte(
                        zeilen.getInt("id"),
                        zeilen.getString("name"),
                        zeilen.getDouble("preis"),
                        zeilen.getInt("bestand"));
                sortiment.add(new Artikel(produkt, zeilen.getString("kategorie")));
            }
            return null;
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    // =========================================================================
    // AUFBAU
    // =========================================================================

    private HBox baueKopf() {
        Label titel = new Label("CAFÉ POS");
        titel.getStyleClass().add("titel");
        Label unterzeile = new Label("Kasse");
        unterzeile.getStyleClass().add("leise");

        HBox kopf = new HBox(12, titel, unterzeile);
        kopf.setAlignment(Pos.BASELINE_LEFT);
        kopf.getStyleClass().add("kopf");
        return kopf;
    }

    private VBox baueProduktBereich(String ladeFehler) {
        ScrollPane rollbereich = new ScrollPane(kacheln);
        rollbereich.setFitToWidth(true);
        rollbereich.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(rollbereich, Priority.ALWAYS);

        VBox bereich = new VBox(16, kategorieLeiste, rollbereich);
        bereich.setPadding(new Insets(20));

        if (ladeFehler != null) {
            Label fehler = new Label("Die Datenbank ist nicht erreichbar.\n"
                    + "Im Projektordner starten mit: podman-compose up -d\n\n" + ladeFehler);
            fehler.getStyleClass().add("fehler");
            fehler.setWrapText(true);
            bereich.getChildren().setAll(fehler);
        }
        return bereich;
    }

    private VBox baueBonBereich() {
        Label ueberschrift = new Label("Bon");
        ueberschrift.getStyleClass().add("ueberschrift");

        ScrollPane rollbereich = new ScrollPane(bonZeilen);
        rollbereich.setFitToWidth(true);
        rollbereich.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(rollbereich, Priority.ALWAYS);

        Label summeText = new Label("Gesamt");
        summeText.getStyleClass().add("leise");
        Region luecke = new Region();
        HBox.setHgrow(luecke, Priority.ALWAYS);
        summe.getStyleClass().add("summe");
        HBox summenZeile = new HBox(summeText, luecke, summe);
        summenZeile.setAlignment(Pos.BASELINE_LEFT);
        summenZeile.getStyleClass().add("summenzeile");

        speichern.getStyleClass().add("haupt");
        speichern.setMaxWidth(Double.MAX_VALUE);
        speichern.setOnAction(e -> speichereBon());
        HBox.setHgrow(speichern, Priority.ALWAYS);

        leeren.getStyleClass().add("neben");
        leeren.setOnAction(e -> {
            warenkorb.clear();
            status.setText("");
            zeigeBon();
        });

        HBox knoepfe = new HBox(8, leeren, speichern);

        status.getStyleClass().add("leise");
        status.setWrapText(true);

        VBox bereich = new VBox(14, ueberschrift, rollbereich, summenZeile, knoepfe, status);
        bereich.getStyleClass().add("bon");
        bereich.setPrefWidth(360);
        bereich.setMinWidth(320);
        return bereich;
    }

    // =========================================================================
    // ANZEIGE
    // =========================================================================

    private void zeigeKategorien() {
        Set<String> kategorien = new LinkedHashSet<>();
        kategorien.add(ALLE);
        for (Artikel artikel : sortiment) {
            kategorien.add(artikel.kategorie());
        }

        kategorieLeiste.getChildren().clear();
        for (String kategorie : kategorien) {
            Button knopf = new Button(kategorie);
            knopf.getStyleClass().add("kategorie");
            if (kategorie.equals(aktiveKategorie)) {
                knopf.getStyleClass().add("aktiv");
            }
            knopf.setOnAction(e -> {
                aktiveKategorie = kategorie;
                zeigeKategorien();
                zeigeKacheln();
            });
            kategorieLeiste.getChildren().add(knopf);
        }
    }

    private void zeigeKacheln() {
        kacheln.getChildren().clear();
        for (Artikel artikel : sortiment) {
            if (!aktiveKategorie.equals(ALLE) && !aktiveKategorie.equals(artikel.kategorie())) {
                continue;
            }
            Produkte produkt = artikel.produkt();

            Label name = new Label(produkt.getName());
            name.getStyleClass().add("kachel-name");
            name.setWrapText(true);
            name.setMaxWidth(138);
            name.setMinHeight(Region.USE_PREF_SIZE);
            Label preis = new Label(euro(produkt.getPreis()));
            preis.getStyleClass().add("kachel-preis");
            Label bestand = new Label(artikel.kategorie() + " · Lager " + produkt.getBestand());
            bestand.getStyleClass().add("kachel-info");

            Region luecke = new Region();
            VBox.setVgrow(luecke, Priority.ALWAYS);
            VBox inhalt = new VBox(4, name, luecke, preis, bestand);
            inhalt.setAlignment(Pos.TOP_LEFT);

            Button kachel = new Button();
            kachel.setGraphic(inhalt);
            kachel.getStyleClass().add("kachel");
            kachel.setPrefSize(168, 118);
            kachel.setOnAction(e -> aendereMenge(produkt, 1));
            kacheln.getChildren().add(kachel);
        }
    }

    private void zeigeBon() {
        bonZeilen.getChildren().clear();

        if (warenkorb.isEmpty()) {
            Label leer = new Label("Noch nichts ausgewählt.\nProdukt anklicken, um es auf den Bon zu setzen.");
            leer.getStyleClass().add("leise");
            leer.setWrapText(true);
            bonZeilen.getChildren().add(leer);
        }

        for (Map.Entry<Produkte, Integer> eintrag : warenkorb.entrySet()) {
            Produkte produkt = eintrag.getKey();
            int menge = eintrag.getValue();

            Label name = new Label(produkt.getName());
            name.getStyleClass().add("zeile-name");
            Label einzel = new Label("je " + euro(produkt.getPreis()));
            einzel.getStyleClass().add("kachel-info");
            VBox links = new VBox(2, name, einzel);
            HBox.setHgrow(links, Priority.ALWAYS);

            Button minus = new Button("−");
            minus.getStyleClass().add("menge");
            minus.setOnAction(e -> aendereMenge(produkt, -1));
            Label anzahl = new Label(String.valueOf(menge));
            anzahl.getStyleClass().add("anzahl");
            Button plus = new Button("+");
            plus.getStyleClass().add("menge");
            plus.setOnAction(e -> aendereMenge(produkt, 1));

            Label betrag = new Label(euro(menge * produkt.getPreis()));
            betrag.getStyleClass().add("betrag");
            betrag.setMinWidth(72);
            betrag.setAlignment(Pos.CENTER_RIGHT);

            HBox zeile = new HBox(8, links, minus, anzahl, plus, betrag);
            zeile.setAlignment(Pos.CENTER_LEFT);
            zeile.getStyleClass().add("zeile");
            bonZeilen.getChildren().add(zeile);
        }

        summe.setText(euro(baueBon().getGesamtpreis()));
        speichern.setDisable(warenkorb.isEmpty());
        leeren.setDisable(warenkorb.isEmpty());
    }

    // =========================================================================
    // AKTIONEN
    // =========================================================================

    private void aendereMenge(Produkte produkt, int unterschied) {
        int neu = warenkorb.getOrDefault(produkt, 0) + unterschied;
        if (neu <= 0) {
            warenkorb.remove(produkt);
        } else {
            warenkorb.put(produkt, neu);
        }
        status.setText("");
        zeigeBon();
    }

    /** Macht aus der aktuellen Auswahl ein Bon-Objekt. */
    private Bon baueBon() {
        Bon bon = new Bon();
        for (Map.Entry<Produkte, Integer> eintrag : warenkorb.entrySet()) {
            bon.getVerkaufsDetails().add(new VerkaufsDetail(eintrag.getKey(), eintrag.getValue()));
        }
        return bon;
    }

    private void speichereBon() {
        try {
            Bon bon = baueBon();
            DatabaseManager.bonErweitern(bon);
            status.setText("Bon über " + euro(bon.getGesamtpreis()) + " gespeichert!");
            warenkorb.clear();
        } catch (Exception e) {
            status.setText(e.getMessage());
        }
        zeigeBon();
    }

    private static String euro(double betrag) {
        return String.format(Locale.GERMANY, "%.2f €", betrag);
    }
}
