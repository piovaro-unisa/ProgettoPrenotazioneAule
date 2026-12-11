/**
 * @file ElencoPrenotazioniTest.java
 * @brief Unit test della classe ElencoPrenotazioni (FI3.1–FI3.15, NF7, NF10).
 * @author RaffaeleTucci
 */
package it.unisa.diem.ids.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * @brief Test black-box e white-box della classe ElencoPrenotazioni (JUnit 4).
 *
 * Usa un Clock.fixed per rendere ripetibili i controlli sulle date passate e
 * sulle occorrenze già iniziate (NF10).
 * Black-box: casi scelti dai contratti Doxygen e dai requisiti FI3 (inserimento
 * singolo e ricorrente, conflitti, disponibilità aule, filtri, cancellazioni,
 * caricamento da archivio).
 * White-box: copertura dei rami interni su prossimoIdSerie, limiti di
 * Integer.MAX_VALUE e protezione da overflow vicino a LocalDate.MAX.
 */
public class ElencoPrenotazioniTest {

    private static final ZoneId ZONA = ZoneId.of("Europe/Rome");
    private static final LocalDate OGGI = LocalDate.of(2026, 12, 15);
    private static final LocalTime ORA_CORRENTE = LocalTime.of(10, 0);
    private static final LocalTime INIZIO = LocalTime.of(9, 0);
    private static final LocalTime FINE = LocalTime.of(11, 0);

    private ElencoPrenotazioni elenco;
    private Aula aula1;
    private Aula aula2;
    private Docente docente1;
    private Docente docente2;

    @Before
    public void setUp() {
        Clock orologio = Clock.fixed(
                LocalDateTime.of(OGGI, ORA_CORRENTE).atZone(ZONA).toInstant(),
                ZONA);
        elenco = new ElencoPrenotazioni(orologio);
        aula1 = new Aula("A1", "Aula Magna", "Edificio E", 0, 100);
        aula2 = new Aula("A2", "Laboratorio", "Edificio F", 1, 50);
        docente1 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        docente2 = new Docente("luca.verdi@unisa.it", "Luca", "Verdi");
    }

    // =====================================================================
    // BLACK-BOX — Costruttore e getTutte
    // =====================================================================

    /** UTC-EP1: elenco appena creato è vuoto. */
    @Test
    public void testCostruttoreInizializzaElencoVuoto() {
        assertTrue(elenco.getTutte().isEmpty());
    }

