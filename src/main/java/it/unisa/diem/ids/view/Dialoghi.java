/**
 * @file Dialoghi.java
 * @brief Finestre di dialogo comuni a tutte le sezioni della GUI.
 * @author rosaleporace
 * @version 1.0.1
 */
package it.unisa.diem.ids.view;

import it.unisa.diem.ids.model.*; //necessaria_Prenotazione
import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar.ButtonData;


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

    /**
    * @brief Tipo enumerativo necessario per la scelta di cancellare una prenotazione ricorrente.
    *
    * Tipo necessario per il messaggio di pop-up che viene mostrato quando si sta eliminando
    * una prenotazione
    */
    public enum SceltaSerie { ///< Risposta alla domanda sulla cancellazione di un'occorenza di una serie.
        SOLO_QUESTA, ///< Cancellare solo l'occorenza selezionata (UC16).
        TUTTE_FUTURE, ///< Cancallare l'occorenza selezionata e tutte le successive (UC17).
        ANNULLA ///< Non cancellare nulla.
    }

    private Dialoghi() { ///< Classe di sole funzioni statiche: non si istanzia.
    }

    /**
     * @brief Mostra un errore e attende che l'utente lo chiuda (IU3.1, NF8).
     * @param[in] messaggio testo che indica campo errato e vincolo, di solito
     *            il messaggio dell'eccezione.
     */
    public static void errore(String messaggio) {
        Alert alert=new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText("Si è verificato un errore");
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Mostra un messaggio informativo, ad esempio "Nessuna aula
     *        corrisponde alla ricerca".
     * @param[in] messaggio il testo da mostrare.
     */
    public static void informa(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informazione");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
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
        Alert alert = new Alert(
        Alert.AlertType.CONFIRMATION,
        descrizioneOperazione);

        Optional<ButtonType> risposta = alert.showAndWait();

        return risposta.isPresent() && risposta.get() == ButtonType.OK;
    }

    /**
     * @brief Mostra le prenotazioni in conflitto con data, orario, aula e
     *        docente (FI3.7, IU2.3).
     * @param[in] conflitti le prenotazioni restituite da
     *            ConflittoException.getConflitti().
     * @pre `conflitti != null && !conflitti.isEmpty()`
     */
    public static void mostraConflitti(List<Prenotazione> conflitti) {
        String messaggio = conflitti.size() + " conflitti rilevati:\n\n";

        for (Prenotazione p : conflitti) {

            messaggio += "Data: " + p.getData() + "\n"
                    + "Orario: " + p.getOraInizio()
                    + " - " + p.getOraFine() + "\n"
                    + "Aula: " + p.getAula().getCodice()
                    + " - " + p.getAula().getNome() + "\n"
                    + "Docente: " + p.getDocente().getCognome()
                    + " " + p.getDocente().getNome() + "\n\n";
        }

        errore(messaggio);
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
        ButtonType soloQuesta = new ButtonType("Solo questa");
        ButtonType tutteFuture = new ButtonType("Tutte le future");
        ButtonType annulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                                "Cosa vuoi cancellare?",
                                soloQuesta, tutteFuture, annulla);

        alert.setTitle("Cancellazione prenotazione");
        alert.setHeaderText("La prenotazione fa parte di una serie settimanale.");

        Optional<ButtonType> risposta = alert.showAndWait();

        if (risposta.isPresent()) {

            if (risposta.get() == soloQuesta) {
                return SceltaSerie.SOLO_QUESTA;
            }

            if (risposta.get() == tutteFuture) {
                return SceltaSerie.TUTTE_FUTURE;
            }
        }

        return SceltaSerie.ANNULLA;
    
    }  
}
