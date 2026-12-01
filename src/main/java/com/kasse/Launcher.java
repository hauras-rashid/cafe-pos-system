package com.kasse;

import javafx.application.Application;

/**
 * Startklasse. JavaFX verlangt, dass die main-Methode in einer Klasse liegt,
 * die nicht von Application erbt, sonst startet das Programm aus der IDE nicht.
 */
public class Launcher {

    public static void main(String[] args) {
        Application.launch(KassenOberflaeche.class, args);
    }
}
