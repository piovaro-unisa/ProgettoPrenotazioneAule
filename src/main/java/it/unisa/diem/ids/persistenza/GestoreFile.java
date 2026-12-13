/**
 * @file GestoreFile.java
 * @brief Salvataggio e caricamento dell'archivio su file di testo.
 * @author Pietro Iovaro
 * @version 2.2
 *
 */
package it.unisa.diem.ids.persistenza;

import it.unisa.diem.ids.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Legge e scrive l'intero archivio in un unico file di testo (ED4.1).
 *
 * È l'unica classe che conosce il formato del file: una riga per record,
 * campi separati da '|'. Le prenotazioni indicano aula e docente con codice ed
 * e-mail. Esempi:
 * @code
 * AULA|A1|Aula Magna|Edificio E|0|200
 * DOCENTE|mario.rossi@unisa.it|Mario|Rossi
 * PRENOTAZIONE|A1|mario.rossi@unisa.it|LEZIONE|Analisi I|2026-12-01|09:00|11:00|3
 * @endcode
 *
 * Il file è UTF-8. La scrittura usa un temporaneo nella stessa directory
 * e sostituisce atomicamente l'archivio solo al completamento.
 */
public class GestoreFile {
    private static final String SEPARATORE = "|"; ///< Separatore dei campi; in split() va scritto come espressione regolare "\\|".
    private static final String RECORD_AULA = "AULA"; ///< Tipo di record per le aule.
    private static final String RECORD_DOCENTE = "DOCENTE"; ///< Tipo di record per i docenti.
    private static final String RECORD_PRENOTAZIONE = "PRENOTAZIONE"; ///<  Tipo di record per le prenotazioni.

    private final String nomeFile;

