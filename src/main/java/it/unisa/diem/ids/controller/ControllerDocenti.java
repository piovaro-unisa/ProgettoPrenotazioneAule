/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file ControllerDocenti.java
 * @brief Controller della sezione Docenti (VistaDocenti.fxml).
 * @version 1.0
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.controller;
import it.unisa.diem.ids.model.*;
import it.unisa.diem.ids.persistenza.*;
import javafx.fxml.FXML;
import javafx.scene.*;

/**
 * @brief Gestisce i casi d'uso UC6–UC10: riceve gli eventi da
 *        VistaDocenti.fxml, chiama il model, salva e aggiorna la vista.
 */
public class ControllerDocenti {

    private static final String CRITERIO_COGNOME = "Cognome"; ///< Voce di cambio criterio.
    private static final String CRITERIO_EMAIL = "E-mail"; ///< Voce di cambio criterio.

    private Archivio archivio;
    private GestoreFile gestoreFile;
    private Docente inModifica; ///< Docente in modifica nel form; null se il form è in modalità "Nuovo".
    private ModalitaSelezione modalita = ModalitaSelezione.NESSUNA; ///< Operazione in attesa che l'impiegato scelga una riga della tabella.

    /**
     * @brief Inizializzazione chiamata da FXMLLoader: colonne, voci di
     *        cmbCriterio e listener sulla selezione della tabella, che chiama
     *        onRigaScelta quando l'impiegato sceglie una riga.
     */
    @FXML
    private void initialize() {
        //da implementare
    }

    /**
     * @brief Collega il controller ai dati; chiamato da Main.
     * @param[in] archivio l'archivio dell'applicazione.
     * @param[in] gestoreFile il gestore usato per salvare.
     * @pre parametri non null.
     * @post La tabella mostra tutti i docenti.
     */
    public void setModel(Archivio archivio, GestoreFile gestoreFile) {
        this.archivio = archivio;
        this.gestoreFile = gestoreFile;
        aggiorna();
    }

    /**
     * @brief Ricarica la tabella; l'elenco arriva già ordinato per cognome e
     *        nome da getTutti() (UC9). Se è vuoto lo segnala (UC9-2a).
     */
    public void aggiorna() {
        //da implementare
    }

    /**
     * @brief Prepara il form per un nuovo docente (UC6, passi 1–2): annulla
     *        un'operazione in attesa (modalita = NESSUNA), svuota i campi,
     *        abilita boxModulo e txtEmail, inModifica = null.
     */
    @FXML
    private void onNuovo() {
        //da implementare
    }

    /**
     * @brief Avvia la modifica (UC7, passo 1): se ci sono docenti imposta
     *        modalita = MODIFICA, toglie la selezione dalla tabella e chiede
     *        in lblStato di scegliere il docente; altrimenti lo segnala con
     *        Dialoghi.informa.
     */
    @FXML
    private void onModifica() {
        //da implementare
    }

    /**
     * @brief Registra il form: crea il docente (UC6) oppure chiama
     *        inModifica.aggiorna(nome, cognome) (UC7). Poi salva e aggiorna.
     *        Gli errori del model vanno a Dialoghi.errore (UC6-4a, UC6-4b,
     *        UC7-4a).
     */
    @FXML
    private void onSalva() {
        //da implementare
    }

    /**
     * @brief Svuota il form, disabilita boxModulo e annulla un'operazione in
     *        attesa (modalita = NESSUNA), senza modificare l'archivio (UC6-3a,
     *        UC7-3a).
     */
    @FXML
    private void onAnnulla() {
        //da implementare
    }

    /**
     * @brief Avvia la cancellazione (UC8, passo 1): se ci sono docenti imposta
     *        modalita = CANCELLAZIONE, toglie la selezione dalla tabella e
     *        chiede in lblStato di scegliere il docente; altrimenti lo segnala
     *        con Dialoghi.informa.
     */
    @FXML
    private void onCancella() {
        //da implementare
    }

    /**
     * @brief Esegue l'operazione in attesa sul docente scelto nella tabella;
     *        chiamato dal listener di selezione.
     *
     * - modalita = MODIFICA (UC7, passo 2): copia nel form i dati del
     *   docente, abilita boxModulo, disabilita txtEmail e imposta inModifica.
     * - modalita = CANCELLAZIONE (UC8, passi 2–4): chiede conferma indicando
     *   il docente e il numero di prenotazioni (filtraPerDocente(d).size());
     *   se l'impiegato conferma chiama archivio.rimuoviDocente(d), salva e
     *   aggiorna.
     * - modalita = NESSUNA: la riga resta solo selezionata.
     * In tutti i casi riporta modalita a NESSUNA.
     *
     * @param[in] docente il docente scelto.
     * @pre `docente != null`
     */
    private void onRigaScelta(Docente docente) {
        //da implementare
    }

    /**
     * @brief Ricerca per cognome o per e-mail secondo cmbCriterio (UC10). Se
     *        non ci sono risultati lo segnala (UC10-2a).
     */
    @FXML
    private void onCerca() {
        //da implementare
    }

    /** @brief Torna all'elenco completo dei docenti. */
    @FXML
    private void onMostraTutte() {
        //da implementare
    }

    /** @brief Salva l'archivio; un'IOException va a Dialoghi.errore (FI4.3). */
    private void salva() {
        //da implementare
    }
}
