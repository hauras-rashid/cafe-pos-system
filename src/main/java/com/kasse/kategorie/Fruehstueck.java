package com.kasse.kategorie;

import java.util.ArrayList;

public class Fruehstueck implements Produkt {
    private String name;
    private double preis;
    private int bestand;
    ArrayList<Fruehstueck> fruehstuecksliste = new ArrayList<>();

    // Konstruktor für Getränke
    public Fruehstueck(String name, double preis, int bestand) {
        this.name = name;
        this.preis = preis;
        this.bestand = bestand;
        fruehstuecksliste.add(this);
    }

    // --- Ab hier werden die Pflichten aus dem Interface erfüllt ---
    @Override
    public String getName() { return name; }

    @Override
    public double getPreis() { return preis; }

    @Override
    public int getBestand() { return bestand; }

    @Override
    public String getKategorie() { return "Getränk"; }
}