    /** UTC-EP2: getTutte ordina per data e ora di inizio e restituisce una nuova lista. */
    @Test
    public void testGetTutteOrdinaCronologicamenteERestituisceCopia() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Terza",
                OGGI.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Seconda",
                OGGI, LocalTime.of(15, 0), LocalTime.of(17, 0));
        elenco.inserisciSingola(aula2, docente2, TipoAttivita.LEZIONE, "Prima",
                OGGI, LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Prenotazione> tutte = elenco.getTutte();
        assertEquals(3, tutte.size());
        assertEquals("Prima", tutte.get(0).getDenominazione());
        assertEquals("Seconda", tutte.get(1).getDenominazione());
        assertEquals("Terza", tutte.get(2).getDenominazione());

        tutte.clear();
        assertEquals(3, elenco.getTutte().size());
    }

    // =====================================================================
    // BLACK-BOX — inserisciSingola
    // =====================================================================

    /** UTC-EP3: inserimento singolo valido oggi (valore limite) e in data futura. */
    @Test
    public void testInserisciSingolaValidaOggiEFutura() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE);
        elenco.inserisciSingola(aula2, docente2, TipoAttivita.ESAME, "Fisica",
                OGGI.plusDays(2), INIZIO, FINE);

        List<Prenotazione> tutte = elenco.getTutte();
        assertEquals(2, tutte.size());
        assertFalse(tutte.get(0).isRicorrente());
        assertEquals(Prenotazione.NESSUNA_SERIE, tutte.get(0).getIdSerie());
        assertEquals(OGGI, tutte.get(0).getData());
        assertEquals(OGGI.plusDays(2), tutte.get(1).getData());
    }

    /** UTC-EP4: data precedente a oggi (ieri) -> IllegalArgumentException, elenco invariato. */
    @Test
    public void testInserisciSingolaRifiutaDataPassata() {
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI.minusDays(1), INIZIO, FINE));
        assertTrue(elenco.getTutte().isEmpty());
    }

    /** UTC-EP5: campi non validi (ora fine <= inizio o denominazione vuota) -> IllegalArgumentException. */
    @Test
    public void testInserisciSingolaRifiutaCampiNonValidi() {
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI, FINE, INIZIO));
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "  ",
                        OGGI, INIZIO, FINE));
        assertTrue(elenco.getTutte().isEmpty());
    }

    /** UTC-EP6: conflitto sulla stessa aula con docente diverso -> ConflittoException. */
    @Test
    public void testInserisciSingolaRifiutaConflittoStessaAula() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE);
        Prenotazione esistente = elenco.getTutte().get(0);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> elenco.inserisciSingola(aula1, docente2, TipoAttivita.SEMINARIO, "Reti",
                        OGGI, LocalTime.of(10, 0), LocalTime.of(12, 0)));

        assertEquals(Collections.singletonList(esistente), e.getConflitti());
        assertEquals(1, elenco.getTutte().size());
    }

    /** UTC-EP7: conflitto sullo stesso docente in aula diversa -> ConflittoException. */
    @Test
    public void testInserisciSingolaRifiutaConflittoStessoDocente() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE);
        Prenotazione esistente = elenco.getTutte().get(0);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> elenco.inserisciSingola(aula2, docente1, TipoAttivita.ESAME, "Fisica",
                        OGGI, LocalTime.of(8, 0), LocalTime.of(10, 0)));

        assertEquals(Collections.singletonList(esistente), e.getConflitti());
        assertEquals(1, elenco.getTutte().size());
    }

    /** UTC-EP8: conflitto simultaneo su aula e docente con due prenotazioni distinte. */
    @Test
    public void testInserisciSingolaRaccoglieConflittiMultipli() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE);
        elenco.inserisciSingola(aula2, docente2, TipoAttivita.LEZIONE, "Fisica",
                OGGI, INIZIO, FINE);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> elenco.inserisciSingola(aula1, docente2, TipoAttivita.ALTRO, "Riunione",
                        OGGI, LocalTime.of(9, 30), LocalTime.of(10, 30)));

        assertEquals(2, e.getConflitti().size());
        assertEquals(2, elenco.getTutte().size());
    }

    /** UTC-EP9: fasce orarie adiacenti (9:00-11:00 e 11:00-13:00) non sono in conflitto. */
    @Test
    public void testInserisciSingolaAccettaIntervalliAdiacenti() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE);
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi II",
                OGGI, FINE, LocalTime.of(13, 0));

        assertEquals(2, elenco.getTutte().size());
    }

    // =====================================================================
    // BLACK-BOX — inserisciRicorrente
    // =====================================================================

    /** UTC-EP10: serie al valore limite di 7 giorni -> 2 occorrenze con idSerie = 1. */
    @Test
    public void testInserisciRicorrenteValidaAlConfine7Giorni() throws ConflittoException {
        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE, OGGI.plusDays(ElencoPrenotazioni.GIORNI_MINIMI_SERIE));

        List<Prenotazione> tutte = elenco.getTutte();
        assertEquals(2, tutte.size());
        assertEquals(OGGI, tutte.get(0).getData());
        assertEquals(OGGI.plusWeeks(1), tutte.get(1).getData());
        assertTrue(tutte.get(0).isRicorrente());
        assertEquals(1, tutte.get(0).getIdSerie());
        assertEquals(1, tutte.get(1).getIdSerie());
    }

    /** UTC-EP11: serie multi-settimana con termine intermedio e incremento di idSerie. */
    @Test
    public void testInserisciRicorrentePiuSettimaneEIdSerieIncrementato() throws ConflittoException {
        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE, OGGI.plusDays(17));
        elenco.inserisciRicorrente(aula2, docente2, TipoAttivita.SEMINARIO, "Reti",
                OGGI.plusDays(1), INIZIO, FINE, OGGI.plusDays(8));

        List<Prenotazione> serie1 = elenco.filtraPerAula(aula1);
        List<Prenotazione> serie2 = elenco.filtraPerAula(aula2);

        assertEquals(3, serie1.size());
        assertEquals(OGGI, serie1.get(0).getData());
        assertEquals(OGGI.plusWeeks(1), serie1.get(1).getData());
        assertEquals(OGGI.plusWeeks(2), serie1.get(2).getData());
        assertEquals(1, serie1.get(0).getIdSerie());

        assertEquals(2, serie2.size());
        assertEquals(2, serie2.get(0).getIdSerie());
        assertEquals(2, serie2.get(1).getIdSerie());
    }

    /** UTC-EP12: prima data passata -> IllegalArgumentException. */
    @Test
    public void testInserisciRicorrenteRifiutaDataPassata() {
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI.minusDays(1), INIZIO, FINE, OGGI.plusDays(10)));
        assertTrue(elenco.getTutte().isEmpty());
    }

    /** UTC-EP13: dataTermine a 6 giorni (sotto il minimo di 7) -> IllegalArgumentException. */
    @Test
    public void testInserisciRicorrenteRifiutaDataTermineTroppoVicina() {
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI, INIZIO, FINE, OGGI.plusDays(6)));
        assertTrue(elenco.getTutte().isEmpty());
    }

    /** UTC-EP14: un solo conflitto su una settimana rifiuta l'intera serie (tutto o niente). */
    @Test
    public void testInserisciRicorrenteRifiutaTuttaLaSerieSeConflittoSuUnaOccorrenza()
            throws ConflittoException {
        elenco.inserisciSingola(aula1, docente2, TipoAttivita.ESAME, "Esame",
                OGGI.plusWeeks(1), LocalTime.of(10, 0), LocalTime.of(12, 0));
        Prenotazione esistente = elenco.getTutte().get(0);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI, INIZIO, FINE, OGGI.plusWeeks(2)));

        assertEquals(Collections.singletonList(esistente), e.getConflitti());
        assertEquals(1, elenco.getTutte().size());
    }

    /** UTC-EP15: conflitti su più settimane della serie vengono raccolti tutti. */
    @Test
    public void testInserisciRicorrenteRaccoglieConflittiDiPiuOccorrenze() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente2, TipoAttivita.ESAME, "Esame 1",
                OGGI, INIZIO, FINE);
        elenco.inserisciSingola(aula2, docente1, TipoAttivita.ESAME, "Esame 2",
                OGGI.plusWeeks(2), INIZIO, FINE);

        ConflittoException e = assertThrows(ConflittoException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI, INIZIO, FINE, OGGI.plusWeeks(2)));

        assertEquals(2, e.getConflitti().size());
        assertEquals(2, elenco.getTutte().size());
    }

    // =====================================================================
    // BLACK-BOX — trovaConflitti, isAulaLibera, isIniziata
    // =====================================================================

    /** UTC-EP16: trovaConflitti restituisce lista vuota senza sovrapposizioni o l'elenco ordinato. */
    @Test
    public void testTrovaConflitti() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Mattina 2",
                OGGI, LocalTime.of(10, 0), LocalTime.of(11, 0));
        elenco.inserisciSingola(aula2, docente2, TipoAttivita.LEZIONE, "Mattina 1",
                OGGI, LocalTime.of(9, 0), LocalTime.of(10, 0));

        Prenotazione libera = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Libera",
                OGGI, LocalTime.of(11, 0), LocalTime.of(12, 0), Prenotazione.NESSUNA_SERIE);
        assertTrue(elenco.trovaConflitti(libera).isEmpty());

        Prenotazione sovrapposta = new Prenotazione(aula1, docente2, TipoAttivita.LEZIONE, "Sovrapposta",
                OGGI, LocalTime.of(9, 30), LocalTime.of(10, 30), Prenotazione.NESSUNA_SERIE);
        List<Prenotazione> conflitti = elenco.trovaConflitti(sovrapposta);
        assertEquals(2, conflitti.size());
        assertEquals("Mattina 1", conflitti.get(0).getDenominazione());
        assertEquals("Mattina 2", conflitti.get(1).getDenominazione());
    }

    /** UTC-EP17: isAulaLibera su intervalli sovrapposti, adiacenti, altro giorno e altra aula. */
    @Test
    public void testIsAulaLibera() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE);

        assertFalse(elenco.isAulaLibera(aula1, OGGI, INIZIO, FINE));
        assertFalse(elenco.isAulaLibera(aula1, OGGI, LocalTime.of(8, 0), LocalTime.of(10, 0)));
        assertFalse(elenco.isAulaLibera(aula1, OGGI, LocalTime.of(10, 0), LocalTime.of(12, 0)));

        assertTrue(elenco.isAulaLibera(aula1, OGGI, LocalTime.of(8, 0), INIZIO));
        assertTrue(elenco.isAulaLibera(aula1, OGGI, FINE, LocalTime.of(13, 0)));
        assertTrue(elenco.isAulaLibera(aula1, OGGI.plusDays(1), INIZIO, FINE));
        assertTrue(elenco.isAulaLibera(aula2, OGGI, INIZIO, FINE));
    }

    /** UTC-EP18: isIniziata ai valori limite rispetto all'orologio fissato (2026-12-15 10:00). */
    @Test
    public void testIsIniziataValoriLimite() {
        Prenotazione passata = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Passata",
                OGGI, ORA_CORRENTE.minusMinutes(1), LocalTime.of(11, 0), Prenotazione.NESSUNA_SERIE);
        Prenotazione esatta = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Esatta",
                OGGI, ORA_CORRENTE, LocalTime.of(11, 0), Prenotazione.NESSUNA_SERIE);
        Prenotazione futuraOggi = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Futura oggi",
                OGGI, ORA_CORRENTE.plusMinutes(1), LocalTime.of(12, 0), Prenotazione.NESSUNA_SERIE);
        Prenotazione domani = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Domani",
                OGGI.plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 0), Prenotazione.NESSUNA_SERIE);

        assertTrue(elenco.isIniziata(passata));
        assertTrue(elenco.isIniziata(esatta));
        assertFalse(elenco.isIniziata(futuraOggi));
        assertFalse(elenco.isIniziata(domani));
    }

    // =====================================================================
    // BLACK-BOX — rimuovi, contaOccorrenzeFuture, rimuoviOccorrenzeFuture
    // =====================================================================

    /** UTC-EP19: rimuovi cancella una singola occorrenza lasciando invariate le altre della serie. */
    @Test
    public void testRimuoviSingolaOccorrenzaDiUnaSerie() throws ConflittoException {
        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(2));

        List<Prenotazione> tutte = elenco.getTutte();
        elenco.rimuovi(tutte.get(1));

        List<Prenotazione> rimaste = elenco.getTutte();
        assertEquals(2, rimaste.size());
        assertEquals(OGGI, rimaste.get(0).getData());
        assertEquals(OGGI.plusWeeks(2), rimaste.get(1).getData());
    }

    /** UTC-EP20: contaOccorrenzeFuture conta solo la serie selezionata da quella occorrenza in poi. */
    @Test
    public void testContaOccorrenzeFuture() throws ConflittoException {
        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(2));
        elenco.inserisciRicorrente(aula2, docente2, TipoAttivita.SEMINARIO, "Reti",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(2));

        List<Prenotazione> serie1 = elenco.filtraPerAula(aula1);
        assertEquals(3, elenco.contaOccorrenzeFuture(serie1.get(0)));
        assertEquals(2, elenco.contaOccorrenzeFuture(serie1.get(1)));
        assertEquals(1, elenco.contaOccorrenzeFuture(serie1.get(2)));
    }

    /** UTC-EP21: rimuoviOccorrenzeFuture rimuove dalla scelta in poi preservando precedenti e altre serie. */
    @Test
    public void testRimuoviOccorrenzeFuture() throws ConflittoException {
        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(2));
        elenco.inserisciRicorrente(aula2, docente2, TipoAttivita.SEMINARIO, "Reti",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(1));

        List<Prenotazione> serie1 = elenco.filtraPerAula(aula1);
        int rimosse = elenco.rimuoviOccorrenzeFuture(serie1.get(1));

        assertEquals(2, rimosse);
        assertEquals(Collections.singletonList(serie1.get(0)), elenco.filtraPerAula(aula1));
        assertEquals(2, elenco.filtraPerAula(aula2).size());
    }

    // =====================================================================
    // BLACK-BOX — filtraPer* e rimuoviPer*
    // =====================================================================

    /** UTC-EP22: filtraPerAula e filtraPerDocente restituiscono liste ordinate o vuote. */
    @Test
    public void testFiltraPerAulaEDocente() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "Seconda",
                OGGI.plusDays(1), INIZIO, FINE);
        elenco.inserisciSingola(aula1, docente2, TipoAttivita.LEZIONE, "Prima",
                OGGI, INIZIO, FINE);
        elenco.inserisciSingola(aula2, docente1, TipoAttivita.ESAME, "Esame",
                OGGI, INIZIO, FINE);

        List<Prenotazione> perAula1 = elenco.filtraPerAula(aula1);
        assertEquals(2, perAula1.size());
        assertEquals("Prima", perAula1.get(0).getDenominazione());
        assertEquals("Seconda", perAula1.get(1).getDenominazione());

        List<Prenotazione> perDocente1 = elenco.filtraPerDocente(docente1);
        assertEquals(2, perDocente1.size());
        assertEquals("Esame", perDocente1.get(0).getDenominazione());
        assertEquals("Seconda", perDocente1.get(1).getDenominazione());

        Aula aulaAssente = new Aula("A9", "Vuota", "Edificio G", 0, 20);
        Docente docenteAssente = new Docente("sara.neri@unisa.it", "Sara", "Neri");
        assertTrue(elenco.filtraPerAula(aulaAssente).isEmpty());
        assertTrue(elenco.filtraPerDocente(docenteAssente).isEmpty());
    }

    /** UTC-EP23: rimuoviPerAula e rimuoviPerDocente rimuovono solo le voci coinvolte e restituiscono il conteggio. */
    @Test
    public void testRimuoviPerAulaEDocente() throws ConflittoException {
        elenco.inserisciSingola(aula1, docente1, TipoAttivita.LEZIONE, "A1-D1",
                OGGI, INIZIO, FINE);
        elenco.inserisciSingola(aula1, docente2, TipoAttivita.LEZIONE, "A1-D2",
                OGGI.plusDays(1), INIZIO, FINE);
        elenco.inserisciSingola(aula2, docente2, TipoAttivita.LEZIONE, "A2-D2",
                OGGI, INIZIO, FINE);

        assertEquals(2, elenco.rimuoviPerAula(aula1));
        assertEquals(0, elenco.rimuoviPerAula(aula1));
        assertEquals(1, elenco.getTutte().size());

        assertEquals(0, elenco.rimuoviPerDocente(docente1));
        assertEquals(1, elenco.rimuoviPerDocente(docente2));
        assertTrue(elenco.getTutte().isEmpty());
    }

    // =====================================================================
    // BLACK-BOX — aggiungiDaArchivio
    // =====================================================================

    /** UTC-EP24: aggiungiDaArchivio accetta date passate e aggiorna prossimoIdSerie. */
    @Test
    public void testAggiungiDaArchivioAccettaDataPassataEAggiornaIdSerie() throws ConflittoException {
        Prenotazione passata = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Storica",
                OGGI.minusDays(10), INIZIO, FINE, 5);
        elenco.aggiungiDaArchivio(passata);

        assertEquals(Collections.singletonList(passata), elenco.getTutte());

        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Nuova serie",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(1));
        List<Prenotazione> tutte = elenco.getTutte();
        assertEquals(3, tutte.size());
        assertEquals(6, tutte.get(1).getIdSerie());
        assertEquals(6, tutte.get(2).getIdSerie());
    }

    /** UTC-EP25: aggiungiDaArchivio rifiuta una prenotazione in conflitto (archivio corrotto). */
    @Test
    public void testAggiungiDaArchivioRifiutaConflitto() {
        Prenotazione prima = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Prima",
                OGGI.minusDays(5), INIZIO, FINE, Prenotazione.NESSUNA_SERIE);
        Prenotazione conflitto = new Prenotazione(aula1, docente2, TipoAttivita.ESAME, "Conflitto",
                OGGI.minusDays(5), LocalTime.of(10, 0), LocalTime.of(12, 0), Prenotazione.NESSUNA_SERIE);

        elenco.aggiungiDaArchivio(prima);
        assertThrows(IllegalArgumentException.class, () -> elenco.aggiungiDaArchivio(conflitto));
        assertEquals(1, elenco.getTutte().size());
    }

    /** UTC-EP26: aggiungiDaArchivio rifiuta idSerie == Integer.MAX_VALUE. */
    @Test
    public void testAggiungiDaArchivioRifiutaIdSerieMassimo() {
        Prenotazione limite = new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Limite",
                OGGI.minusDays(1), INIZIO, FINE, Integer.MAX_VALUE);

        assertThrows(IllegalArgumentException.class, () -> elenco.aggiungiDaArchivio(limite));
        assertTrue(elenco.getTutte().isEmpty());
    }

    // =====================================================================
    // WHITE-BOX — rami interni su idSerie e generaOccorrenze
    // =====================================================================

    /**
     * UTC-EP27 (ramo false di idSerie >= prossimoIdSerie in aggiungiDaArchivio):
     * caricare prima una serie con id alto e poi una con id basso non abbassa
     * prossimoIdSerie.
     */
    @Test
    public void testAggiungiDaArchivioIdMinoreNonAbbassaProssimoIdSerie() throws ConflittoException {
        elenco.aggiungiDaArchivio(new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Serie 5",
                OGGI.minusDays(10), INIZIO, FINE, 5));
        elenco.aggiungiDaArchivio(new Prenotazione(aula2, docente2, TipoAttivita.LEZIONE, "Serie 2",
                OGGI.minusDays(9), INIZIO, FINE, 2));

        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Nuova",
                OGGI, INIZIO, FINE, OGGI.plusWeeks(1));
        List<Prenotazione> nuove = elenco.filtraPerAula(aula1);
        assertEquals(6, nuove.get(nuove.size() - 1).getIdSerie());
    }

    /**
     * UTC-EP28 (ramo prossimoIdSerie == Integer.MAX_VALUE in inserisciRicorrente):
     * dopo aver caricato idSerie = Integer.MAX_VALUE - 1, gli identificativi
     * risultano esauriti e inserisciRicorrente lancia IllegalStateException.
     */
    @Test
    public void testInserisciRicorrenteConIdSerieEsauritiLanciaIllegalStateException() {
        elenco.aggiungiDaArchivio(new Prenotazione(aula1, docente1, TipoAttivita.LEZIONE, "Quasi massimo",
                OGGI.minusDays(1), INIZIO, FINE, Integer.MAX_VALUE - 1));

        assertThrows(IllegalStateException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Impossibile",
                        OGGI, INIZIO, FINE, OGGI.plusWeeks(1)));
        assertEquals(1, elenco.getTutte().size());
    }

    /**
     * UTC-EP29 (generaOccorrenze con campi invalidi): superati i controlli su
     * date e idSerie, la validazione di Prenotazione dentro generaOccorrenze
     * lancia IllegalArgumentException senza modificare l'elenco.
     */
    @Test
    public void testInserisciRicorrenteRifiutaCampiNonValidiInGeneraOccorrenze() {
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "",
                        OGGI, INIZIO, FINE, OGGI.plusWeeks(1)));
        assertThrows(IllegalArgumentException.class,
                () -> elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Analisi I",
                        OGGI, FINE, INIZIO, OGGI.plusWeeks(1)));
        assertTrue(elenco.getTutte().isEmpty());
    }

    /**
     * UTC-EP30 (guardia anti-overflow in generaOccorrenze): con dataTermine pari
     * a LocalDate.MAX, il ciclo si interrompe prima di plusWeeks(1) generando
     * regolarmente le 2 occorrenze senza DateTimeException.
     */
    @Test
    public void testInserisciRicorrenteVicinoALocalDateMaxNonVaInOverflow() throws ConflittoException {
        LocalDate inizioLimite = LocalDate.MAX.minusDays(ElencoPrenotazioni.GIORNI_MINIMI_SERIE);
        elenco.inserisciRicorrente(aula1, docente1, TipoAttivita.LEZIONE, "Estrema",
                inizioLimite, INIZIO, FINE, LocalDate.MAX);

        List<Prenotazione> tutte = elenco.getTutte();
        assertEquals(2, tutte.size());
        assertEquals(Arrays.asList(inizioLimite, LocalDate.MAX),
                Arrays.asList(tutte.get(0).getData(), tutte.get(1).getData()));
    }
}
