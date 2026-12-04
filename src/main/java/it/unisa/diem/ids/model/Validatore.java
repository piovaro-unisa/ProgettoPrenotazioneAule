/**
 * @file Validatore.java
 * @brief Controlli comuni sui campi di testo delle entità del model.
 * @version 1.0
 * @author rosaleporace
 */
package it.unisa.diem.ids.model;

/**
 * @brief Raccoglie in un solo punto i controlli sui campi di testo usati da
 *        Aula, Docente e Prenotazione (principio DRY).
 *
 * Ogni metodo lancia IllegalArgumentException con un messaggio che indica il
 * campo errato e il vincolo da rispettare (requisiti IU3.1 e NF8).
 * La classe è visibile solo nel package model: non fa parte del contratto
 * pubblico del sistema.
 */

public class Validatore {
    
    static final char CARATTERE_RISERVATO = '|'; ///< Carattere riservato come separatore nel file dell'archivio
    
    /** Classe di sole funzioni statiche: non si istanzia. */
    private Validatore() {
    }

    /**
     * @brief Verifica che un campo di testo obbligatorio sia valido.
     *
     * Il valore è valido se non è null, non è vuoto dopo trim() e non contiene
     * il carattere riservato '|'.
     *
     * @param[in] valore il testo da controllare.
     * @param[in] nomeCampo il nome del campo, usato nel messaggio di errore
     *            (es. "Nome").
     * @return il valore privo di spazi iniziali e finali.
     * @throws IllegalArgumentException se il valore è null, vuoto o contiene '|';
     *         il messaggio è del tipo "Nome non valido: il campo è obbligatorio".
     */
    static String testoObbligatorio(String valore, String nomeCampo) {
        //da implementare //ciao Greta qui, ho aggiunto questo pezzo per verificare una cosa
        //verificate se effettivamente va iplementato così :D
        if (valore == null) {
        throw new IllegalArgumentException(nomeCampo + " non valido: il campo è obbligatorio");
        }

        String pulito = valore.trim();
        if (pulito.isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " non valido: il campo è obbligatorio");
        }

        if (pulito.indexOf('|') >= 0) {
            throw new IllegalArgumentException(nomeCampo + " non valido: contiene il carattere riservato '|'");
        }

        return pulito;
    }
}
