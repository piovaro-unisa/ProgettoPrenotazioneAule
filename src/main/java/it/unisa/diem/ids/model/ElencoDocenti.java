/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
/**
 * @file ElencoAule.java
 * @brief Insieme delle aule registrate.
 * @version 1.1
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.model;
import java.util.*;

/**
 * @brief Gestisce l'insieme dei docenti: inserimento con e-mail univoca,
 *        cancellazione, elenco ordinato e ricerche (requisiti FI2).
 *
 * Coesione funzionale: tutte le operazioni lavorano sulla stessa collezione
 * per un unico compito. Non conosce le prenotazioni: la cancellazione a
 * cascata è responsabilità di Archivio.
 * 
 * @invariant Non esistono due docenti con la stessa e-mail (FI2.2).
 */
public class ElencoDocenti {
    
    private final Map<String, Docente> docenti = new TreeMap<>(); ///< Docenti indicizzati per e-mail (in minuscolo).
    
    /**
     * @brief Registra un nuovo docente (UC6).
     * @param[in] docente il docente da aggiungere.
     * @pre `docente != null`
     * @post `cercaPerEmail(docente.getEmail()) == docente`
     * @throws IllegalArgumentException se l'e-mail è già presente
     *         ("E-mail non valida: esiste già un docente con questa e-mail").
     */
    public void aggiungi(Docente docente) {
        if (docenti.containsKey(docente.getEmail())) {
            throw new IllegalArgumentException("E-mail non valida: esiste già un docente con questa e-mail: " + docente.getEmail());
        }
        docenti.put(docente.getEmail(), docente);
    }

    /**
     * @brief Cancella un docente dall'elenco.
     * @param[in] docente il docente da cancellare.
     * @pre `docente != null`
     * @post `cercaPerEmail(docente.getEmail()) == null`
     */
    public void rimuovi(Docente docente) {
        docenti.remove(docente.getEmail());
    }

    /**
     * @brief Cerca un docente per e-mail esatta, ignorando maiuscole e
     *        minuscole (FI2.7).
     * @param[in] email l'e-mail cercata.
     * @pre `email != null`
     * @return il docente, oppure null se non esiste.
     */
    public Docente cercaPerEmail(String email) {
        return docenti.get(email.trim().toLowerCase(Locale.ROOT)); ///< l'email è salvata in minuscolo per trovarla anche il campo cercato deve essere in minuscolo
    }

    /**
     * @brief Elenco completo dei docenti (FI2.6).
     * @return una lista non modificabile, ordinata per cognome e poi per nome.
     */
    public List<Docente> getTutti() {
        List<Docente> docenteList = new ArrayList<>(docenti.values());
        Collections.sort(docenteList); ///< ora segue l'ordine cognome e poi nome             
        return Collections.unmodifiableList(docenteList);
    }

    /**
     * @brief Docenti il cui cognome contiene un testo, ignorando maiuscole e
     *        minuscole (FI2.7).
     * @param[in] testo il testo cercato.
     * @pre `testo != null`
     * @return i docenti corrispondenti, ordinati per cognome e nome (lista
     *         vuota se nessuno).
     */
    public List<Docente> cercaPerCognome(String testo) {
        List<Docente> docentiCognome = new ArrayList<>();
        
        for (Docente d : (docenti.values())){
            if(d.cognomeContiene(testo)){
                docentiCognome.add(d);
            }
        }  
        
        Collections.sort(docentiCognome); ///< ora segue l'ordine cognome e poi nome
        return docentiCognome;
    }
}

