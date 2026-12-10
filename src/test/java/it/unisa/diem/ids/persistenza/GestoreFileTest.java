/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file GestoreFileTest.java
 * @brief Unit test della classe GestoreFile (ED4.1, FI4.1–FI4.4, UC18).
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.persistenza;

import it.unisa.diem.ids.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * @brief Test black-box e white-box di GestoreFile (JUnit 4.13).
 *
 * Ogni test lavora su un file temporaneo creato in setUp e cancellato in
 * tearDown, così i test non dipendono l'uno dall'altro e non toccano il vero
 * archivio.txt.
 *
 * Black-box: casi scelti dai contratti Doxygen e dai requisiti (formato del
 * file ED4.1, salvataggio FI4.1/FI4.3, avvio senza file FI4.2, file corrotto
 * FI4.4).
 * White-box: casi aggiunti guardando il codice di carica, leggiRiga e
 * verificaCampi.
 */
public class GestoreFileTest {

    private static final String RIGA_A1 = "AULA|A1|Aula Magna|Edificio E|0|200";
    private static final String RIGA_B2 = "AULA|B2|Laboratorio|Edificio F|-1|30";
    private static final String RIGA_ROSSI = "DOCENTE|mario.rossi@unisa.it|Mario|Rossi";
    private static final String RIGA_LEZIONE =
            "PRENOTAZIONE|A1|mario.rossi@unisa.it|LEZIONE|Analisi I|2026-12-01|09:00|11:00|0";
    private static final String RIGA_SEMINARIO =
            "PRENOTAZIONE|B2|mario.rossi@unisa.it|SEMINARIO|Reti|2026-12-02|14:00|16:00|3";

    private File file;              ///< File temporaneo del test.
    private File cartella;          ///< Cartella usata per far fallire la scrittura; null se non usata.
    private GestoreFile gestore;    ///< Gestore collegato a file.

    @Before
    public void setUp() throws IOException {
        file = File.createTempFile("archivio-test", ".txt");
        cartella = null;
        gestore = new GestoreFile(file.getPath());
    }

    @After
    public void tearDown() {
        file.delete();
        if (cartella != null) {
            cartella.delete();
        }
    }

    // =====================================================================
    // Metodi di supporto
    // =====================================================================

    private Archivio archivioVuoto() {
        return new Archivio(Clock.systemDefaultZone());
    }

    /** Archivio con 2 aule, 1 docente e 2 prenotazioni (una fa parte della serie 3). */
    private Archivio archivioPieno() {
        Archivio a = archivioVuoto();
        Aula a1 = new Aula("A1", "Aula Magna", "Edificio E", 0, 200);
        Aula b2 = new Aula("B2", "Laboratorio", "Edificio F", -1, 30);
        Docente rossi = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        a.getAule().aggiungi(a1);
        a.getAule().aggiungi(b2);
        a.getDocenti().aggiungi(rossi);
        a.getPrenotazioni().aggiungiDaArchivio(new Prenotazione(a1, rossi, TipoAttivita.LEZIONE, "Analisi I",
                LocalDate.of(2026, 12, 1), LocalTime.of(9, 0), LocalTime.of(11, 0), Prenotazione.NESSUNA_SERIE));
        a.getPrenotazioni().aggiungiDaArchivio(new Prenotazione(b2, rossi, TipoAttivita.SEMINARIO, "Reti",
                LocalDate.of(2026, 12, 2), LocalTime.of(14, 0), LocalTime.of(16, 0), 3));
        return a;
    }

