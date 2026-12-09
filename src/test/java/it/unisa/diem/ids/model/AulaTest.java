/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file AulaTest.java
 * @brief Unit test della classe Aula (NF10).
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.model;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * @brief Test black-box e white-box della classe Aula (JUnit 4.13).
 *
 * Black-box: casi scelti dalla specifica (contratti Doxygen, ED1.1–ED1.5)
 * con classi di equivalenza e valori limite.
 * White-box: casi aggiunti guardando il codice, per coprire tutti i percorsi
 * linearmente indipendenti di costruttore, aggiorna ed equals.
 */
public class AulaTest {

    private Aula aula; ///< Fixture: un'aula valida, ricreata prima di ogni test.

    @Before
    public void setUp() {
        aula = new Aula("A1", "Aula Magna", "Edificio E", 0, 200);
    }

    private void assertCampi(Aula a, String codice, String nome, String edificio, int piano, int capienza) {
        assertEquals(codice, a.getCodice());
        assertEquals(nome, a.getNome());
        assertEquals(edificio, a.getEdificio());
        assertEquals(piano, a.getPiano());
        assertEquals(capienza, a.getCapienza());
    }

    // =====================================================================
    // BLACK-BOX — Costruttore
    // =====================================================================

    /** UTC-A1: classe "tutti i valori validi" (input tipico). */
    @Test
    public void testCostruttoreValoriValidi() {
        assertCampi(aula, "A1", "Aula Magna", "Edificio E", 0, 200);
    }

    /** UTC-A2: codice in minuscolo -> memorizzato in maiuscolo (contratto del costruttore). */
    @Test
    public void testCostruttoreCodiceMinuscolo() {
        Aula a = new Aula("p3", "Aula P3", "Edificio F", 1, 80);
        assertEquals("P3", a.getCodice());
    }

    /** UTC-A3: codice con spazi esterni -> accettato senza spazi (Validatore toglie gli spazi). */
    @Test
    public void testCostruttoreCodiceConSpazi() {
        Aula a = new Aula("  L2 ", "Laboratorio 2", "Edificio E", -1, 40);
        assertEquals("L2", a.getCodice());
    }

