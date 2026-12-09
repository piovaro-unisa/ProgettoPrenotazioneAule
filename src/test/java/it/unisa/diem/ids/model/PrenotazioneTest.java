
package it.unisa.diem.ids.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;


public class PrenotazioneTest {
    
    private Aula aula;
    private Aula altraAula;
    private Docente docente;
    private Docente altroDocente;  
    private Prenotazione prenotazione;

    private static final LocalDate DATA = LocalDate.of(2026, 12, 15);
    private static final LocalTime INIZIO = LocalTime.of(9, 0);
    private static final LocalTime FINE = LocalTime.of(11, 0);

    @Before
    public void setUp() {
        aula = new Aula("A1", "Aula Magna", "E", 0, 100);
        altraAula = new Aula("A2", "Aula 2", "E", 1, 50);

        docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        altroDocente = new Docente("luca.verdi@unisa.it", "Luca", "Verdi");

        prenotazione = new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE,
                "Analisi 1", DATA, INIZIO, FINE,
                Prenotazione.NESSUNA_SERIE);
    }

    

    @Test
    public void testCostruttoreInizializzaCorrettamenteICampi() {
        assertSame(aula, prenotazione.getAula());
        assertSame(docente, prenotazione.getDocente());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipo());
        assertEquals("Analisi 1", prenotazione.getDenominazione());
        assertEquals(DATA, prenotazione.getData());
        assertEquals(INIZIO, prenotazione.getOraInizio());
        assertEquals(FINE, prenotazione.getOraFine());
        assertEquals(Prenotazione.NESSUNA_SERIE,
                prenotazione.getIdSerie());
    }

    @Test
    public void testGetInizioCombinaDataEOra() {
        assertEquals(LocalDateTime.of(DATA, INIZIO),
                prenotazione.getInizio());
    }

    

    @Test
    public void testCostruttoreRifiutaDenominazioneNulla() {
        assertThrows(IllegalArgumentException.class,
                () -> creaConDenominazione(null));
    }

    @Test
    public void testCostruttoreRifiutaDenominazioneVuota() {
        assertThrows(IllegalArgumentException.class,
                () -> creaConDenominazione(""));
    }

    @Test
    public void testCostruttoreRifiutaDenominazioneDiSoliSpazi() {
        assertThrows(IllegalArgumentException.class,
                () -> creaConDenominazione("   "));
    }

    @Test
    public void testCostruttoreRifiutaSeparatoreNellaDenominazione() {
        assertThrows(IllegalArgumentException.class,
                () -> creaConDenominazione("Analisi|1"));
    }

    

    @Test
    public void testCostruttoreRifiutaOraFinePrecedente() {
        IllegalArgumentException eccezione =
                assertThrows(IllegalArgumentException.class,
                        () -> creaPrenotazione(
                                aula, docente, DATA,
                                INIZIO, INIZIO.minusMinutes(1), 0));

        assertEquals(
                "Ora di fine non valida: deve essere successiva all'ora di inizio",
                eccezione.getMessage());
    }

    @Test
    public void testCostruttoreRifiutaOrariUguali() {
        assertThrows(IllegalArgumentException.class,
                () -> creaPrenotazione(
                        aula, docente, DATA, INIZIO, INIZIO, 0));
    }

    @Test
    public void testCostruttoreAccettaIntervalloDiUnMinuto() {
        Prenotazione nuova = creaPrenotazione(
                aula, docente, DATA,
                INIZIO, INIZIO.plusMinutes(1), 0);

        assertEquals(INIZIO, nuova.getOraInizio());
        assertEquals(INIZIO.plusMinutes(1), nuova.getOraFine());
    }

    

    @Test
    public void testCostruttoreRifiutaIdSerieNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> creaPrenotazione(
                        aula, docente, DATA, INIZIO, FINE, -1));
    }

    @Test
    public void testPrenotazioneSingolaNonRicorrente() {
        assertEquals(0, Prenotazione.NESSUNA_SERIE);
        assertEquals(0, prenotazione.getIdSerie());
        assertFalse(prenotazione.isRicorrente());
    }

    @Test
    public void testPrenotazioneRicorrenteConIdSeriePositivo() {
        Prenotazione ricorrente = creaPrenotazione(
                aula, docente, DATA, INIZIO, FINE, 1);

        assertEquals(1, ricorrente.getIdSerie());
        assertTrue(ricorrente.isRicorrente());
    }

    

    @Test
    public void testSiSovrapponeConIntervalloIdentico() {
        assertTrue(prenotazione.siSovrappone(
                DATA, INIZIO, FINE));
    }

    @Test
    public void testSiSovrapponeParzialmenteDaSinistra() {
        assertTrue(prenotazione.siSovrappone(
                DATA, LocalTime.of(8, 0), LocalTime.of(10, 0)));
    }

    @Test
    public void testSiSovrapponeParzialmenteDaDestra() {
        assertTrue(prenotazione.siSovrappone(
                DATA, LocalTime.of(10, 0), LocalTime.of(12, 0)));
    }

    @Test
    public void testSiSovrapponeConIntervalloContenuto() {
        assertTrue(prenotazione.siSovrappone(
                DATA, LocalTime.of(9, 30), LocalTime.of(10, 30)));
    }

    @Test
    public void testSiSovrapponeConIntervalloCheLaContiene() {
        assertTrue(prenotazione.siSovrappone(
                DATA, LocalTime.of(8, 0), LocalTime.of(12, 0)));
    }

    @Test
    public void testSiSovrapponePerUnMinutoPrima() {
        assertTrue(prenotazione.siSovrappone(
                DATA, LocalTime.of(8, 0), INIZIO.plusMinutes(1)));
    }

    @Test
    public void testSiSovrapponePerUnMinutoDopo() {
        assertTrue(prenotazione.siSovrappone(
                DATA, FINE.minusMinutes(1), LocalTime.of(12, 0)));
    }

    @Test
    public void testNonSiSovrapponeConIntervalloAdiacentePrima() {
        assertFalse(prenotazione.siSovrappone(
                DATA, LocalTime.of(7, 0), INIZIO));
    }

    @Test
    public void testNonSiSovrapponeConIntervalloAdiacenteDopo() {
        assertFalse(prenotazione.siSovrappone(
                DATA, FINE, LocalTime.of(13, 0)));
    }

    @Test
    public void testNonSiSovrapponeConIntervalloPrecedente() {
        assertFalse(prenotazione.siSovrappone(
                DATA, LocalTime.of(7, 0), LocalTime.of(8, 0)));
    }

    @Test
    public void testNonSiSovrapponeConIntervalloSuccessivo() {
        assertFalse(prenotazione.siSovrappone(
                DATA, LocalTime.of(12, 0), LocalTime.of(13, 0)));
    }

    @Test
    public void testNonSiSovrapponeInUnaDataDiversa() {
        assertFalse(prenotazione.siSovrappone(
                DATA.plusDays(1), INIZIO, FINE));
    }

    

    @Test
    public void testConflittoConStessaAulaEDocenteDiverso() {
        Prenotazione altra = creaPrenotazione(
                aula, altroDocente, DATA,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 0);

        assertTrue(prenotazione.isInConflittoCon(altra));
        assertTrue(altra.isInConflittoCon(prenotazione));
    }

    @Test
    public void testConflittoConStessoDocenteEAulaDiversa() {
        Prenotazione altra = creaPrenotazione(
                altraAula, docente, DATA,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 0);

        assertTrue(prenotazione.isInConflittoCon(altra));
        assertTrue(altra.isInConflittoCon(prenotazione));
    }

    @Test
    public void testConflittoConStessaAulaEStessoDocente() {
        Prenotazione altra = creaPrenotazione(
                aula, docente, DATA, INIZIO, FINE, 0);

        assertTrue(prenotazione.isInConflittoCon(altra));
    }

    @Test
    public void testNessunConflittoConAulaEDocenteDiversi() {
        Prenotazione altra = creaPrenotazione(
                altraAula, altroDocente, DATA, INIZIO, FINE, 0);

        assertFalse(prenotazione.isInConflittoCon(altra));
    }

    @Test
    public void testNessunConflittoConOrariAdiacenti() {
        Prenotazione altra = creaPrenotazione(
                aula, docente, DATA,
                FINE, LocalTime.of(13, 0), 0);

        assertFalse(prenotazione.isInConflittoCon(altra));
        assertFalse(altra.isInConflittoCon(prenotazione));
    }

    @Test
    public void testNessunConflittoConDataDiversa() {
        Prenotazione altra = creaPrenotazione(
                aula, docente, DATA.plusDays(1),
                INIZIO, FINE, 0);

        assertFalse(prenotazione.isInConflittoCon(altra));
    }

    @Test
    public void testConflittoConDocenteEquivalentePerEmail() {
        Docente stessoDocente = new Docente(
                "mario.rossi@unisa.it", "Luca", "Verdi");

        Prenotazione altra = creaPrenotazione(
                altraAula, stessoDocente, DATA, INIZIO, FINE, 0);

        assertTrue(prenotazione.isInConflittoCon(altra));
    }

    @Test
    public void testConflittoConAulaEquivalentePerCodice() {
        Aula stessaAula = new Aula(
                "A1", "Aula Magna", "E", 0, 100);

        Prenotazione altra = creaPrenotazione(
                stessaAula, altroDocente, DATA,
                INIZIO, FINE, 0);

        assertTrue(prenotazione.isInConflittoCon(altra));
    }

    // Ordinamento cronologico - FI3.10

    @Test
    public void testCompareToDistinguePrimaLaData() {
        Prenotazione successiva = creaPrenotazione(
                aula, docente, DATA.plusDays(1),
                LocalTime.of(8, 0), LocalTime.of(10, 0), 0);

        assertTrue(prenotazione.compareTo(successiva) < 0);
        assertTrue(successiva.compareTo(prenotazione) > 0);
    }

    @Test
    public void testCompareToDistingueOraAParitaDiData() {
        Prenotazione successiva = creaPrenotazione(
                aula, docente, DATA,
                LocalTime.of(10, 0), LocalTime.of(12, 0), 0);

        assertTrue(prenotazione.compareTo(successiva) < 0);
        assertTrue(successiva.compareTo(prenotazione) > 0);
    }

    @Test
    public void testCompareToRestituisceZeroPerStessoInizio() {
        Prenotazione altra = creaPrenotazione(
                altraAula, altroDocente, DATA,
                INIZIO, LocalTime.of(12, 0), 1);

        assertEquals(0, prenotazione.compareTo(altra));
    }

    

    @Test
    public void testToStringMostraDatiDellaPrenotazione() {
        assertEquals(
                "2026-12-15 09:00-11:00, "
                + aula.toString() + ", "
                + docente.toString()
                + " (" + TipoAttivita.LEZIONE + ": Analisi 1)",
                prenotazione.toString());
    }

    

    private Prenotazione creaPrenotazione(
            Aula aula, Docente docente, LocalDate data,
            LocalTime inizio, LocalTime fine, int idSerie) {

        return new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE,
                "Analisi 1", data, inizio, fine, idSerie);
    }

    private Prenotazione creaConDenominazione(String denominazione) {
        return new Prenotazione(
                aula, docente, TipoAttivita.LEZIONE,
                denominazione, DATA, INIZIO, FINE,
                Prenotazione.NESSUNA_SERIE);
    }
}
