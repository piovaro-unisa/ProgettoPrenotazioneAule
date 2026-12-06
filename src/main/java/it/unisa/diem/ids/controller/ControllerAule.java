/**
 * @file ControllerAule.java
 * @brief Controller della sezione Aule (VistaAule.fxml).
 * @author Pietro Iovaro
 * @version 1.2
 */
package it.unisa.diem.ids.controller;

import it.unisa.diem.ids.model.*;
import it.unisa.diem.ids.persistenza.*;
import it.unisa.diem.ids.view.Dialoghi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.*;

public class ControllerAule {
    private static final String CRITERIO_NOME = "Nome"; ///< Voce del cambio criterio del nome
    private static final String CRITERIO_CODICE = "Codice"; ///< Voce del cambio criterio del codice
    private static final String CRITERIO_CAPIENZA = "Capienza minima"; ///< Voce del cambio criterio della capienza

    @FXML
    private TableView<Aula> tabella;
    @FXML
    private ComboBox<String> cmbCriterio;
    @FXML
    private TextField txtRicerca;
    @FXML
    private TableColumn<Aula, String> colCodice;
    @FXML
    private TableColumn<Aula, String> colNome;
    @FXML
    private TableColumn<Aula, String> colEdificio;
    @FXML
    private TableColumn<Aula, String> colPiano;
    @FXML
    private TableColumn<Aula, String> colCapienza;
    @FXML
    private VBox boxModulo;
    @FXML
    private TextField txtCodice;
    @FXML
    private TextField txtNome;
    @FXML
    private TextField txtEdificio;
    @FXML
    private TextField txtPiano;
    @FXML
    private TextField txtCapienza;
    @FXML
    private Label lblStato;

    private Archivio archivio;
    private GestoreFile gestoreFile;
    private Aula inModifica; ///< Aula in modifica nel form; null se il form è in modalità "Nuovo".
    private ModalitaSelezione modalita = ModalitaSelezione.NESSUNA;///< Operazione in attesa che l'impiegato scelga una riga della tabella.