    /** Scrive le righe nel file del test, in UTF-8. */
    private void scriviFile(String... righe) throws IOException {
        try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (String r : righe) {
                out.write(r);
                out.newLine();
            }
        }
    }

    /** Legge tutte le righe del file del test, in UTF-8. */
    private List<String> leggiFile() throws IOException {
        List<String> righe = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String r;
            while ((r = in.readLine()) != null) {
                righe.add(r);
            }
        }
        return righe;
    }

    /**
     * Carica un file che deve risultare corrotto e restituisce il messaggio
     * dell'eccezione; il test fallisce se carica non lancia IOException.
     */
    private String messaggioCaricamento(String... righe) throws IOException {
        scriviFile(righe);
        IOException e = assertThrows(IOException.class, () -> gestore.carica(archivioVuoto()));
        return e.getMessage();
    }

    // =====================================================================
    // BLACK-BOX — salva
    // =====================================================================

    /** UTC-G1: archivio vuoto -> file vuoto (nessuna riga). */
    @Test
    public void testSalvaArchivioVuoto() throws IOException {
        gestore.salva(archivioVuoto());
        assertTrue(leggiFile().isEmpty());
    }

    /** UTC-G2: formato del file (ED4.1): una riga per record, prima aule, poi docenti, poi prenotazioni. */
    @Test
    public void testSalvaFormatoEOrdine() throws IOException {
        gestore.salva(archivioPieno());

        List<String> righe = leggiFile();
        assertEquals(5, righe.size());
        assertEquals(RIGA_A1, righe.get(0));
        assertEquals(RIGA_B2, righe.get(1));
        assertEquals(RIGA_ROSSI, righe.get(2));
        assertEquals(RIGA_LEZIONE, righe.get(3));
        assertEquals(RIGA_SEMINARIO, righe.get(4));
    }

    /** UTC-G3: il salvataggio sostituisce il contenuto precedente (FI4.3). */
    @Test
    public void testSalvaSovrascrive() throws IOException {
        scriviFile("contenuto vecchio");
        gestore.salva(archivioVuoto());
        assertTrue(leggiFile().isEmpty());
    }

    /** UTC-G4: percorso non scrivibile (una cartella) -> IOException. */
    @Test
    public void testSalvaPercorsoNonScrivibile() throws IOException {
        cartella = Files.createTempDirectory("cartella-test").toFile();
        GestoreFile suCartella = new GestoreFile(cartella.getPath());
        assertThrows(IOException.class, () -> suCartella.salva(archivioPieno()));
    }

    // =====================================================================
    // BLACK-BOX — carica
    // =====================================================================

    /** UTC-G5: file inesistente -> nessuna eccezione e archivio vuoto (FI4.2, primo avvio). */
    @Test
    public void testCaricaFileInesistente() throws IOException {
        file.delete();
        Archivio a = archivioVuoto();
        gestore.carica(a);
        assertTrue(a.getAule().getTutte().isEmpty());
    }

    /** UTC-G6: file vuoto -> archivio vuoto. */
    @Test
    public void testCaricaFileVuoto() throws IOException {
        Archivio a = archivioVuoto();
        gestore.carica(a);
        assertTrue(a.getAule().getTutte().isEmpty());
        assertTrue(a.getDocenti().getTutti().isEmpty());
        assertTrue(a.getPrenotazioni().getTutte().isEmpty());
    }

    /** UTC-G7: salva e poi carica restituisce gli stessi dati, campo per campo (UC18). */
    @Test
    public void testSalvaECaricaStessiDati() throws IOException {
        gestore.salva(archivioPieno());
        Archivio letto = archivioVuoto();
        gestore.carica(letto);

        assertEquals(2, letto.getAule().getTutte().size());
        Aula b2 = letto.getAule().cercaPerCodice("B2");
        assertEquals("Laboratorio", b2.getNome());
        assertEquals("Edificio F", b2.getEdificio());
        assertEquals(-1, b2.getPiano());
        assertEquals(30, b2.getCapienza());

        Docente rossi = letto.getDocenti().cercaPerEmail("mario.rossi@unisa.it");
        assertEquals("Mario", rossi.getNome());
        assertEquals("Rossi", rossi.getCognome());

        List<Prenotazione> pren = letto.getPrenotazioni().getTutte();
        assertEquals(2, pren.size());
        Prenotazione p = pren.get(1);                       // ordinate per data: la seconda è il seminario
        assertSame(b2, p.getAula());                        // collegata all'aula caricata, non a una copia
        assertSame(rossi, p.getDocente());
        assertEquals(TipoAttivita.SEMINARIO, p.getTipo());
        assertEquals("Reti", p.getDenominazione());
        assertEquals(LocalDate.of(2026, 12, 2), p.getData());
        assertEquals(LocalTime.of(14, 0), p.getOraInizio());
        assertEquals(LocalTime.of(16, 0), p.getOraFine());
        assertEquals(3, p.getIdSerie());
    }

    /** UTC-G8: caratteri accentati sopravvivono a salva e carica (file in UTF-8). */
    @Test
    public void testCaratteriAccentati() throws IOException {
        Archivio a = archivioVuoto();
        a.getAule().aggiungi(new Aula("C1", "Aula Città", "Edificio Università", 2, 50));
        gestore.salva(a);
        assertEquals("AULA|C1|Aula Città|Edificio Università|2|50", leggiFile().get(0));

        Archivio letto = archivioVuoto();
        gestore.carica(letto);
        assertEquals("Aula Città", letto.getAule().cercaPerCodice("C1").getNome());
    }

    /** UTC-G9: carica non modifica il file (postcondizione di carica). */
    @Test
    public void testCaricaNonModificaIlFile() throws IOException {
        scriviFile(RIGA_A1, RIGA_ROSSI, RIGA_LEZIONE);
        gestore.carica(archivioVuoto());
        List<String> righe = leggiFile();
        assertEquals(3, righe.size());
        assertEquals(RIGA_LEZIONE, righe.get(2));
    }

    // =====================================================================
    // BLACK-BOX — file corrotto (FI4.4): IOException con il numero di riga
    // =====================================================================

    /** UTC-G10: tipo di record sconosciuto. */
    @Test
    public void testRigaTipoSconosciuto() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, "STANZA|X1|Ripostiglio").contains("riga 2"));
    }

    /** UTC-G11: numero non valido nel campo piano. */
    @Test
    public void testRigaNumeroNonValido() throws IOException {
        assertTrue(messaggioCaricamento("AULA|A1|Aula Magna|Edificio E|zero|200").contains("riga 1"));
    }

    /** UTC-G12: dato che il model rifiuta (capienza 0). */
    @Test
    public void testRigaDatoNonValido() throws IOException {
        assertTrue(messaggioCaricamento("AULA|A1|Aula Magna|Edificio E|0|0").contains("riga 1"));
    }

    /** UTC-G13: data inesistente. */
    @Test
    public void testRigaDataNonValida() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, RIGA_ROSSI,
                "PRENOTAZIONE|A1|mario.rossi@unisa.it|LEZIONE|Analisi I|2026-13-45|09:00|11:00|0")
                .contains("riga 3"));
    }

    /** UTC-G14: tipo di attività che non esiste. */
    @Test
    public void testRigaTipoAttivitaNonValido() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, RIGA_ROSSI,
                "PRENOTAZIONE|A1|mario.rossi@unisa.it|CONCERTO|Analisi I|2026-12-01|09:00|11:00|0")
                .contains("riga 3"));
    }

    /** UTC-G15: prenotazione di un'aula che non è nel file. */
    @Test
    public void testPrenotazioneAulaInesistente() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_ROSSI, RIGA_LEZIONE).contains("riga 2"));
    }

    /** UTC-G16: prenotazione di un docente che non è nel file. */
    @Test
    public void testPrenotazioneDocenteInesistente() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, RIGA_LEZIONE).contains("riga 2"));
    }

    /** UTC-G17: due prenotazioni in conflitto (stessa aula, stessa ora). */
    @Test
    public void testPrenotazioniInConflitto() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, RIGA_ROSSI, RIGA_LEZIONE, RIGA_LEZIONE).contains("riga 4"));
    }

    /** UTC-G18: due aule con lo stesso codice. */
    @Test
    public void testAulaDuplicata() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, RIGA_A1).contains("riga 2"));
    }

    // =====================================================================
    // WHITE-BOX — carica, leggiRiga, verificaCampi
    // =====================================================================

    /**
     * UTC-G19 (carica, ramo "riga vuota"): le righe vuote vengono saltate ma
     * contate, quindi il numero di riga nel messaggio resta quello del file.
     */
    @Test
    public void testRigheVuoteSaltateMaContate() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, "", "STANZA|X1").contains("riga 3"));

        scriviFile(RIGA_A1, "", RIGA_B2);
        Archivio a = archivioVuoto();
        gestore.carica(a);
        assertEquals(2, a.getAule().getTutte().size());
    }

    /** UTC-G20 (verificaCampi, campi < attesi): AULA con 5 campi invece di 6. */
    @Test
    public void testAulaCampiInMeno() throws IOException {
        assertTrue(messaggioCaricamento("AULA|A1|Aula Magna|Edificio E|0").contains("riga 1"));
    }

    /** UTC-G21 (verificaCampi, campi > attesi): AULA con 7 campi. */
    @Test
    public void testAulaCampiInPiu() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1 + "|extra").contains("riga 1"));
    }

    /**
     * UTC-G22 (split con limite -1): un separatore finale crea un settimo
     * campo vuoto, quindi la riga va rifiutata. Senza -1, split scarterebbe il
     * campo vuoto e la riga verrebbe accettata.
     */
    @Test
    public void testSeparatoreFinaleRifiutato() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1 + "|").contains("riga 1"));
    }

    /** UTC-G23 (ramo DOCENTE di leggiRiga, verificaCampi fallisce). */
    @Test
    public void testDocenteCampiErrati() throws IOException {
        assertTrue(messaggioCaricamento("DOCENTE|mario.rossi@unisa.it|Mario").contains("riga 1"));
    }

    /** UTC-G24 (ramo PRENOTAZIONE di leggiRiga, verificaCampi fallisce). */
    @Test
    public void testPrenotazioneCampiErrati() throws IOException {
        assertTrue(messaggioCaricamento(RIGA_A1, RIGA_ROSSI,
                "PRENOTAZIONE|A1|mario.rossi@unisa.it|LEZIONE|Analisi I|2026-12-01|09:00|11:00")
                .contains("riga 3"));
    }

    /** UTC-G25 (blocco catch di leggiRiga): l'eccezione originale resta come causa. */
    @Test
    public void testCausaConservata() throws IOException {
        scriviFile("AULA|A1|Aula Magna|Edificio E|zero|200");
        IOException e = assertThrows(IOException.class, () -> gestore.carica(archivioVuoto()));
        assertTrue(e.getCause() instanceof NumberFormatException);
    }
}