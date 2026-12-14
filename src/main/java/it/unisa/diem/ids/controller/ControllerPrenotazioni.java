/**
 * @file ControllerPrenotazioni.java
 * @brief Controller della sezione Prenotazioni (VistaPrenotazioni.fxml).
 * @author RaffaeleTucci
 * @version 2.3
 */
package it.unisa.diem.ids.controller;

import it.unisa.diem.ids.model.Archivio;
import it.unisa.diem.ids.model.Aula;
import it.unisa.diem.ids.model.ConflittoException;
import it.unisa.diem.ids.model.Docente;
import it.unisa.diem.ids.model.Prenotazione;
import it.unisa.diem.ids.model.TipoAttivita;
import it.unisa.diem.ids.persistenza.GestoreFile;
import it.unisa.diem.ids.view.Dialoghi;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;

/**
 * @brief Gestisce i casi d'uso UC11–UC17: visualizzazione e filtri,
 *        ricerca delle aule libere, inserimento singolo e ricorrente,
 *        cancellazione singola e delle occorrenze future.
 *
 * Conflitti, ricorrenze e cancellazioni sono implementati nel model
 * (ElencoPrenotazioni, Archivio); qui si leggono i selettori, si chiamano i
 * metodi del model e si mostrano esiti e conflitti. Come nelle sezioni Aule
 * e Docenti, per cancellare l'impiegato preme prima Cancella e poi sceglie la
 * prenotazione nella tabella.
 */
public class ControllerPrenotazioni {

    private static final int MINUTI_TRA_ORARI = 30; ///< Intervallo tra gli orari proposti in cmbInizio e cmbFine.
    private static final LocalTime PRIMO_ORARIO = LocalTime.of(8, 0); ///< Primo orario proposto.
    private static final LocalTime ULTIMO_ORARIO = LocalTime.of(20, 0); ///< Ultimo orario proposto.

    @FXML private ComboBox<Aula> cmbFiltroAula;
    @FXML private ComboBox<Docente> cmbFiltroDocente;

    @FXML private TableView<Prenotazione> tabella;
    @FXML private TableColumn<Prenotazione, LocalDate> colData;
    @FXML private TableColumn<Prenotazione, LocalTime> colInizio;
    @FXML private TableColumn<Prenotazione, LocalTime> colFine;
    @FXML private TableColumn<Prenotazione, Aula> colAula;
    @FXML private TableColumn<Prenotazione, Docente> colDocente;
    @FXML private TableColumn<Prenotazione, TipoAttivita> colTipo;
    @FXML private TableColumn<Prenotazione, String> colDenominazione;

    @FXML private VBox boxModulo;
    @FXML private DatePicker dpData;
    @FXML private ComboBox<LocalTime> cmbInizio;
    @FXML private ComboBox<LocalTime> cmbFine;
    @FXML private Spinner<Integer> spnCapienza;
    @FXML private ListView<Aula> lstAuleLibere;

    @FXML private ComboBox<Docente> cmbDocente;
    @FXML private ComboBox<TipoAttivita> cmbTipo;
    @FXML private ComboBox<String> cmbDenominazione;
    @FXML private CheckBox chkRicorrente;
    @FXML private DatePicker dpTermine;
    @FXML private Button btnPrenota;

    @FXML private Label lblStato;
    
    private Archivio archivio;
    private GestoreFile gestoreFile;
    private ModalitaSelezione modalita = ModalitaSelezione.NESSUNA; ///< Operazione in attesa che l'impiegato scelga una riga: in questa sezione solo NESSUNA o CANCELLAZIONE, perché le prenotazioni non si modificano.

