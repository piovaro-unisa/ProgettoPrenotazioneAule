/**
 * @file Dialoghi.java
 * @brief Finestre di dialogo comuni a tutte le sezioni della GUI.
 * @author rosaleporace
 * @version 1.0
 */
package it.unisa.diem.ids.view;

import it.unisa.diem.ids.model.*; //necessaria_Prenotazione
import java.util.List;

/**
 * @brief Mostra errori, avvisi, richieste di conferma e conflitti con
 *        javafx.scene.control.Alert.
 *
 * Le finestre servono a tutti e tre i controller: se ognuno avesse i propri 
 * metodi privati, lo stesso codice sarebbe copiato tre volte, per questo
 * stanno qui (DRY). Così titoli, testi e pulsanti sono uguali in tutte le
 * sezioni (principio della minima sorpresa). I metodi sono statici ma la
 * classe non ha stato: non c'è nessuna area dati comune.
 */
public class Dialoghi {
  /** Risposta alla domanda sulla cancellazione di un'occorrenza di una serie. */
    public enum SceltaSerie {
        SOLO_QUESTA, ///< Cancellare solo l'occorenza selezionata (UC16).
        TUTTE_FUTURE, ///< Cancallare l'occorenza selezionata e tutte le successive (UC17).
        ANNULLA ///< Non cancellare nulla.
    }

    /** Classe di sole funzioni statiche: non si istanzia. */
    private Dialoghi() {
    }

    /**
     * @brief Mostra un errore e attende che l'utente lo chiuda (IU3.1, NF8).
     * @param[in] messaggio testo che indica campo errato e vincolo, di solito
     *            il messaggio dell'eccezione.
     */
    public static void errore(String messaggio) {
        //da implementare
    }

    /**
     * @brief Mostra un messaggio informativo, ad esempio "Nessuna aula
     *        corrisponde alla ricerca".
     * @param[in] messaggio il testo da mostrare.
     */
    public static void informa(String messaggio) {
        //da implementare
    }

    /**
     * @brief Chiede conferma prima di un'operazione distruttiva (IU3.2, NF9).
     *
     * Alert di tipo CONFIRMATION, letto con showAndWait() e
     * Optional<ButtonType>.
     *
     * @param[in] descrizioneOperazione testo che spiega cosa verrà cancellato
     *            (es. "Cancellare l'aula A1 e le sue 12 prenotazioni?").
     * @return true se l'utente sceglie OK, false se annulla o chiude.
     */
    public static boolean conferma(String descrizioneOperazione) {
       //da implementare
    }

    /**
     * @brief Mostra le prenotazioni in conflitto con data, orario, aula e
     *        docente (FI3.7, IU2.3).
     * @param[in] conflitti le prenotazioni restituite da
     *            ConflittoException.getConflitti().
     * @pre `conflitti != null && !conflitti.isEmpty()`
     */
    public static void mostraConflitti(List<Prenotazione> conflitti) {
        //da implementare
    }

    /**
     * @brief Chiede se cancellare solo un'occorrenza o tutte le future
     *        (UC16-2a).
     *
     * Alert con tre ButtonType: "Solo questa", "Tutte le future", "Annulla".
     *
     * @return la scelta dell'utente; ANNULLA se chiude la finestra.
     */
    public static SceltaSerie chiediSceltaSerie() {
        //da implementare
    }  
}
