package it.unisa.diem.ids.model;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class DocenteTest {
    private Docente docente;

    @Before
    public void setUp() {
        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCostruttoreNormalizzaEmailEPulisceICampi() {
        Docente nuovo = new Docente("  MARIO.ROSSI@UNISA.IT  ", " Mario ", " Rossi ");

        assertEquals("mario.rossi@unisa.it", nuovo.getEmail());
        assertEquals("Mario", nuovo.getNome());
        assertEquals("Rossi", nuovo.getCognome());
    }

    @Test
    public void testCostruttoreRifiutaEmailVuotaOMalformata() {
        assertThrows(IllegalArgumentException.class,
                () -> new Docente(" ", "Mario", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi.unisa.it", "Mario", "Rossi"));
    }

    @Test
    public void testCostruttoreRifiutaNomeVuotoECognomeNullo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "Mario", null));
    }

    @Test
    public void testCostruttoreRifiutaIlSeparatoreNeiCampiDiTesto() {
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "Ma|rio", "Rossi"));
        assertThrows(IllegalArgumentException.class,
                () -> new Docente("mario.rossi@unisa.it", "Mario", "Ros|si"));
    }

    @Test
    public void testAggiornaCambiaNomeECognomeEConservaEmail() {
        docente.aggiorna(" Luca ", " Verdi ");

        assertEquals("Luca", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testAggiornaConNomeNulloConservaIDati() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna(null, "Verdi"));

        assertDatiOriginali();
    }

    @Test
    public void testAggiornaConNomeDiSoliSpaziConservaIDati() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna("   ", "Verdi"));

        assertDatiOriginali();
    }

    @Test
    public void testAggiornaConCognomeVuotoConservaIDati() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna("Luca", " "));

        assertDatiOriginali();
    }

    @Test
    public void testAggiornaConSeparatoreNelCognomeConservaIDati() {
        assertThrows(IllegalArgumentException.class, () -> docente.aggiorna("Luca", "Ver|di"));

        assertDatiOriginali();
    }

    @Test
    public void testCognomeContieneTrovaUnTestoParzialeInMaiuscolo() {
        assertTrue(docente.cognomeContiene("OSS"));
    }

    @Test
    public void testCognomeContieneRestituisceFalseSeIlTestoManca() {
        assertFalse(docente.cognomeContiene("VER"));
    }

    @Test
    public void testCompareToDistinguePrimaIlCognome() {
        Docente altro = new Docente("z@unisa.it", "Zeno", "bianchi");

        assertTrue(altro.compareTo(docente) < 0);
        assertTrue(docente.compareTo(altro) > 0);
    }

    @Test
    public void testCompareToDistingueIlNomeAParitaDiCognome() {
        Docente altro = new Docente("anna.rossi@unisa.it", "Anna", "rossi");

        assertTrue(altro.compareTo(docente) < 0);
    }

    @Test
    public void testCompareToRestituisceZeroPerNomiECognomiEquivalenti() {
        Docente omonimo = new Docente("altro@unisa.it", "MARIO", "rossi");

        assertEquals(0, docente.compareTo(omonimo));
    }

    @Test
    public void testEqualsEHashCodeUsanoEmailComeIdentita() {
        Docente stessaEmail = new Docente("MARIO.ROSSI@UNISA.IT", "Luca", "Verdi");
        Docente emailDiversa = new Docente("altro@unisa.it", "Mario", "Rossi");

        assertEquals(docente, stessaEmail);
        assertEquals(stessaEmail, docente);
        assertEquals(docente.hashCode(), stessaEmail.hashCode());
        assertNotEquals(docente, emailDiversa);
        assertNotEquals("mario.rossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testToStringMostraCognomeENome() {
        assertEquals("Rossi Mario", docente.toString());
    }

    private void assertDatiOriginali() {
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
        assertEquals("mario.rossi@unisa.it", docente.getEmail());
    }
}
