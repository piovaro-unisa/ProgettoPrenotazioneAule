package it.unisa.diem.ids.model;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class DocenteWhiteBoxTest {
    private Docente docente;

    @Before
    public void setUp() {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCompareToUsaIlCognomeQuandoIDueCognomiDifferiscono() {
        Docente altro = new Docente("zeno.bianchi@unisa.it", "Zeno", "Bianchi");

        assertTrue(altro.compareTo(docente) < 0);
    }

    @Test
    public void testCompareToUsaIlNomeQuandoICognomiCoincidono() {
        Docente altro = new Docente("anna.rossi@unisa.it", "Anna", "rossi");

        assertTrue(altro.compareTo(docente) < 0);
    }

    @Test
    public void testAggiornaRifiutaIlNomeNullo() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna(null, "Verdi"));

        assertDatiOriginali();
    }

    @Test
    public void testAggiornaRifiutaIlNomeDiSoliSpazi() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna("   ", "Verdi"));

        assertDatiOriginali();
    }

    @Test
    public void testAggiornaRifiutaIlSeparatoreNelCognomeEConservaIlNome() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna("Luca", "Ver|di"));

        assertDatiOriginali();
    }

    @Test
    public void testAggiornaAssegnaEntrambiICampiDopoLaValidazione() {
        docente.aggiorna(" Luca ", " Verdi ");

        assertEquals("Luca", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    private void assertDatiOriginali() {
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }
}
