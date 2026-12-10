
package it.unisa.diem.ids.model;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ArchivioTest {
        private Archivio archivio;
    private Aula aula1;
    private Aula aula2;
    private Aula aula3;
    private Docente marioRossi;
    private Docente lucaBianchi;
    private LocalDate data;
    private LocalTime inizio;
    private LocalTime fine;

    @Before
    public void setUp() {
        Clock orologio = Clock.fixed(
                Instant.parse("2026-12-10T08:00:00Z"),
                ZoneId.of("Europe/Rome"));

        archivio = new Archivio(orologio);

        aula1 = new Aula("A1", "Aula 1", "Edificio A", 1, 50);
        aula2 = new Aula("A2", "Aula 2", "Edificio A", 1, 49);
        aula3 = new Aula("A3", "Aula 3", "Edificio A", 1, 51);

        marioRossi = new Docente("a@unisa.it", "Mario", "Rossi");
        lucaBianchi = new Docente("m@unisa.it", "Luca", "Bianchi");

        data = LocalDate.of(2026, 12, 15);
        inizio = LocalTime.of(9, 0);
        fine = LocalTime.of(11, 0);
    }

    @Test
    public void testCostruttoreInizializzaElenchiVuoti() {
        assertNotNull(archivio.getAule());
        assertNotNull(archivio.getDocenti());
        assertNotNull(archivio.getPrenotazioni());

        assertTrue(archivio.getAule().getTutte().isEmpty());
        assertTrue(archivio.getDocenti().getTutti().isEmpty());
        assertTrue(archivio.getPrenotazioni().getTutte().isEmpty());
    }

    @Test
    public void testGetAuleRestituisceElencoAule() {
        ElencoAule elenco = archivio.getAule();
        elenco.aggiungi(aula1);

        assertSame(elenco, archivio.getAule());
        assertEquals(Collections.singletonList(aula1),
                archivio.getAule().getTutte());
    }

    @Test
    public void testGetDocentiRestituisceElencoDocenti() {
        ElencoDocenti elenco = archivio.getDocenti();
        elenco.aggiungi(marioRossi);

        assertSame(elenco, archivio.getDocenti());
        assertEquals(Collections.singletonList(marioRossi),
                archivio.getDocenti().getTutti());
    }

    @Test
    public void testGetPrenotazioniRestituisceElencoPrenotazioni()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getDocenti().aggiungi(marioRossi);

        ElencoPrenotazioni elenco = archivio.getPrenotazioni();

        elenco.inserisciSingola(aula1, marioRossi,
                TipoAttivita.LEZIONE, "Analisi",
                data, inizio, fine);

        assertSame(elenco, archivio.getPrenotazioni());
        assertEquals(1, archivio.getPrenotazioni().getTutte().size());
    }

    @Test
    public void testRimuoviAulaCancellaAncheLeSuePrenotazioni()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getAule().aggiungi(aula2);
        archivio.getDocenti().aggiungi(marioRossi);
        archivio.getDocenti().aggiungi(lucaBianchi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, lucaBianchi, TipoAttivita.LEZIONE,
                "Fisica", data.plusDays(1), inizio, fine);

        archivio.getPrenotazioni().inserisciSingola(
                aula2, lucaBianchi, TipoAttivita.LEZIONE,
                "Informatica", data, inizio, fine);

        List<Prenotazione> daConservare =
                archivio.getPrenotazioni().filtraPerAula(aula2);

        int rimosse = archivio.rimuoviAula(aula1);

        assertEquals(2, rimosse);
        assertNull(archivio.getAule().cercaPerCodice("A1"));
        assertEquals(Collections.singletonList(aula2),
                archivio.getAule().getTutte());
        assertTrue(archivio.getPrenotazioni()
                .filtraPerAula(aula1).isEmpty());
        assertEquals(daConservare,
                archivio.getPrenotazioni().getTutte());
        assertEquals(Arrays.asList(lucaBianchi, marioRossi),
                archivio.getDocenti().getTutti());
    }

    @Test
    public void testRimuoviAulaSenzaPrenotazioniRestituisceZero() {
        archivio.getAule().aggiungi(aula1);
        archivio.getAule().aggiungi(aula2);

        int rimosse = archivio.rimuoviAula(aula1);

        assertEquals(0, rimosse);
        assertNull(archivio.getAule().cercaPerCodice("A1"));
        assertEquals(Collections.singletonList(aula2),
                archivio.getAule().getTutte());
    }

    @Test
    public void testRimuoviDocenteCancellaAncheLeSuePrenotazioni()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getAule().aggiungi(aula2);
        archivio.getDocenti().aggiungi(marioRossi);
        archivio.getDocenti().aggiungi(lucaBianchi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        archivio.getPrenotazioni().inserisciSingola(
                aula2, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data.plusDays(1), inizio, fine);

        archivio.getPrenotazioni().inserisciSingola(
                aula2, lucaBianchi, TipoAttivita.LEZIONE,
                "Fisica", data, inizio, fine);

        List<Prenotazione> daConservare =
                archivio.getPrenotazioni().filtraPerDocente(lucaBianchi);

        int rimosse = archivio.rimuoviDocente(marioRossi);

        assertEquals(2, rimosse);
        assertNull(archivio.getDocenti().cercaPerEmail("a@unisa.it"));
        assertEquals(Collections.singletonList(lucaBianchi),
                archivio.getDocenti().getTutti());
        assertTrue(archivio.getPrenotazioni()
                .filtraPerDocente(marioRossi).isEmpty());
        assertEquals(daConservare,
                archivio.getPrenotazioni().getTutte());
        assertEquals(Arrays.asList(aula1, aula2),
                archivio.getAule().getTutte());
    }

    @Test
    public void testRimuoviDocenteSenzaPrenotazioniRestituisceZero() {
        archivio.getDocenti().aggiungi(marioRossi);
        archivio.getDocenti().aggiungi(lucaBianchi);

        int rimosse = archivio.rimuoviDocente(marioRossi);

        assertEquals(0, rimosse);
        assertNull(archivio.getDocenti().cercaPerEmail("a@unisa.it"));
        assertEquals(Collections.singletonList(lucaBianchi),
                archivio.getDocenti().getTutti());
    }

    @Test
    public void testCercaAuleDisponibiliRestituisceListaVuota()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getDocenti().aggiungi(marioRossi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        assertTrue(archivio.cercaAuleDisponibili(
                data, inizio, fine, 50).isEmpty());
    }

    @Test
    public void testCercaAuleDisponibiliConArchivioVuoto() {
        assertTrue(archivio.cercaAuleDisponibili(
                data, inizio, fine, 50).isEmpty());
    }

    @Test
    public void testCercaAuleDisponibiliRispettaCapienzaMinimaEOrdine() {
        archivio.getAule().aggiungi(aula3);
        archivio.getAule().aggiungi(aula2);
        archivio.getAule().aggiungi(aula1);

        assertEquals(Arrays.asList(aula1, aula3),
                archivio.cercaAuleDisponibili(
                        data, inizio, fine, 50));
    }

    @Test
    public void testCercaAuleDisponibiliEscludeAuleOccupate()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getAule().aggiungi(aula2);
        archivio.getAule().aggiungi(aula3);
        archivio.getDocenti().aggiungi(marioRossi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        assertEquals(Collections.singletonList(aula3),
                archivio.cercaAuleDisponibili(
                        data, inizio, fine, 50));
    }

    @Test
    public void testCercaAuleDisponibiliRilevaSovrapposizioniParziali()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getDocenti().aggiungi(marioRossi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        assertTrue(archivio.cercaAuleDisponibili(
                data, LocalTime.of(8, 0),
                LocalTime.of(10, 0), 50).isEmpty());

        assertTrue(archivio.cercaAuleDisponibili(
                data, LocalTime.of(10, 0),
                LocalTime.of(12, 0), 50).isEmpty());
    }

    @Test
    public void testCercaAuleDisponibiliAccettaIntervalliAdiacenti()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getDocenti().aggiungi(marioRossi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        assertEquals(Collections.singletonList(aula1),
                archivio.cercaAuleDisponibili(
                        data, LocalTime.of(8, 0), inizio, 50));

        assertEquals(Collections.singletonList(aula1),
                archivio.cercaAuleDisponibili(
                        data, fine, LocalTime.of(13, 0), 50));
    }

    @Test
    public void testCercaAuleDisponibiliIgnoraPrenotazioniDiAltreDate()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getDocenti().aggiungi(marioRossi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        assertEquals(Collections.singletonList(aula1),
                archivio.cercaAuleDisponibili(
                        data.plusDays(1), inizio, fine, 50));
    }

    @Test
    public void testCercaAuleDisponibiliRifiutaOrariUguali() {
        assertThrows(IllegalArgumentException.class,
                () -> archivio.cercaAuleDisponibili(
                        data, inizio, inizio, 50));
    }

    @Test
    public void testCercaAuleDisponibiliRifiutaFinePrecedenteInizio() {
        assertThrows(IllegalArgumentException.class,
                () -> archivio.cercaAuleDisponibili(
                        data, fine, inizio, 50));
    }

    @Test
    public void testCercaAuleDisponibiliNonModificaArchivio()
            throws ConflittoException {

        archivio.getAule().aggiungi(aula1);
        archivio.getAule().aggiungi(aula2);
        archivio.getDocenti().aggiungi(marioRossi);

        archivio.getPrenotazioni().inserisciSingola(
                aula1, marioRossi, TipoAttivita.LEZIONE,
                "Analisi", data, inizio, fine);

        List<Prenotazione> prenotazioni =
                archivio.getPrenotazioni().getTutte();

        archivio.cercaAuleDisponibili(data, inizio, fine, 49);

        assertEquals(Arrays.asList(aula1, aula2),
                archivio.getAule().getTutte());
        assertEquals(Collections.singletonList(marioRossi),
                archivio.getDocenti().getTutti());
        assertEquals(prenotazioni,
                archivio.getPrenotazioni().getTutte());
    }
}
