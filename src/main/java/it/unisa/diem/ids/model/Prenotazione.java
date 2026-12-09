/**
 * @file Prenotazione.java
 * @brief Singola occorrenza di una prenotazione di un'aula.
 * @author RaffaeleTucci
 * @version 1.1
 */
package it.unisa.diem.ids.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Rappresenta una singola occorrenza prenotata (requisiti ED3.1–ED3.7).
 *
 * Una serie settimanale non è una classe a parte: è l'insieme delle
 * prenotazioni che hanno lo stesso idSerie (ED3.7). La classe è immutabile:
 * non esiste un caso d'uso di modifica di una prenotazione.
 *
 * L'ordinamento naturale (compareTo) è per data e ora di inizio (FI3.10).
 *
 * @invariant `aula`, `docente`, `tipo`, `data`, `oraInizio`, `oraFine` non
 *            sono null.
 * @invariant `oraFine` è strettamente successiva a `oraInizio` (FI3.8, ED3.5).
 * @invariant `denominazione` è non vuota e non contiene '|'.
 * @invariant `idSerie == NESSUNA_SERIE` oppure `idSerie > 0`.
 */
public class Prenotazione implements Comparable<Prenotazione> {

    public static final int NESSUNA_SERIE = 0; ///< Valore di idSerie per una prenotazione singola.

    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final int idSerie;

    /**
     * @brief Crea una prenotazione validando i campi.
     *
     * Non controlla conflitti né date passate: sono regole che riguardano
     * l'insieme delle prenotazioni e le verifica ElencoPrenotazioni.
     *
     * @param[in] aula aula prenotata (ED3.1).
     * @param[in] docente docente responsabile (ED3.2).
     * @param[in] tipo tipo di attività (ED3.3).
     * @param[in] denominazione nome del corso o titolo dell'attività (ED3.4).
     * @param[in] data giorno della prenotazione (ED3.5).
     * @param[in] oraInizio ora di inizio.
     * @param[in] oraFine ora di fine.
     * @param[in] idSerie identificativo della serie, oppure NESSUNA_SERIE.
     * @pre `aula`, `docente`, `tipo`, `data`, `oraInizio`, `oraFine` non sono
     *      null (li forniscono i selettori della GUI).
     * @post La prenotazione rispetta tutte le invarianti della classe.
     * @throws IllegalArgumentException se la denominazione non è valida, se
     *         oraFine non è successiva a oraInizio ("Ora di fine non valida:
     *         deve essere successiva all'ora di inizio") o se idSerie è
     *         negativo.
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                        LocalDate data, LocalTime oraInizio, LocalTime oraFine, int idSerie) {
        if (!oraFine.isAfter(oraInizio)) {
            throw new IllegalArgumentException(
                    "Ora di fine non valida: deve essere successiva all'ora di inizio");
        }
        if (idSerie < NESSUNA_SERIE) {
            throw new IllegalArgumentException(
                    "Identificativo di serie non valido: deve essere maggiore o uguale a " + NESSUNA_SERIE);
        }
        
        String denominazioneValida = Validatore.testoObbligatorio(denominazione, "Denominazione");
        
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazioneValida;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerie = idSerie;
    }

    /**
     * @brief Restituisce l'aula prenotata.
     * @return l'aula prenotata.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return il docente responsabile.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return il tipo di attività.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * @return la denominazione dell'attività.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il giorno della prenotazione.
     * @return il giorno della prenotazione.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return l'ora di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return l'ora di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return l'identificativo della serie, o NESSUNA_SERIE.
     */
    public int getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Data e ora di inizio in un unico valore.
     * @return `LocalDateTime.of(data, oraInizio)`.
     */
    public LocalDateTime getInizio() {
        return LocalDateTime.of(data, oraInizio);
    }

    /**
     * @brief Dice se la prenotazione fa parte di una serie settimanale.
     * @return true se `idSerie != NESSUNA_SERIE`.
     */
    public boolean isRicorrente() {
        return idSerie != NESSUNA_SERIE;
    }

    /**
     * @brief Dice se la prenotazione si sovrappone a un intervallo di tempo.
     *
     * Due intervalli dello stesso giorno si sovrappongono se ciascuno inizia
     * prima che l'altro finisca: 9:00–11:00 e 11:00–13:00 NON si
     * sovrappongono (UC14).
     *
     * @param[in] data giorno dell'intervallo.
     * @param[in] inizio ora di inizio dell'intervallo.
     * @param[in] fine ora di fine dell'intervallo.
     * @pre parametri non null e `fine` successiva a `inizio`.
     * @return true se `this.data == data && this.oraInizio < fine && inizio < this.oraFine`.
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        return this.data.equals(data)
                && this.oraInizio.isBefore(fine)
                && inizio.isBefore(this.oraFine);
    }

    /**
     * @brief Dice se questa prenotazione è in conflitto con un'altra.
     *
     * C'è conflitto se le due prenotazioni hanno la stessa aula o lo stesso
     * docente e si sovrappongono nel tempo (FI3.4, FI3.5, NF7).
     *
     * @param[in] altra la prenotazione da confrontare.
     * @pre `altra != null`
     * @return true se c'è conflitto.
     * @see siSovrappone
     */
    public boolean isInConflittoCon(Prenotazione altra) {
        boolean stessaRisorsa = this.aula.equals(altra.aula) || this.docente.equals(altra.docente);
        return stessaRisorsa && siSovrappone(altra.data, altra.oraInizio, altra.oraFine);
    }

    /**
     * @brief Confronta per data e ora di inizio (FI3.10).
     * @param[in] altra la prenotazione da confrontare.
     * @pre `altra != null`
     * @return un valore negativo, zero o positivo come da contratto di
     *         Comparable.
     */
    @Override
    public int compareTo(Prenotazione altra) {
        return this.getInizio().compareTo(altra.getInizio());
    }

    /**
     * @brief Testo usato nei messaggi di conferma e di conflitto (FI3.7).
     * @return una stringa con data, orario, aula e docente.
     */
    @Override
    public String toString() {
        return data + " " + oraInizio + "-" + oraFine + ", " + aula + ", " + docente
                + " (" + tipo + ": " + denominazione + ")";
    }
}