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
 * @brief Gestisce l'insieme delle aule: inserimento con codice univoco,
 *        cancellazione, elenco e ricerche (requisiti FI1).
 *
 * Coesione funzionale: tutte le operazioni lavorano sulla stessa collezione
 * per un unico compito. Non conosce le prenotazioni: la cancellazione a
 * cascata è responsabilità di Archivio.
 *
 * @invariant Non esistono due aule con lo stesso codice (FI1.2).
 */
public class ElencoAule {
    
    private final Map<String, Aula> aule = new TreeMap<>(); ///< Aule indicizzate per codice; TreeMap le mantiene ordinate per codice.
    
    /**
     * @brief Registra una nuova aula (UC1).
     * @param[in] aula l'aula da aggiungere.
     * @pre `aula != null`
     * @post l'aula è nella TreeMap quindi `cercaPerCodice(aula.getCodice()) == aula`
     * @throws IllegalArgumentException se esiste già un'aula con lo stesso
     *         codice ("Codice non valido: esiste già un'aula con codice A1").
     */
    public void aggiungi(Aula aula) {
        if (aule.containsKey(aula.getCodice())) {
            throw new IllegalArgumentException("Codice non valido: esiste già un'aula con codice " + aula.getCodice());
        }
        aule.put(aula.getCodice(), aula);
    }
    
    /**
     * @brief Cancella un'aula dall'elenco.
     * @param[in] aula l'aula da cancellare.
     * @pre `aula != null`
     * @post l'aula non è più nella TreeMap quindi `cercaPerCodice(aula.getCodice()) == null`
     */
    public void rimuovi(Aula aula) {
        aule.remove(aula.getCodice());
    }
    
    /**
     * @brief Cerca un'aula per codice esatto (FI1.7).
     * @param[in] codice il codice cercato (maiuscole e minuscole indifferenti).
     * @pre `codice != null`
     * @return l'aula con quel codice, oppure null se non esiste.
     */
    public Aula cercaPerCodice(String codice) {
        return aule.get(codice.trim().toUpperCase(Locale.ROOT)); ///< ricerco in maiuscolo così cercare a1 restituisce l'aula salvata in maiuscolo A1
    }
    
    /**
     * @brief Elenco completo delle aule (FI1.6).
     * @return una lista non modificabile, ordinata per codice.
     */
    public List<Aula> getTutte() {
        List<Aula> auleList = new ArrayList<>(aule.values());
        auleList = Collections.unmodifiableList(auleList);
        return auleList;
    }
    
    /**
     * @brief Aule il cui nome contiene un testo, ignorando maiuscole e
     *        minuscole (FI1.7).
     * @param[in] testo il testo cercato.
     * @pre `testo != null`
     * @return le aule corrispondenti, ordinate per codice (lista vuota se
     *         nessuna).
     */
    public List<Aula> cercaPerNome(String testo) {
        List<Aula> auleNome = new ArrayList<>();
        
        for (Aula a : (aule.values())){
            if(a.nomeContiene(testo)){
                auleNome.add(a);
            }
        }  
        
        return auleNome;
    }
    
    /**
     * @brief Aule con capienza maggiore o uguale a un minimo (FI1.7).
     * @param[in] capienzaMinima il numero minimo di posti.
     * @pre `capienzaMinima > 0`
     * @return le aule corrispondenti, ordinate per codice (lista vuota se
     *         nessuna).
     */
    public List<Aula> cercaPerCapienzaMinima(int capienzaMinima) {
        List<Aula> auleCap = new ArrayList<>();
        
        for (Aula a : (aule.values())){
            if(a.getCapienza()>= capienzaMinima){
                auleCap.add(a);
            }
        }  
        
        return auleCap;
    }
}