    /**
     * @brief Inizializzazione chiamata da FXMLLoader.
     *
     * Collega le colonne ai getter di Prenotazione, riempie cmbTipo con
     * TipoAttivita.values(), cmbInizio e cmbFine con gli orari da PRIMO_ORARIO
     * a ULTIMO_ORARIO, e imposta spnCapienza con minimo 1. Binding:
     * - dpTermine disabilitato se chkRicorrente non è selezionato;
     * - btnPrenota disabilitato finché non si sceglie un'aula in lstAuleLibere.
     * Aggiunge infine un listener alla selezione della tabella che chiama
     * onRigaScelta quando l'impiegato sceglie una prenotazione.
     */
    @FXML
    private void initialize() {
        colData.setCellValueFactory(new PropertyValueFactory<>("data"));
        colInizio.setCellValueFactory(new PropertyValueFactory<>("oraInizio"));
        colFine.setCellValueFactory(new PropertyValueFactory<>("oraFine"));
        colAula.setCellValueFactory(new PropertyValueFactory<>("aula"));
        colDocente.setCellValueFactory(new PropertyValueFactory<>("docente"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colDenominazione.setCellValueFactory(new PropertyValueFactory<>("denominazione"));

        cmbTipo.getItems().setAll(TipoAttivita.values());

        List<LocalTime> orari = new ArrayList<>();
        for (LocalTime ora = PRIMO_ORARIO; !ora.isAfter(ULTIMO_ORARIO); ora = ora.plusMinutes(MINUTI_TRA_ORARI)) {
            orari.add(ora);
        }
        cmbInizio.getItems().setAll(orari);
        cmbFine.getItems().setAll(orari);

        spnCapienza.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, Integer.MAX_VALUE, 1));

        dpTermine.disableProperty().bind(chkRicorrente.selectedProperty().not());
        btnPrenota.disableProperty().bind(lstAuleLibere.getSelectionModel().selectedItemProperty().isNull());

        dpData.valueProperty().addListener((obs, vecchia, nuova) -> lstAuleLibere.getItems().clear());
        cmbInizio.valueProperty().addListener((obs, vecchia, nuova) -> lstAuleLibere.getItems().clear());
        cmbFine.valueProperty().addListener((obs, vecchia, nuova) -> lstAuleLibere.getItems().clear());
        spnCapienza.getEditor().textProperty().addListener((obs, vecchia, nuova) -> lstAuleLibere.getItems().clear());
        
        tabella.setRowFactory(vista -> {
            TableRow<Prenotazione> riga = new TableRow<>();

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
     * @post Tabella e selettori mostrano i dati dell'archivio.
     */
    public void setModel(Archivio archivio, GestoreFile gestoreFile) {
        this.archivio = archivio;
        this.gestoreFile = gestoreFile;
        aggiorna();
    }

    /**
     * @brief Ricarica la tabella (UC15) e le voci di cmbFiltroAula,
     *        cmbFiltroDocente, cmbDocente e cmbDenominazione, perché aule e
     *        docenti possono essere cambiati nelle altre schede. Se non ci sono
     *        prenotazioni lo segnala (UC15-2a).
     */
    public void aggiorna() {
        List<Aula> aule = archivio.getAule().getTutte();
        List<Docente> docenti = archivio.getDocenti().getTutti();
        List<Prenotazione> tutte = archivio.getPrenotazioni().getTutte();

        cmbFiltroAula.setValue(null);
        cmbFiltroAula.getItems().setAll(aule);

        cmbFiltroDocente.setValue(null);
        cmbFiltroDocente.getItems().setAll(docenti);
        lstAuleLibere.getItems().clear();
        cmbDocente.setValue(null);
        cmbDocente.getItems().setAll(docenti);
        
        Set<String> denominazioni = new TreeSet<>();
        for (Prenotazione p : tutte) {
            denominazioni.add(p.getDenominazione());
        }
        cmbDenominazione.getItems().setAll(denominazioni);

        tabella.setItems(FXCollections.observableArrayList(tutte));
        tabella.refresh();
        if (tutte.isEmpty()) {
            lblStato.setText("Non ci sono prenotazioni registrate.");
        }
    }
    
    /**
    * @brief Riporta il form della prenotazione allo stato iniziale, senza
    *        modificare l'archivio.
    *
    * Svuota dpData, cmbInizio, cmbFine, lstAuleLibere, cmbDocente, cmbTipo,
    * cmbDenominazione e dpTermine, toglie la spunta da chkRicorrente, riporta
    * spnCapienza al valore minimo, disabilita boxModulo e annulla un'eventuale
    * cancellazione in attesa. Non scrive nulla in lblStato.
    *
    * @post `modalita == ModalitaSelezione.NESSUNA` e boxModulo disabilitato.
    */
    private void svuotaForm() {
        modalita = ModalitaSelezione.NESSUNA;
        dpData.setValue(null);
        cmbInizio.setValue(null);
        cmbFine.setValue(null);
        spnCapienza.getValueFactory().setValue(1);
        spnCapienza.getEditor().setText("1");
        lstAuleLibere.getItems().clear();
        cmbDocente.setValue(null);
        cmbTipo.setValue(null);
        cmbDenominazione.setValue(null);
        cmbDenominazione.getEditor().clear();
        chkRicorrente.setSelected(false);
        dpTermine.setValue(null);
        boxModulo.setDisable(true);
    }

    /**
     * @brief Mostra solo le prenotazioni dell'aula o del docente scelti,
     *        nello stesso ordine (UC15 passi 3–4, FI3.11). Se non ce ne sono
     *        lo segnala (UC15-4a).
     */
    @FXML
    private void onFiltra() {
        Aula aula = cmbFiltroAula.getValue();
        Docente docente = cmbFiltroDocente.getValue();

        List<Prenotazione> risultato;
        if (aula == null && docente == null) {
            risultato = archivio.getPrenotazioni().getTutte();
        } else if (aula != null && docente == null) {
            risultato = archivio.getPrenotazioni().filtraPerAula(aula);
        } else if (aula == null) {
            risultato = archivio.getPrenotazioni().filtraPerDocente(docente);
        } else {
            risultato = new ArrayList<>();
            for (Prenotazione p : archivio.getPrenotazioni().filtraPerAula(aula)) {
                if (p.getDocente().equals(docente)) {
                    risultato.add(p);
                }
            }
        }

        tabella.setItems(FXCollections.observableArrayList(risultato));
        tabella.refresh();
        lblStato.setText("Risultati: " + risultato.size());

        if (risultato.isEmpty()) {
            Dialoghi.informa("Nessuna prenotazione corrisponde al filtro.");
        }
    }

    /**
     * @brief Svuota i filtri e mostra l'elenco completo (UC15-3a).
     */
    @FXML
    private void onRimuoviFiltro() {
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        aggiorna();
        if (!tabella.getItems().isEmpty()) {
            lblStato.setText("Elenco completo.");
        }
    }

    /**
     * @brief Prepara il form per una nuova prenotazione (UC12 passo 1, IU1.2).
     *
     * chiama svuotaForm(), poi abilita boxModulo e imposta dpData alla data 
     * di oggi (UC12 passo 1)
     */
    @FXML
    private void onNuovo() {
        svuotaForm();
        boxModulo.setDisable(false);
        dpData.setValue(LocalDate.now());
        lblStato.setText("Scegli data, fascia oraria e capienza, poi cerca le aule libere.");
    }

    /**
     * @brief Cerca le aule libere (UC11, IU2.1).
     *
     * Chiama archivio.cercaAuleDisponibili(data, inizio, fine, capienza) e
     * mette il risultato in lstAuleLibere. Se un selettore è vuoto o la fine
     * non segue l'inizio mostra l'errore (UC11-4a); se non ci sono aule libere
     * lo segnala (UC11-5a).
     */
    @FXML
    private void onCercaLibere() {
        try {
            LocalDate data = dpData.getValue();
            LocalTime inizio = cmbInizio.getValue();
            LocalTime fine = cmbFine.getValue();

            if (data == null) {
                throw new IllegalArgumentException("Data non valida: selezionare una data.");
            }
            if (inizio == null) {
                throw new IllegalArgumentException("Ora di inizio non valida: selezionare un orario.");
            }
            if (fine == null) {
                throw new IllegalArgumentException("Ora di fine non valida: selezionare un orario.");
            }

            int capienza = leggiCapienza();
            List<Aula> libere = archivio.cercaAuleDisponibili(data, inizio, fine, capienza);
            lstAuleLibere.setItems(FXCollections.observableArrayList(libere));

            if (libere.isEmpty()) {
                lblStato.setText("Nessuna aula disponibile.");
                Dialoghi.informa("Nessuna aula disponibile per la fascia oraria e la capienza richieste.");
            } else {
                lblStato.setText("Aule libere trovate: " + libere.size() + ". Scegli un'aula e completa i dati.");
            }
        } catch (IllegalArgumentException e) {
            Dialoghi.errore(e.getMessage());
        }
    }

    /**
     * @brief Registra la prenotazione (UC12, con UC13 e UC14).
     *
     * Se chkRicorrente è selezionato chiama inserisciRicorrente con la data di
     * dpTermine, altrimenti inserisciSingola. Se va a buon fine salva,
     * aggiorna, chiama svuotaForm() e mostra un riepilogo in lblStato (UC12-7) 
     * Una ConflittoException va a Dialoghi.mostraConflitti(e.getConflitti())
     * (UC12-6a); una IllegalArgumentException va a Dialoghi.errore 
     * (UC12-5a, UC12-5b, UC13-4a, UC13-4b).
     */
    @FXML
    private void onPrenota() {
        if (boxModulo.isDisable()) {
            return;
        }

        try {
            Aula aula = lstAuleLibere.getSelectionModel().getSelectedItem();
            LocalDate data = dpData.getValue();
            LocalTime inizio = cmbInizio.getValue();
            LocalTime fine = cmbFine.getValue();
            Docente docente = cmbDocente.getValue();
            TipoAttivita tipo = cmbTipo.getValue();
            String denominazione = cmbDenominazione.getEditor().getText();

            if (aula == null || archivio.getAule().cercaPerCodice(aula.getCodice()) != aula) {
                throw new IllegalArgumentException("Aula non valida: selezionare un'aula libera.");
            }
            if (data == null) {
                throw new IllegalArgumentException("Data non valida: selezionare una data.");
            }
            if (inizio == null) {
                throw new IllegalArgumentException("Ora di inizio non valida: selezionare un orario.");
            }
            if (fine == null) {
                throw new IllegalArgumentException("Ora di fine non valida: selezionare un orario.");
            }
            if (docente == null || archivio.getDocenti().cercaPerEmail(docente.getEmail()) != docente) {
                throw new IllegalArgumentException("Docente non valido: selezionare un docente.");
            }
            if (tipo == null) {
                throw new IllegalArgumentException("Tipo di attività non valido: selezionare un tipo.");
            }

            List<Prenotazione> prima = archivio.getPrenotazioni().getTutte();
            boolean ricorrente = chkRicorrente.isSelected();

            if (ricorrente) {
                LocalDate dataTermine = dpTermine.getValue();
                if (dataTermine == null) {
                    throw new IllegalArgumentException("Data di termine non valida: selezionare una data.");
                }
                archivio.getPrenotazioni().inserisciRicorrente(
                        aula, docente, tipo, denominazione, data, inizio, fine, dataTermine);
            } else {
                archivio.getPrenotazioni().inserisciSingola(
                        aula, docente, tipo, denominazione, data, inizio, fine);
            }

            List<Prenotazione> aggiunte = new ArrayList<>();
            for (Prenotazione p : archivio.getPrenotazioni().getTutte()) {
                if (!prima.contains(p)) {
                    aggiunte.add(p);
                }
            }

            try {
                salva();
            } catch (IOException e) {
                for (Prenotazione p : aggiunte) {
                    archivio.getPrenotazioni().rimuovi(p);
                }
                throw e;
            }

            aggiorna();
            svuotaForm();
            if (ricorrente) {
                lblStato.setText("Serie registrata (" + aggiunte.size() + " occorrenze) per " + aula + ".");
            } else {
                lblStato.setText("Prenotazione registrata: " + aula + ", " + data + " " + inizio + "-" + fine + ".");
            }
        } catch (ConflittoException e) {
            Dialoghi.mostraConflitti(e.getConflitti());
        } catch (IllegalArgumentException e) {
            Dialoghi.errore(e.getMessage());
        } catch (IOException e) {
            Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
        }
    }

    /**
     * @brief chiama svuotaForm() e scrive in lblStato "Operazione annullata." 
     * (UC12-4b)
     */
    @FXML
    private void onAnnulla() {
        svuotaForm();
        lblStato.setText("Operazione annullata.");
    }

    /**
     * @brief Avvia la cancellazione: l'impiegato ha premuto Cancella e ora
     *        deve scegliere la prenotazione nella tabella (UC16, passo 1).
     *
     * Se la tabella è vuota lo segnala con Dialoghi.informa. Altrimenti chiama 
     * svuotaForm() per annullare un'eventuale operazione in corso e scrive in
     * lblStato "Scegli nella tabella la prenotazione da cancellare".
     */
    @FXML
    private void onCancella() {
        svuotaForm();
        if (tabella.getItems().isEmpty()) {
            Dialoghi.informa("Nessuna prenotazione da cancellare.");
            return;
        }
        modalita = ModalitaSelezione.CANCELLAZIONE;
        tabella.getSelectionModel().clearSelection();
        tabella.requestFocus();
        lblStato.setText("Scegli nella tabella la prenotazione da cancellare.");
    }

    /**
     * @brief Cancella la prenotazione scelta, se è in attesa una
     *        cancellazione (UC16, UC17); chiamato dal listener di selezione.
     *
     * Con modalita = CANCELLAZIONE: se la prenotazione è ricorrente e non
     * ancora iniziata (isIniziata) chiede Dialoghi.chiediSceltaSerie()
     * (UC16-2a); altrimenti propone solo la cancellazione singola (UC16-2b).
     * Chiede poi conferma, indicando per le occorrenze future il numero
     * restituito da contaOccorrenzeFuture (UC17-2), e chiama rimuovi oppure
     * rimuoviOccorrenzeFuture. Infine salva e aggiorna. Con modalita = NESSUNA
     * la riga resta solo selezionata. In tutti i casi riporta modalita a
     * NESSUNA.
     *
     * @param[in] prenotazione la prenotazione scelta.
     * @pre `prenotazione != null`
     */
    private void onRigaScelta(Prenotazione prenotazione) {
        ModalitaSelezione azione = modalita;
        modalita = ModalitaSelezione.NESSUNA;

        if (azione != ModalitaSelezione.CANCELLAZIONE) {
            return;
        }

        Dialoghi.SceltaSerie scelta = Dialoghi.SceltaSerie.SOLO_QUESTA;
        if (prenotazione.isRicorrente() && !archivio.getPrenotazioni().isIniziata(prenotazione)
                && archivio.getPrenotazioni().contaOccorrenzeFuture(prenotazione) > 1) {
            scelta = Dialoghi.chiediSceltaSerie();
            if (scelta == Dialoghi.SceltaSerie.ANNULLA) {
                lblStato.setText("Cancellazione annullata.");
                return;
            }
        }

        if (scelta == Dialoghi.SceltaSerie.TUTTE_FUTURE) {
            int daCancellare = archivio.getPrenotazioni().contaOccorrenzeFuture(prenotazione);
            if (!Dialoghi.conferma("Cancellare questa prenotazione e le successive della serie ("
                    + daCancellare + " occorrenze)?\n" + prenotazione)) {
                lblStato.setText("Cancellazione annullata.");
                return;
            }

            List<Prenotazione> backup = new ArrayList<>();
            for (Prenotazione p : archivio.getPrenotazioni().getTutte()) {
                if (p.getIdSerie() == prenotazione.getIdSerie()
                        && !p.getInizio().isBefore(prenotazione.getInizio())) {
                    backup.add(p);
                }
            }

            int rimosse = archivio.getPrenotazioni().rimuoviOccorrenzeFuture(prenotazione);
            try {
                salva();
                aggiorna();
                lblStato.setText("Cancellazione completata. Occorrenze rimosse: " + rimosse + ".");
            } catch (IOException e) {
                for (Prenotazione p : backup) {
                    archivio.getPrenotazioni().aggiungiDaArchivio(p);
                }
                lblStato.setText("Cancellazione annullata.");
                Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
            }
        } else {
            if (!Dialoghi.conferma("Cancellare la prenotazione?\n" + prenotazione)) {
                lblStato.setText("Cancellazione annullata.");
                return;
            }

            archivio.getPrenotazioni().rimuovi(prenotazione);
            try {
                salva();
                aggiorna();
                lblStato.setText("Prenotazione cancellata.");
            } catch (IOException e) {
                archivio.getPrenotazioni().aggiungiDaArchivio(prenotazione);
                lblStato.setText("Cancellazione annullata.");
                Dialoghi.errore("Impossibile salvare l'archivio: " + e.getMessage());
            }
        }
    }
    
    /**
     * @brief Legge e valida la capienza minima inserita in spnCapienza.
     * @return un intero strettamente positivo.
     * @throws IllegalArgumentException se il testo non è un intero positivo.
     */
    private int leggiCapienza() {
        String testo = spnCapienza.getEditor().getText();
        int capienza;
        try {
            capienza = Integer.parseInt(testo.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Capienza minima non valida: inserire un numero intero positivo.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("Capienza minima non valida: deve essere maggiore di zero.");
        }
        spnCapienza.getValueFactory().setValue(capienza);
        return capienza;
    }
    
    /**
     * @brief Salva l'archivio; un'IOException va a Dialoghi.errore (FI4.3).
     */
    private void salva() throws IOException {
        gestoreFile.salva(archivio);
    }
}