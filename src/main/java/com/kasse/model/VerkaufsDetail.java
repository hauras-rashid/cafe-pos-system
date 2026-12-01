package com.kasse.model;

/**
 * Repräsentiert eine einzelne Zeile auf dem Kassenzettel (ein Posten).
 * Verknüpft ein bestimmtes Kategorie.Produkt mit der vom Kunden gewählten Menge.
 */
public class VerkaufsDetail {

    private Produkte produkte;
    private int menge;

    /**
     * Erstellt eine neue Bon-Zeile.
     * @param p Das ausgewählte Kategorie.Produkt.
     * @param m Die Anzahl/Menge des Produkts.
     */
    public VerkaufsDetail(Produkte p, int m){
        this.produkte = p;
        this.menge = m;
    }

    /**
     * Berechnet den Gesamtpreis für diesen spezifischen Posten (Menge * Einzelpreis).
     */
    public double getGesamtpreis(){
        return this.menge * this.produkte.getPreis();
    }

    /**
     * Baut einen formatierten Text für die Anzeige im Bon-Popup zusammen.
     * Beispiel: "2x Espresso (je 2.50 €) = 5.0"
     */
    public String formatierteZeile(){
        return this.menge + "x " + this.produkte.getName() + " (je " + produkte.getPreis() + " €) = " + getGesamtpreis() + " €";
    }

    /**gibt die verkaufte Menge zurück
     * @return menge
     */
    public int getMenge(){
        return this.menge;
    }

    /**
     * gibt die verkauften Produkte zurück
     * @return produkte
     */
    public Produkte getProdukte(){
        return this.produkte;
    }
}