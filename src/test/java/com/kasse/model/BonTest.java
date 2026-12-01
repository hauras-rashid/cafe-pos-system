package com.kasse.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BonTest {

    @Test
    void leererBonKostetNichts() {
        assertEquals(0.0, new Bon().getGesamtpreis());
    }

    @Test
    void gesamtpreisSummiertAllePosten() {
        Bon bon = new Bon();
        bon.getVerkaufsDetails().add(new VerkaufsDetail(new Produkte("Espresso", 2.50, 10), 2));
        bon.getVerkaufsDetails().add(new VerkaufsDetail(new Produkte("Croissant", 2.20, 10), 1));

        assertEquals(7.20, bon.getGesamtpreis(), 0.001);
    }
}
