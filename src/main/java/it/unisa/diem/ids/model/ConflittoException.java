/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file ConflittoException.java
 * @brief Eccezione per le prenotazioni rifiutate a causa di sovrapposizioni.
 * @version 2.0
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.model;
import java.util.*;

/**
 * @brief Segnala che una prenotazione (o una serie) è stata rifiutata perché
 *        si sovrappone ad altre (FI3.4–FI3.7).
 *
 * È un'eccezione controllata: chi inserisce una prenotazione è obbligato dal
 * compilatore a gestire il caso di conflitto. Contiene l'elenco delle
 * prenotazioni in conflitto, che la GUI mostra all'utente (IU2.3).
 */
public class ConflittoException extends Exception {

    private static final long serialVersionUID = 1L; ///< riga aggiunta per evitare Warning: Versione per la serializzazione, richiesta perché Exception è Serializable.

    private final List<Prenotazione> conflitti;

    /**
     * @brief Crea l'eccezione con l'elenco dei conflitti trovati.
     * @param[in] conflitti le prenotazioni già registrate in conflitto.
     * @pre `conflitti != null && !conflitti.isEmpty()`
     */
    public ConflittoException(List<Prenotazione> conflitti) {
        super("Prenotazione rifiutata: " + conflitti.size() + " conflitti trovati");
        this.conflitti = new ArrayList<>(conflitti);
    }
    
    /**
     * @brief Restituisce le prenotazioni in conflitto.
     * @return una lista non modificabile.
     */
    public List<Prenotazione> getConflitti() {
        return Collections.unmodifiableList(conflitti);
    }
}
