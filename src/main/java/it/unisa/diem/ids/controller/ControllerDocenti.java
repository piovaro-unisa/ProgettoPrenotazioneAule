/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file ControllerDocenti.java
 * @brief Controller della sezione Docenti (VistaDocenti.fxml).
 * @version 2.0
 * @author gretamatarazzo
 */
package it.unisa.diem.ids.controller;
import it.unisa.diem.ids.model.*;
import it.unisa.diem.ids.persistenza.*;
import it.unisa.diem.ids.view.Dialoghi;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;

/**
 * @brief Gestisce i casi d'uso UC6–UC10: riceve gli eventi da
 *        VistaDocenti.fxml, chiama il model, salva e aggiorna la vista.
 * 
 * Ha la stessa struttura di ControllerAule, per i docenti. Come in UC7 e
 * UC8, l'impiegato preme prima Modifica o Cancella e poi sceglie il docente
 * nella tabella.
 */
public class ControllerDocenti {

    private static final String CRITERIO_COGNOME = "Cognome"; ///< Voce di cmbCriterio
    private static final String CRITERIO_EMAIL = "E-mail"; ///< Voce di cmbCriterio
    
    @FXML private TableView<Docente> tabella;
    @FXML private TableColumn<Docente, String> colEmail;
    @FXML private TableColumn<Docente, String> colNome;
    @FXML private TableColumn<Docente, String> colCognome;
    @FXML private ComboBox<String> cmbCriterio;
    @FXML private TextField txtRicerca;
    @FXML private TextField txtEmail;
    @FXML private TextField txtNome;
    @FXML private TextField txtCognome;
    @FXML private Label lblStato;
    @FXML private VBox boxModulo; ///< Riquadro del form: disabilitato finché non si preme Nuovo (o Modifica).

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
        colCognome.setCellValueFactory( new PropertyValueFactory<>("Cognome"));
        colNome.setCellValueFactory( new PropertyValueFactory<>("Nome"));
        colEmail.setCellValueFactory( new PropertyValueFactory<>("Email"));
        
        cmbCriterio.getItems().setAll(CRITERIO_COGNOME, CRITERIO_EMAIL);
        cmbCriterio.getSelectionModel().selectFirst();
        
        tabella.getSelectionModel().selectedItemProperty().addListener((obs, prima, scelta) -> {
            if (scelta != null && modalita == ModalitaSelezione.MODIFICA)
                onRigaScelta(scelta);
        });
        