    /**
     * @brief Inizializzazione chiamata da FXMLLoader dopo il caricamento della
     *        vista.
     *
     * Collega le colonne ai getter di Aula (PropertyValueFactory("codice"),
     * ...) e riempie cmbCriterio. Aggiunge un listener a
     * tabella.getSelectionModel().selectedItemProperty() che, quando
     * l'impiegato sceglie una riga (valore non null), chiama onRigaScelta.
     */
    @FXML
    private void initialize() {
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        cmbCriterio.getItems().setAll(CRITERIO_NOME, CRITERIO_CODICE, CRITERIO_CAPIENZA);
        cmbCriterio.getSelectionModel().selectFirst();
        tabella.getSelectionModel().selectedItemProperty().addListener((obs, prima, scelta) -> {
            if (scelta != null)
                onRigaScelta(scelta);
        });
    }
    /**
     * @brief Collega il controller ai dati; chiamato da Main dopo il
     *        caricamento della vista.
     * @param[in] archivio l'archivio dell'applicazione.
     * @param[in] gestoreFile il gestore usato per salvare dopo ogni modifica.
     * @pre parametri non null.
     * @post La tabella mostra tutte le aule.
     */
    public void setModel(Archivio archivio, GestoreFile gestoreFile) {
        this.archivio = archivio;
        this.gestoreFile = gestoreFile;
        aggiorna();
    }
    /**
     * @brief Ricarica la tabella con tutte le aule (UC4).
     *
     * Usa FXCollections.observableArrayList(archivio.getAule().getTutte()).
     * Se non ci sono aule lo scrive in lblStato (UC4-2a). Main lo chiama anche
     * quando l'utente seleziona la scheda Aule.
     */
    public void aggiorna() {
        txtRicerca.clear();
        tabella.setItems(FXCollections.observableArrayList(archivio.getAule().getTutte()));
        if (tabella.getItems().isEmpty()) {
            lblStato.setText("Non ci sono aule registrate.");
        }
    }
    /**
     * @brief Prepara il form per una nuova aula (UC1, passi 1–2).
     *
     * Annulla un'eventuale Modifica o Cancella in attesa (modalita =
     * NESSUNA), svuota i campi, abilita boxModulo e txtCodice e imposta
     * inModifica a null.
     */
    @FXML
    private void onNuovo() {
        onAnnulla();
        boxModulo.setDisable(false);
        txtCodice.requestFocus();
        lblStato.setText("Compila i dati e premi Salva.");
    }
    /**
     * @brief Avvia la modifica: l'impiegato ha premuto Modifica e ora deve
     *        scegliere l'aula nella tabella (UC2, passo 1).
     *
     * Se non ci sono aule lo segnala con Dialoghi.informa. Altrimenti imposta
     * modalita = MODIFICA, toglie la selezione dalla tabella (così anche la
     * riga già evidenziata si può scegliere) e scrive in lblStato "Scegli
     * nella tabella l'aula da modificare". Il form viene compilato da
     * onRigaScelta.
     */
    @FXML
    private void onModifica() {
        onAnnulla();
        if (tabella.getItems().isEmpty()) {
            Dialoghi.informa("Nessuna voce da modificare.");
            return;
        }
        modalita = ModalitaSelezione.MODIFICA;
        tabella.getSelectionModel().clearSelection();
        tabella.requestFocus();
        lblStato.setText("Scegli nella tabella l'aula da modificare.");
    }
    /**
     * @brief Registra il form (UC1 passi 3–5, UC2 passi 3–5).
     *
     * Converte piano e capienza con convertiIntero. Se inModifica è null crea
     * l'aula e la aggiunge all'elenco, altrimenti chiama inModifica.aggiorna(...).
     * Poi salva, aggiorna la tabella, svuota il form e disabilita boxModulo.
     * Se il model lancia
     * IllegalArgumentException mostra il messaggio con Dialoghi.errore e
     * lascia il form compilato (UC1-4a, UC1-4b, UC2-4a).
     */
    @FXML
    private void onSalva() {
        if(boxModulo.isDisable()) {
            return;
        }
        try{
            int piano = convertiIntero(txtPiano.getText(), "Piano");
            int capienza = convertiIntero(txtCapienza.getText(), "Capienza");
            if(inModifica == null) {
                Aula aula = new Aula(txtCodice.getText(), txtNome.getText(), txtEdificio.getText(), piano, capienza);
                archivio.getAule().aggiungi(aula);
                try{
                    salva();
                }catch (IOException e){
                    archivio.getAule().rimuovi(aula);
                    throw e;
                }
            } else {
                Aula prec = new Aula(inModifica.getCodice(), inModifica.getNome(), inModifica.getEdificio(), piano, capienza);
                inModifica.aggiorna(txtNome.getText(), txtEdificio.getText(), piano, capienza);
                try{
                    salva();
                }catch (IOException e){
                    inModifica.aggiorna(prec.getNome(), prec.getEdificio(), piano, capienza);
                    throw e;
                }
            }
            aggiorna();
            onAnnulla();
            lblStato.setText("Dati salvati.");
        }catch (IllegalArgumentException e){
            Dialoghi.errore(e.getMessage());
        }catch (IOException e){
            Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
        }
    }
    /**
     * @brief Svuota il form, disabilita boxModulo e annulla un'eventuale
     *        Modifica o Cancella in attesa (modalita = NESSUNA), senza
     *        modificare l'archivio (UC1-3a, UC2-3a).
     */
    @FXML
    private void onAnnulla() {
        inModifica = null;
        modalita = ModalitaSelezione.NESSUNA;
        txtCodice.clear();
        txtNome.clear();
        txtEdificio.clear();
        txtPiano.clear();
        txtCapienza.clear();
        txtCodice.setDisable(false);
        boxModulo.setDisable(true);
        lblStato.setText("Operazione annullata.");
    }
    /**
     * @brief Avvia la cancellazione: l'impiegato ha premuto Cancella e ora
     *        deve scegliere l'aula nella tabella (UC3, passo 1).
     *
     * Se non ci sono aule lo segnala con Dialoghi.informa. Altrimenti imposta
     * modalita = CANCELLAZIONE, toglie la selezione dalla tabella e scrive in
     * lblStato "Scegli nella tabella l'aula da cancellare". La cancellazione
     * avviene in onRigaScelta.
     */
    @FXML
    private void onCancella() {
        onAnnulla();
        if(tabella.getItems().isEmpty()) {
            Dialoghi.informa("Nessuna voce da cancellare.");
            return;
        }
        modalita = ModalitaSelezione.CANCELLAZIONE;
        tabella.getSelectionModel().clearSelection();
        tabella.requestFocus();
        lblStato.setText("Scegli nella tabella l'aula da cancellare.");
    }
    /**
     * @brief Esegue l'operazione in attesa sull'aula scelta nella tabella.
     *
     * Chiamato dal listener di selezione impostato in initialize().
     * - modalita = MODIFICA (UC2, passo 2): copia nel form i dati dell'aula,
     *   abilita boxModulo, disabilita txtCodice perché il codice non si può
     *   modificare, e imposta inModifica = aula.
     * - modalita = CANCELLAZIONE (UC3, passi 2–4): conta le prenotazioni
     *   dell'aula con archivio.getPrenotazioni().filtraPerAula(aula).size() e
     *   chiede conferma con Dialoghi.conferma, indicando l'aula e il numero di
     *   prenotazioni (UC3-2, UC3-2a). Se l'impiegato conferma chiama
     *   archivio.rimuoviAula(aula), salva e aggiorna; se annulla non cambia
     *   nulla (UC3-3a).
     * - modalita = NESSUNA: la riga resta solo selezionata.
     * In tutti i casi riporta modalita a NESSUNA.
     *
     * @param[in] aula l'aula scelta.
     * @pre `aula != null`
     */
    private void onRigaScelta(Aula aula) {
        ModalitaSelezione azione = modalita;
        modalita = ModalitaSelezione.NESSUNA;
        if(azione == ModalitaSelezione.MODIFICA) {
            inModifica = aula;
            txtCodice.setText(aula.getCodice());
            txtNome.setText(aula.getNome());
            txtEdificio.setText(aula.getEdificio());
            txtPiano.setText(Integer.toString(aula.getPiano()));
            txtCapienza.setText(Integer.toString(aula.getCapienza()));
            txtCodice.setDisable(true);
            boxModulo.setDisable(false);
            lblStato.setText("Aggiorna i dati e premi Salva.");
        } else if(azione == ModalitaSelezione.CANCELLAZIONE) {
            List<Prenotazione> associate = archivio.getPrenotazioni().filtraPerAula(aula);
            if(!Dialoghi.conferma("Cancellare " + aula + " e " +
                    "le prenotazioni associate (" + associate.size() + ")?")){
                lblStato.setText("Cancellazione annullata.");
                return;
            }
            int rimosse = archivio.rimuoviAula(aula);
            try{
                salva();
                aggiorna();
                lblStato.setText("Cancellazione completata. Prenotazioni rimosse: " + rimosse);
            } catch(IOException e){
                archivio.getAule().aggiungi(aula);
                for (Prenotazione p : associate) {
                    archivio.getPrenotazioni().aggiungiDaArchivio(p);
                }
                lblStato.setText("Cancellazione annullata.");
                Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
            }
        }
    }
    /**
     * @brief Esegue la ricerca scelta in cmbCriterio (UC5).
     *
     * Chiama cercaPerNome, cercaPerCodice o cercaPerCapienzaMinima. Se la
     * capienza non è un intero positivo mostra l'errore (UC5-1a); se non ci
     * sono risultati lo segnala con Dialoghi.informa (UC5-2a).
     */
    @FXML
    private void onCerca() {
        String testo = txtRicerca.getText().trim();
        try{
            List<Aula> ris;
            if(testo.isEmpty()){
                ris = archivio.getAule().getTutte();
            } else {
                switch (cmbCriterio.getValue()) {
                    case CRITERIO_CODICE:
                        Aula aula = archivio.getAule().cercaPerCodice(testo);
                        ris = new ArrayList<>();
                        if(aula != null) {
                            ris.add(aula);
                        }
                        break;

                    case CRITERIO_CAPIENZA:
                        int capienza = convertiIntero(txtCapienza.getText(), "Capienza");
                        ris = archivio.getAule().cercaPerCapienzaMinima(capienza);
                        break;

                    default:
                        ris = archivio.getAule().cercaPerNome(testo);
                }
            }
            tabella.getItems().setAll(ris);
            lblStato.setText("Risulati: " + ris.size());

            if(ris.isEmpty()) {
                Dialoghi.informa("Nessuna aula corrisponde alla ricerca");
            }
        } catch(IllegalArgumentException e){
            Dialoghi.errore(e.getMessage());
        }
    }

    /**
     * @brief Torna all'elenco completo delle aule.
     */
    @FXML
    private void onMostraTutte() {
        aggiorna();
        lblStato.setText("Elenco completo");
    }

    /**
     * @brief Converte il testo di un campo in intero.
     * @param[in] testo il testo del campo.
     * @param[in] nomeCampo il nome del campo per il messaggio.
     * @return il valore intero.
     * @throws IllegalArgumentException "<nomeCampo> non valido: deve essere un
     *         numero intero".
     */
    private int convertiIntero(String testo, String nomeCampo) throws IllegalArgumentException {
        try{
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException e){
            throw new IllegalArgumentException(nomeCampo + ": inserire un numero intero");
        }
    }

    /**
     * @brief Salva l'archivio dopo una modifica (FI4.3).
     *
     * Chiama gestoreFile.salva(archivio); se viene lanciata IOException viene rilanciata al chiamante
     * (Necessario gestire l'eccezione)
     * @throws IOException il chiamante ripristina i dati e mostra il messaggio
     */
    private void salva() throws IOException {
        gestoreFile.salva(archivio);
    }
}
