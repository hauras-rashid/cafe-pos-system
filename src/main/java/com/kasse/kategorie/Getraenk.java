package com.kasse.kategorie;

import java.util.ArrayList;

public class Getraenk implements Produkt {
    private String name;
    private double preis;
    private int bestand;
    public static ArrayList<Getraenk> getraenkeliste = new ArrayList<>();


    // Konstruktor für Getränke
    public Getraenk(String name, double preis, int bestand) {
        this.name = name;
        this.preis = preis;
        this.bestand = bestand;
        getraenkeliste.add(this);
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