        tabella.setRowFactory(vista -> {
            TableRow<Docente> riga = new TableRow<>();

            riga.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY
                        && modalita == ModalitaSelezione.CANCELLAZIONE
                        && !riga.isEmpty()) {
                    onRigaScelta(riga.getItem());
                }
            });

            return riga;
        });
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
        
        txtRicerca.clear();
        tabella.setItems(FXCollections.observableArrayList(archivio.getDocenti().getTutti()));
        tabella.refresh();
        if (tabella.getItems().isEmpty()) {
            lblStato.setText("Non ci sono docenti registrati.");
        }
    }
    
    /**
     * @brief Riporta il form allo stato iniziale, senza modificare l'archivio.
     *
     * Svuota txtEmail, txtNome e txtCognome, riabilita txtEmail, disabilita
     * boxModulo e annulla un'eventuale Modifica o Cancella in attesa. Non scrive
     * nulla in lblStato: il messaggio lo sceglie chi lo chiama.
     *
     * @post `inModifica == null`, `modalita == ModalitaSelezione.NESSUNA` e
     *       boxModulo disabilitato.
     */
    private void svuotaForm() {
        
        inModifica = null;
        modalita = ModalitaSelezione.NESSUNA;
        txtNome.clear();
        txtCognome.clear();
        txtEmail.clear();
        txtEmail.setDisable(false);
        boxModulo.setDisable(true);
        
    }

    /**
    * @brief Prepara il form per un nuovo docente (UC6, passi 1–2): chiama
    *        svuotaForm(), poi abilita boxModulo e porta il cursore su txtEmail.
    */
    @FXML
    private void onNuovo() {
        
        svuotaForm();
        boxModulo.setDisable(false);
        txtEmail.requestFocus();
        lblStato.setText("Compila i dati e premi Salva.");
    }

    /**
    * @brief Avvia la modifica (UC7, passo 1): chiama svuotaForm() per annullare
    *        un'eventuale operazione in corso; poi, se ci sono docenti, imposta
    *        modalita = MODIFICA, toglie la selezione dalla tabella e chiede in
    *        lblStato di scegliere il docente; altrimenti lo segnala con
    *        Dialoghi.informa.
    */
    @FXML
    private void onModifica() {
        
        svuotaForm();
        
        if (tabella.getItems().isEmpty()) {
            Dialoghi.informa("Nessuna voce da modificare.");
            return;
        }
        
        modalita = ModalitaSelezione.MODIFICA;
        tabella.getSelectionModel().clearSelection();
        tabella.requestFocus();
        lblStato.setText("Scegli nella tabella il docente da modificare.");
    }

    /**
    * @brief Registra il form: crea il docente (UC6) oppure chiama
    *        inModifica.aggiorna(nome, cognome) (UC7). Poi salva, aggiorna la
    *        tabella e chiama svuotaForm(). Gli errori del model vanno a
    *        Dialoghi.errore e il form resta compilato (UC6-4a, UC6-4b, UC7-4a).
    *        Se il salvataggio fallisce, la modifica in memoria viene annullata.
    */
    @FXML
    private void onSalva() {
        
        if(boxModulo.isDisable()) {
            return;
        }
        
        try{
            if(inModifica == null) {
                Docente docente = new Docente(txtEmail.getText(), txtNome.getText(), txtCognome.getText());
                archivio.getDocenti().aggiungi(docente);
                try{
                    salva();
                }catch (IOException e){
                    archivio.getDocenti().rimuovi(docente);
                    throw e;
                }
            } else {
                Docente prec = new Docente(inModifica.getEmail(), inModifica.getNome(), inModifica.getCognome());
                inModifica.aggiorna(txtNome.getText(), txtCognome.getText());
                try{
                    salva();
                }catch (IOException e){
                    inModifica.aggiorna(prec.getNome(), prec.getCognome());
                    throw e;
                }
            }
            
            aggiorna();
            svuotaForm();
            lblStato.setText("Dati salvati.");
            
        }catch (IllegalArgumentException e){
            Dialoghi.errore(e.getMessage());
        }catch (IOException e){
            Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
        }
    }

    /**
    * @brief Annulla l'inserimento o la modifica in corso (UC6-3a, UC7-3a):
    *        chiama svuotaForm() e scrive in lblStato "Operazione annullata.".
    *        L'archivio non viene modificato.
    */
    @FXML
    private void onAnnulla() {
        svuotaForm();
        lblStato.setText("Operazione annullata.");
    }

    /**
    * @brief Avvia la cancellazione (UC8, passo 1): chiama svuotaForm() per
    *        annullare un'eventuale operazione in corso; poi, se ci sono docenti,
    *        imposta modalita = CANCELLAZIONE, toglie la selezione dalla tabella e
    *        chiede in lblStato di scegliere il docente; altrimenti lo segnala con
    *        Dialoghi.informa.
    */
    @FXML
    private void onCancella() {
        
        svuotaForm();
        
        if(tabella.getItems().isEmpty()) {
            Dialoghi.informa("Nessuna voce da cancellare.");
            return;
        }
        
        modalita = ModalitaSelezione.CANCELLAZIONE;
        tabella.getSelectionModel().clearSelection();
        tabella.requestFocus();
        lblStato.setText("Scegli nella tabella il docente da cancellare.");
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
        
        ModalitaSelezione azione = modalita;
        modalita = ModalitaSelezione.NESSUNA;
        
        if(azione == ModalitaSelezione.MODIFICA) {
            
            inModifica = docente;
            txtEmail.setText(docente.getEmail());
            txtNome.setText(docente.getNome());
            txtCognome.setText(docente.getCognome());
            txtEmail.setDisable(true);
            boxModulo.setDisable(false);
            lblStato.setText("Aggiorna i dati e premi Salva.");
        } else if(azione == ModalitaSelezione.CANCELLAZIONE) {
            
            List<Prenotazione> associate = archivio.getPrenotazioni().filtraPerDocente(docente);
            
            if(!Dialoghi.conferma("Cancellare " + docente + " e le prenotazioni associate (" + associate.size() + ")?")){
                lblStato.setText("Cancellazione annullata.");
                return;
            }
            
            int rimosse = archivio.rimuoviDocente(docente);
            
            try{
                salva();
                aggiorna();
                lblStato.setText("Cancellazione completata. Prenotazioni rimosse: " + rimosse);
            } catch(IOException e){
                archivio.getDocenti().aggiungi(docente);
                
                for (Prenotazione p : associate) {
                    archivio.getPrenotazioni().aggiungiDaArchivio(p);
                }
                
                lblStato.setText("Cancellazione annullata.");
                Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
            }
        }
    }

    /**
     * @brief Ricerca per cognome o per e-mail secondo cmbCriterio (UC10). Se
     *        non ci sono risultati lo segnala (UC10-2a).
     */
    @FXML
    private void onCerca() {
        
        String testo = txtRicerca.getText().trim();
    
        List<Docente> risultato;
        if(testo.isEmpty()){
            risultato = archivio.getDocenti().getTutti();
        } else {
            if (cmbCriterio.getValue().equalsIgnoreCase(CRITERIO_EMAIL)) {
                    
                Docente docente = archivio.getDocenti().cercaPerEmail(testo);
                risultato = new ArrayList<>();
                if(docente != null) {
                    risultato.add(docente);
                }
                    
            } else {
                risultato = archivio.getDocenti().cercaPerCognome(testo);
            }
        }
            
        tabella.getItems().setAll(risultato);
        lblStato.setText("Risulati: " + risultato.size());

        if(risultato.isEmpty()) {
            Dialoghi.informa("Nessun docente corrisponde alla ricerca");
        }
    }

    /** @brief Torna all'elenco completo dei docenti. */
    @FXML
    private void onMostraTutte() {
        aggiorna();
        lblStato.setText("Elenco completo");
    }

    /** @brief Salva l'archivio; un'IOException va a Dialoghi.errore (FI4.3). */
    private void salva() throws IOException{
        gestoreFile.salva(archivio);
    }
}
