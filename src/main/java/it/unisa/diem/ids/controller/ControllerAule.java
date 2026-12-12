/**
 * @file ControllerAule.java
 * @brief Controller della sezione Aule (VistaAule.fxml).
 * @author Pietro Iovaro
 * @version 3.0
 */
package it.unisa.diem.ids.controller;

import it.unisa.diem.ids.model.*;
import it.unisa.diem.ids.persistenza.*;
import it.unisa.diem.ids.view.Dialoghi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.*;

/** @brief Gestisce inserimento, modifica, cancellazione e ricerca delle aule (UC1-UC5). */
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
     * l'impiegato sceglie una riga (valore non null e in modalità MODIFICA), chiama onRigaScelta.
     * Il metodo tabella.setRowFactory() è necessario perchè se non c'era avevamo un problema che il programma
     * aggiornava la riga mentre si stava ancora selezionando.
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
            if (scelta != null && modalita == ModalitaSelezione.MODIFICA)
                onRigaScelta(scelta);
        });
        tabella.setRowFactory(vista -> {
            TableRow<Aula> riga = new TableRow<>();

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
     * Con tabella.refresh() aggiorna la view della tabella.
     * Se non ci sono aule lo scrive in lblStato (UC4-2a). Main lo chiama anche
     * quando l'utente seleziona la scheda Aule.
     */
    public void aggiorna() {
        txtRicerca.clear();
        tabella.setItems(FXCollections.observableArrayList(archivio.getAule().getTutte()));
        tabella.refresh();
        if (tabella.getItems().isEmpty()) {
            lblStato.setText("Non ci sono aule registrate.");
        }
    }
    /**
     * @brief Riporta il form allo stato iniziale, senza modificare l'archivio.
     *
     * Svuota txtCodice, txtNome, txtEdificio, txtPiano e txtCapienza, riabilita
     * txtCodice, disabilita boxModulo e annulla un'eventuale Modifica o Cancella
     * in attesa. Non scrive nulla in lblStato.
     *
     * @post `inModifica == null`, `modalita == ModalitaSelezione.NESSUNA` e
     *       boxModulo disabilitato.
     */
    private void svuotaForm() {
        inModifica = null;
        modalita = ModalitaSelezione.NESSUNA;
        txtCodice.clear();
        txtNome.clear();
        txtEdificio.clear();
        txtPiano.clear();
        txtCapienza.clear();
        txtCodice.setDisable(false);
        boxModulo.setDisable(true);
    }
    /**
     * @brief Prepara il form per una nuova aula (UC1, passi 1–2): chiama
     *        svuotaForm(), poi abilita boxModulo e porta il cursore su txtCodice.
     */
    @FXML
    private void onNuovo() {
        svuotaForm();
        boxModulo.setDisable(false);
        txtCodice.requestFocus();
        lblStato.setText("Compila i dati e premi Salva.");
    }
    /**
     * @brief Avvia la modifica (UC2, passo 1): chiama svuotaForm() per annullare
     *        un'eventuale operazione in corso; poi, se ci sono aule, imposta
     *        modalita = MODIFICA, toglie la selezione dalla tabella e chiede in
     *        lblStato di scegliere l'aula; altrimenti lo segnala con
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
        lblStato.setText("Scegli nella tabella l'aula da modificare.");
    }
    /**
     * @brief Registra il form: crea l'aula (UC1) oppure chiama
     *        inModifica.aggiorna(nome, edificio, piano, capienza) (UC2). Poi salva, aggiorna la
     *        tabella e chiama svuotaForm(). Gli errori del model vanno a
     *        Dialoghi.errore e il form resta compilato (UC1-4a, UC1-4b, UC2-4a).
     *        Se il salvataggio fallisce, la modifica in memoria viene annullata.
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
                Aula prec = new Aula(inModifica.getCodice(), inModifica.getNome(),
                        inModifica.getEdificio(), inModifica.getPiano(), inModifica.getCapienza());
                inModifica.aggiorna(txtNome.getText(), txtEdificio.getText(), piano, capienza);
                try{
                    salva();
                }catch (IOException e){
                    inModifica.aggiorna(prec.getNome(), prec.getEdificio(),
                            prec.getPiano(), prec.getCapienza());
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
     * @brief Annulla l'inserimento o la modifica in corso (UC1-3a, UC23a):
     *        chiama svuotaForm() e scrive in lblStato "Operazione annullata.".
     *        L'archivio non viene modificato.
     */
    @FXML
    private void onAnnulla() {
        svuotaForm();
        lblStato.setText("Operazione annullata.");
    }
    /**
     * @brief Avvia la cancellazione (UC3, passo 1): chiama svuotaForm() per
     *        annullare un'eventuale operazione in corso; poi, se ci sono aule,
     *        imposta modalita = CANCELLAZIONE, toglie la selezione dalla tabella e
     *        chiede in lblStato di scegliere l'aula; altrimenti lo segnala con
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
                        int capienza = convertiIntero(testo, "Capienza minima");
                        if (capienza <= 0) {
                            throw new IllegalArgumentException(
                                    "Capienza minima: inserire un intero maggiore di zero.");
                        }
                        ris = archivio.getAule().cercaPerCapienzaMinima(capienza);
                        break;

                    default:
                        ris = archivio.getAule().cercaPerNome(testo);
                }
            }
            tabella.getItems().setAll(ris);
            lblStato.setText("Risultati: " + ris.size());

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
