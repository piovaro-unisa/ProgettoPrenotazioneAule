/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file Docente.java
 * @brief Entità docente responsabile delle prenotazioni.
 * @version 1.1.1
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.model;
import java.util.*;

/**
 * @brief Rappresenta un docente (requisiti ED2.1–ED2.3).
 *
 * L'ordinamento naturale (compareTo) è per cognome e poi per nome,
 * quello richiesto per l'elenco dei docenti (FI2.6).
 *
 * @invariant `email` ha un formato valido, è in minuscolo e non può essere
 *             cambiata dopo la creazione.
 * @invariant `nome` e `cognome` sono non vuoti e non contengono '|'.
 */
public class Docente implements Comparable<Docente>{
    
    private static final String FORMATO_EMAIL =        
    "[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*@([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}"; ///< Formato ammesso per l'e-mail: testo@dominio.estenzione. Ogni punto separa parti non vuote e ciascuna componente del dominio deve iniziare e finire con una lettera o una cifra
    
    private final String email;
    private String nome;
    private String cognome;
    
    /**
     * @brief Crea un nuovo docente validando tutti i campi.
     *
     * L'e-mail viene memorizzata in minuscolo.
     *
     * @param[in] email e-mail istituzionale (ED2.1).
     * @param[in] nome nome (ED2.2).
     * @param[in] cognome cognome (ED2.3).
     * @post Il docente rispetta tutte le invarianti della classe.
     * @throws IllegalArgumentException se un campo è vuoto o l'e-mail non ha un
     *         formato valido; il messaggio indica campo e vincolo.
     */
    public Docente(String email, String nome, String cognome) {
        
        String emailPulita = Validatore.testoObbligatorio(email, "Email");
        if (!emailPulita.matches(FORMATO_EMAIL)) {
            throw new IllegalArgumentException ("E-mail non valida: deve avere il formato testo@dominio.estenzione.");
        }
        
        this.email=emailPulita.toLowerCase(Locale.ROOT);
        aggiorna(nome, cognome);
        
    }
    
    /** @return l'e-mail istituzionale, in minuscolo. */
    public String getEmail() {
        return email;
    }

    /** @return il nome. */
    public String getNome() {
        return nome;
    }

    /** @return il cognome. */
    public String getCognome() {
        return cognome;
    }
    
    /**
     * @brief Modifica nome e cognome; l'e-mail non si può cambiare (UC7).
     *
     * Valida entrambi i valori prima di applicarli.
     *
     * @param[in] nome nuovo nome.
     * @param[in] cognome nuovo cognome.
     * @post Se non viene lanciata eccezione, il docente ha i nuovi valori;
     *       altrimenti non è cambiato.
     * @throws IllegalArgumentException se un valore non rispetta ED2.2–ED2.3.
     */
    public void aggiorna(String nome, String cognome){
    
        String nomeValidato = Validatore.testoObbligatorio(nome, "Nome");
        String cognomeValidato =  Validatore.testoObbligatorio(cognome, "Cognome");
        
        this.nome=nomeValidato;
        this.cognome=cognomeValidato;
        
    }
    
    /**
     * @brief Dice se il cognome contiene un testo, senza distinguere maiuscole
     *        e minuscole (FI2.7).
     * @param[in] testo il testo cercato.
     * @pre `testo != null`
     * @return true se il cognome contiene il testo.
     */
    public boolean cognomeContiene(String testo){
    
        String cognome= this.cognome.toLowerCase(Locale.ROOT);
        return cognome.contains(testo.toLowerCase(Locale.ROOT));
        
    }
    
    /**
     * @brief Confronta per cognome e, a parità, per nome, ignorando maiuscole e
     *        minuscole (FI2.6).
     * @param[in] altro il docente da confrontare.
     * @pre `altro != null`
     * @return un valore negativo, zero o positivo come da contratto di
     *         Comparable.
     */
    @Override
    public int compareTo(Docente altro){
        
        int cognomeCompare= this.cognome.compareToIgnoreCase(altro.cognome);
        if(cognomeCompare != 0){
            return cognomeCompare;
        }
        else{
            return this.nome.compareToIgnoreCase(altro.nome);
        }  
    }
    
    /**
     * @brief Due docenti sono uguali se hanno la stessa e-mail.
     * @param[in] obj l'oggetto da confrontare.
     * @return true se obj è un Docente con la stessa e-mail.
     */
    @Override
    public boolean equals(Object obj){
    
        if( !(obj instanceof Docente)){
            return false;
        }
        else{
            Docente d = (Docente) obj;
            return this.email.equalsIgnoreCase(d.getEmail());
        }
    }
    
    /** @return un hash coerente con equals(), calcolato sull'e-mail. */
    @Override
    public int hashCode() {
        return this.email.hashCode()*31;
    }
    
    /**
     * @brief Testo mostrato nelle ComboBox, nelle tabelle e nei messaggi.
     * @return una stringa del tipo "Rossi Mario".
     */
    @Override
    public String toString(){
        return cognome + " " + nome;
    }
}
