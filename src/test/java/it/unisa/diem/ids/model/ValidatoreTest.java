/**
 * @file ValidatoreTest.java
 * @brief Unit test della classe Validatore (IU3.1, NF8).
 * @author RaffaeleTucci
 */
package it.unisa.diem.ids.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * @brief Test black-box e white-box della classe Validatore (JUnit 4).
 *
 * Black-box: casi scelti dalla specifica e dai contratti Doxygen
 * (testo valido con e senza spazi esterni, null, stringa vuota/spazi,
 * presenza del carattere riservato '|').
 * White-box: copertura dei rami della condizione composta null/vuoto e
 * verifica della propagazione dinamica di nomeCampo nei messaggi.
 */
public class ValidatoreTest {

    // =====================================================================
    // BLACK-BOX — testoObbligatorio
    // =====================================================================

    /** UTC-V1: testo valido senza spazi esterni -> restituito invariato. */
    @Test
    public void testTestoValidoSenzaSpazi() {
        assertEquals("Aula Magna", Validatore.testoObbligatorio("Aula Magna", "Nome"));
    }

    /** UTC-V2: testo valido con spazi/tab iniziali e finali -> trim applicato, spazi interni conservati. */
    @Test
    public void testTestoValidoConSpaziEsterni() {
        assertEquals("Analisi I", Validatore.testoObbligatorio("  Analisi I \t", "Denominazione"));
    }

    /** UTC-V3: valore null -> IllegalArgumentException (campo obbligatorio). */
    @Test
    public void testValoreNulloRifiutato() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio(null, "Nome"));
        assertEquals("Nome non valido: il campo è obbligatorio", e.getMessage());
    }

    /** UTC-V4: stringa vuota o composta solo da spazi -> IllegalArgumentException. */
    @Test
    public void testStringaVuotaOSoliSpaziRifiutata() {
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("", "Edificio"));
        assertEquals("Edificio non valido: il campo è obbligatorio", e1.getMessage());

        IllegalArgumentException e2 = assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("   \t\n ", "Cognome"));
        assertEquals("Cognome non valido: il campo è obbligatorio", e2.getMessage());
    }

    /** UTC-V5: carattere riservato '|' in qualunque posizione -> IllegalArgumentException. */
    @Test
    public void testCarattereRiservatoRifiutato() {
        IllegalArgumentException e1 = assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("|Aula", "Nome"));
        assertEquals("Nome non valido: contiene il carattere riservato '|'", e1.getMessage());

        assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("Au|la", "Nome"));
        assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("Aula|", "Nome"));
        assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("|", "Nome"));
    }

    // =====================================================================
    // WHITE-BOX — copertura rami e costanti
    // =====================================================================

    /**
     * UTC-V6 (ramo corto-circuito if): distingue il ramo valore == null
     * dal ramo valore != null && valore.trim().isEmpty().
     */
    @Test
    public void testRamiCondizioneNullEVuoto() {
        assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio(null, "Campo"));
        assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("   ", "Campo"));
    }

    /**
     * UTC-V7 (secondo if con spazi esterni): superato il primo controllo su
     * trim().isEmpty(), il controllo su indexOf(CARATTERE_RISERVATO) intercetta
     * il separatore anche se circondato da spazi.
     */
    @Test
    public void testCarattereRiservatoConSpaziEsterni() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Validatore.testoObbligatorio("  A|1  ", "Codice"));
        assertTrue(e.getMessage().contains("Codice"));
        assertTrue(e.getMessage().contains(String.valueOf(Validatore.CARATTERE_RISERVATO)));
    }
}