    /** UTC-A4: classe "codice mancante": null, vuoto, solo spazi. */
    @Test
    public void testCostruttoreCodiceMancante() {
        assertThrows(IllegalArgumentException.class, () -> new Aula(null, "Aula", "Ed", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("", "Aula", "Ed", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("   ", "Aula", "Ed", 0, 10));
    }

    /** UTC-A5: classe "codice non alfanumerico" (ED1.1). */
    @Test
    public void testCostruttoreCodiceNonAlfanumerico() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A-1", "Aula", "Ed", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A 1", "Aula", "Ed", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A|1", "Aula", "Ed", 0, 10));
    }

    /** UTC-A6: classe "nome non valido": null, vuoto, con il carattere riservato '|'. */
    @Test
    public void testCostruttoreNomeNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", null, "Ed", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "", "Ed", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula|Magna", "Ed", 0, 10));
    }

    /** UTC-A7: classe "edificio non valido": null, vuoto. */
    @Test
    public void testCostruttoreEdificioNonValido() {
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula", null, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula", "  ", 0, 10));
    }

    /** UTC-A8: piano: negativo (seminterrato), zero e positivo sono tutti validi (ED1.4). */
    @Test
    public void testCostruttorePiano() {
        assertEquals(-1, new Aula("S1", "Seminterrato", "Ed", -1, 10).getPiano());
        assertEquals(0, new Aula("T1", "Terra", "Ed", 0, 10).getPiano());
        assertEquals(3, new Aula("T3", "Terzo", "Ed", 3, 10).getPiano());
    }

    /** UTC-A9: valori limite della capienza (ED1.5: intero > 0): 1 valido, 0 e -1 no. */
    @Test
    public void testCostruttoreCapienzaValoriLimite() {
        assertEquals(1, new Aula("A2", "Piccola", "Ed", 0, 1).getCapienza());
        assertThrows(IllegalArgumentException.class, () -> new Aula("A2", "Piccola", "Ed", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Aula("A2", "Piccola", "Ed", 0, -1));
    }

    // =====================================================================
    // BLACK-BOX — aggiorna
    // =====================================================================

    /** UTC-A10: valori validi -> i campi cambiano, il codice no (UC2). */
    @Test
    public void testAggiornaValoriValidi() {
        aula.aggiorna("Aula Nuova", "Edificio F", 2, 150);
        assertCampi(aula, "A1", "Aula Nuova", "Edificio F", 2, 150);
    }

    /** UTC-A11: capienza non valida -> eccezione e aula invariata (postcondizione di aggiorna). */
    @Test
    public void testAggiornaCapienzaNonValidaLasciaAulaInvariata() {
        assertThrows(IllegalArgumentException.class, () -> aula.aggiorna("Altro", "Altro", 5, 0));
        assertCampi(aula, "A1", "Aula Magna", "Edificio E", 0, 200);
    }

    // =====================================================================
    // BLACK-BOX — nomeContiene
    // =====================================================================

    /** UTC-A12: sottostringa presente, con maiuscole/minuscole diverse (FI1.7). */
    @Test
    public void testNomeContienePresenteIgnorandoMaiuscole() {
        assertTrue(aula.nomeContiene("magna"));
        assertTrue(aula.nomeContiene("AULA"));
        assertTrue(aula.nomeContiene("Aula Magna"));
    }

    /** UTC-A13: testo assente. */
    @Test
    public void testNomeContieneAssente() {
        assertFalse(aula.nomeContiene("Laboratorio"));
    }

    /** UTC-A14: valore limite: testo vuoto (ogni stringa contiene la stringa vuota). */
    @Test
    public void testNomeContieneTestoVuoto() {
        assertTrue(aula.nomeContiene(""));
    }

    // =====================================================================
    // BLACK-BOX — equals, hashCode, toString
    // =====================================================================

    /** UTC-A15: stesso codice, altri dati diversi -> uguali e stesso hashCode. */
    @Test
    public void testEqualsStessoCodice() {
        Aula altra = new Aula("a1", "Altro nome", "Altro edificio", 3, 10);
        assertTrue(aula.equals(altra));
        assertEquals(aula.hashCode(), altra.hashCode());
    }

    /** UTC-A16: codici diversi -> non uguali. */
    @Test
    public void testEqualsCodiceDiverso() {
        assertFalse(aula.equals(new Aula("A2", "Aula Magna", "Edificio E", 0, 200)));
    }

    /** UTC-A17: confronto con null e con un oggetto di altro tipo -> false. */
    @Test
    public void testEqualsNullEAltroTipo() {
        assertFalse(aula.equals(null));
        assertFalse(aula.equals("A1"));
    }

    /** UTC-A18: testo mostrato in ComboBox e messaggi. */
    @Test
    public void testToString() {
        assertEquals("A1 - Aula Magna", aula.toString());
    }

    // =====================================================================
    // WHITE-BOX — percorsi che i casi black-box non distinguono
    // =====================================================================

    /**
     * UTC-A19 (percorso di aggiorna con eccezione su "nome"): nome non valido
     * -> eccezione prima di qualunque assegnazione.
     */
    @Test
    public void testAggiornaNomeNonValidoLasciaAulaInvariata() {
        assertThrows(IllegalArgumentException.class, () -> aula.aggiorna("", "Edificio F", 1, 50));
        assertCampi(aula, "A1", "Aula Magna", "Edificio E", 0, 200);
    }

    /**
     * UTC-A20 (percorso di aggiorna con eccezione su "edificio"): il nome è
     * valido ed è già stato validato, ma non deve essere assegnato perché
     * l'edificio fallisce dopo. Verifica che le assegnazioni avvengano solo
     * dopo tutte le validazioni.
     */
    @Test
    public void testAggiornaEdificioNonValidoNonCambiaIlNome() {
        assertThrows(IllegalArgumentException.class, () -> aula.aggiorna("Nome Valido", null, 1, 50));
        assertCampi(aula, "A1", "Aula Magna", "Edificio E", 0, 200);
    }

    /**
     * UTC-A21: ogni punto del codice che lancia l'eccezione indica il campo
     * errato nel messaggio (IU3.1, NF8): Codice (formato), Nome, Edificio,
     * Capienza.
     */
    @Test
    public void testMessaggiIndicanoIlCampo() {
        IllegalArgumentException e;
        e = assertThrows(IllegalArgumentException.class, () -> new Aula("A-1", "Aula", "Ed", 0, 10));
        assertTrue(e.getMessage().toLowerCase().contains("codice"));
        e = assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "", "Ed", 0, 10));
        assertTrue(e.getMessage().toLowerCase().contains("nome"));
        e = assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula", "", 0, 10));
        assertTrue(e.getMessage().toLowerCase().contains("edificio"));
        e = assertThrows(IllegalArgumentException.class, () -> new Aula("A1", "Aula", "Ed", 0, 0));
        assertTrue(e.getMessage().toLowerCase().contains("capienza"));
    }

    /** UTC-A22 (ramo "obj è un'Aula" di equals, caso limite): un oggetto è uguale a sé stesso. */
    @Test
    public void testEqualsRiflessivo() {
        assertTrue(aula.equals(aula));
    }
}