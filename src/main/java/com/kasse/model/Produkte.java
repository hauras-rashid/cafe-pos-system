package com.kasse.model;

/**
 * Repräsentiert ein Kategorie.Produkt aus dem Sortiment des Cafés.
 */
public class Produkte {

    private int id; // Wichtig für die Zuordnung in der Datenbank
    private String name;
    private double preis;
    private int bestand;
    private String sorte;

    // Konstruktor für neue Produkte (die noch keine ID von der DB haben)
    public Produkte(String name, double preis, int bestand){
        this.name = name;
        this.preis = preis;
        this.bestand = bestand;
    }

    // Zweiter Konstruktor, wenn wir Produkte AUS der Datenbank laden (mit ID)
    public Produkte(int id, String name, double preis, int bestand){
        this.id = id;
        this.name = name;
        this.preis = preis;
        this.bestand = bestand;
    }

    public int getId() {
        return id;
    }

    public double getPreis() {
        return preis;
    }

    public String getName() {
        return name;
    }

    public int getBestand() {
        return bestand;
    }
    public String getSorte() {return sorte;}
}