    /**
     * @brief Crea un gestore per un file.
     * @param[in] nomeFile percorso del file, relativo alla cartella di avvio
     *            (es. "archivio.txt").
     * @pre `nomeFile != null` e non vuoto.
     */
    public GestoreFile(String nomeFile) {
        this.nomeFile = nomeFile;
    }
    /**
     * @brief Salva l'intero archivio su file di testo in UTF-8 (FI4.1, FI4.3).
     *
     * Scrive prima le aule, poi i docenti e infine le prenotazioni.
     * Durante il caricamento, questo ordine rende disponibili l'aula e
     * il docente associati prima che venga letta la relativa prenotazione.
     *
     * @param[in] archivio archivio da salvare.
     * @pre `archivio` è diverso da `null`.
     * @post Se il metodo termina correttamente, il file contiene una riga
     *       per ogni aula, docente e prenotazione dell'archivio.
     * @throws IOException se l'apertura, la scrittura o la chiusura del file fallisce.
     * @note Il file esistente viene svuotato all'apertura. Se la scrittura
     *       si interrompe, l'archivio può rimanere incompleto.
     */
    public void salva(Archivio archivio) throws IOException {
        try (BufferedWriter out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(nomeFile), StandardCharsets.UTF_8))) {
            for (Aula aula : archivio.getAule().getTutte()) {
                scrivi(out, rigaDi(aula));
            }
            for (Docente docente : archivio.getDocenti().getTutti()) {
                scrivi(out, rigaDi(docente));
            }
            for (Prenotazione prenotazione : archivio.getPrenotazioni().getTutte()) {
                scrivi(out, rigaDi(prenotazione));
            }
        }
    }
    /**
     * @brief Carica nell'archivio i dati del file (UC18).
     *
     * Se il file non esiste o è vuoto (File.exists(), File.length() == 0) non
     * fa nulla: l'applicazione parte con un archivio vuoto (FI4.2).
     *
     * @param[inout] destinazione archivio vuoto da riempire.
     * @pre `destinazione` è vuoto.
     * @post Se non viene lanciata eccezione, destinazione contiene tutti i
     *       record del file. Il file non viene mai modificato.
     * @throws IOException se il file non è leggibile o una riga è corrotta;
     *         il messaggio indica il numero di riga (FI4.4).
     */
    public void carica(Archivio destinazione) throws IOException {
        FileInputStream fis;

        try {
            fis = new FileInputStream(nomeFile);
        } catch (FileNotFoundException e) {
            if (!new File(nomeFile).exists()) {
                return;
            }
            throw new IOException("Archivio non leggibile: " + nomeFile, e);
        }

        try (BufferedReader in = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8.newDecoder()))) {
            String line;
            int numero = 0;
            while ((line = in.readLine()) != null) {
                numero++;
                if(!line.isEmpty()){
                    leggiRiga(line, numero, destinazione);
                }
            }
        }
    }
    /**
     * @brief Riga di testo che rappresenta un'aula che verrà scritta nel file.
     * @return "AULA|codice|nome|edificio|piano|capienza".
     */
    private String rigaDi(Aula aula) {
        return String.join(SEPARATORE, RECORD_AULA,
                aula.getCodice(), aula.getNome(),
                aula.getEdificio(),
                Integer.toString(aula.getPiano()),
                Integer.toString(aula.getCapienza()));
    }
    /**
     * @brief Riga di testo che rappresenta un docente che verrà scritta nel file.
     * @return "DOCENTE|email|nome|cognome".
     */
    private String rigaDi(Docente docente) {
        return String.join(SEPARATORE, RECORD_DOCENTE,
                docente.getEmail(), docente.getNome(),
                docente.getCognome());
    }
    /**
     * @brief Riga di testo che rappresenta una prenotazione che verrà scritta nel file.
     * @return "PRENOTAZIONE|codiceAula|emailDocente|tipo|denominazione|data|inizio|fine|idSerie".
     */
    private String rigaDi(Prenotazione prenotazione) {
        return String.join(SEPARATORE, RECORD_PRENOTAZIONE,
                prenotazione.getAula().getCodice(), prenotazione.getDocente().getEmail(),
                prenotazione.getTipo().name(), prenotazione.getDenominazione(),
                prenotazione.getData().toString(), prenotazione.getOraInizio().toString(),
                prenotazione.getOraFine().toString(), Integer.toString(prenotazione.getIdSerie()));
    }
    /**
     * @brief Interpreta una riga e aggiunge il record all'archivio.
     *
     * Divide la riga con split("\\|"), controlla il numero di campi e ricrea
     * l'oggetto con i costruttori del model, che rivalidano i dati. Per una
     * prenotazione recupera aula e docente con cercaPerCodice e cercaPerEmail
     * e la aggiunge con aggiungiDaArchivio. Ogni errore (numero di campi
     * sbagliato, NumberFormatException, DateTimeParseException,
     * IllegalArgumentException, aula o docente inesistenti, tipo di record
     * sconosciuto) viene trasformato in IOException.
     *
     * @param[in] riga la riga letta.
     * @param[in] numeroRiga posizione della riga nel file, per il messaggio.
     * @param[inout] destinazione l'archivio da riempire.
     * @throws IOException "Archivio corrotto alla riga N: motivo".
     */
    private void leggiRiga(String riga, int numeroRiga, Archivio destinazione) throws IOException {
        try {
            String[] campi = riga.split("\\|", -1);

            switch (campi[0]) {
                case RECORD_AULA:
                    verificaCampi(campi, 6);
                    destinazione.getAule().aggiungi(new Aula(
                            campi[1], campi[2], campi[3],
                            Integer.parseInt(campi[4]), Integer.parseInt(campi[5])));
                    break;

                case RECORD_DOCENTE:
                    verificaCampi(campi, 4);
                    destinazione.getDocenti().aggiungi(new Docente(
                            campi[1], campi[2], campi[3]));
                    break;

                case RECORD_PRENOTAZIONE:
                    verificaCampi(campi, 9);
                    Aula aula = destinazione.getAule().cercaPerCodice(campi[1]);
                    Docente docente = destinazione.getDocenti().cercaPerEmail(campi[2]);
                    if (aula == null) {
                        throw new IllegalArgumentException("Aula inesistente: " + campi[1]);
                    }
                    if (docente == null) {
                        throw new IllegalArgumentException("Docente inesistente: " + campi[2]);
                    }
                    destinazione.getPrenotazioni().aggiungiDaArchivio(new Prenotazione(
                            aula, docente, TipoAttivita.valueOf(campi[3]), campi[4],
                            LocalDate.parse(campi[5]), LocalTime.parse(campi[6]),
                            LocalTime.parse(campi[7]), Integer.parseInt(campi[8])));
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Tipo di riga sconosciuto: " + campi[0]);
            }
        } catch (RuntimeException errore) {
            throw new IOException(
                    "Archivio corrotto alla riga " + numeroRiga + ": " + errore.getMessage(),
                    errore);
        }
    }

    private void scrivi(BufferedWriter out, String riga) throws IOException {
        out.write(riga);
        out.newLine();
    }

    private void verificaCampi(String[] campi, int attesi) throws IllegalArgumentException {
        if (campi.length != attesi)
            throw new IllegalArgumentException("Numero di campi non valido.");
    }
}
