package com.kasse.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Repräsentiert einen digitalen Kassenzettel im Arbeitsspeicher,
 * der alle gekauften Positionen sammelt und formatiert ausgeben kann.
 */
public class Bon {

    // Liste, die alle einzelnen Verkaufspositionen (Artikel + Menge) speichert
    private List<VerkaufsDetail> verkaufsDetails;

    /**
     * Konstruktor: Erstellt einen neuen, leeren Bon und
     * initialisiert die Liste für die Verkaufsdetails.
     */
    public Bon(){
        this.verkaufsDetails = new ArrayList<>();
    }

    /**
     * Baut den Kassenzettel optisch auf und gibt ihn auf der Konsole aus.
     * Nutzt die aktuelle Systemzeit des Laptops.
     */
    public void zettel(){
        // Holt das aktuelle Datum und die Uhrzeit direkt vom Betriebssystem des Laptops
        LocalDateTime jetzt = LocalDateTime.now();

        // Erstellt eine Formatierungsschablone für die deutsche Anzeige (Tag.Monat.Jahr Stunde:Minute:Sekunde)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        // --- OPTISCHER DRUCK DES BONS ---
        System.out.println("========================================");
        System.out.println(">>>>>>>>>>>>>>> CAFÉ POS <<<<<<<<<<<<<<<");
        // Verbindet die aktuelle Zeit mit der oben definierten Schablone
        System.out.println("Datum-Uhrzeit: "+ jetzt.format(formatter));
        System.out.println("----------------------------------------");

        // Schleife: Wandert Zeile für Zeile durch alle gekauften Artikel auf dem Bon
        for (VerkaufsDetail v: verkaufsDetails){
            // Ruft die Text-Formatierung des jeweiligen Artikels auf und gibt sie aus
            System.out.println(v.formatierteZeile());
        }

        System.out.println("----------------------------------------");
        // Ruft die Methode getGesamtpreis() auf, um die Endsumme anzuzeigen
        System.out.println("Gesamtbetrag: "+ getGesamtpreis()+ " €");
        System.out.println("========================================");
    }

    /**
     * Getter-Methode, damit andere Klassen (wie der DatabaseManager)
     * auf die Liste der Artikel zugreifen können.
     */
    public List<VerkaufsDetail> getVerkaufsDetails() {
        return verkaufsDetails;
    }

    /**
     * Berechnet die Gesamtsumme des gesamten Bons, indem die Preise
     * aller einzelnen Posten in der Liste zusammengezählt werden.
     */
    public double getGesamtpreis(){
        double gesamtEinkauf = 0;

        // Wandert durch alle Posten und addiert deren jeweiligen Gesamtpreis auf die Summe
        for(VerkaufsDetail verkaufsDetail : this.verkaufsDetails){
            gesamtEinkauf += verkaufsDetail.getGesamtpreis();
        }
        return gesamtEinkauf;
    }
}