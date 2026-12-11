/**
 * @file Main.java
 * @brief Punto di avvio dell'applicazione JavaFX.
 * @version 1.1
 * @author gretamatarazzo
 */

package it.unisa.diem.ids.controller;
import it.unisa.diem.ids.model.Archivio;
import it.unisa.diem.ids.persistenza.GestoreFile;
import it.unisa.diem.ids.view.Dialoghi;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import java.net.URL;
import java.time.Clock;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * @brief Avvia l'applicazione (UC18): crea il model, carica le tre viste FXML e
 *        collega i controller.
 *
 * Sta nel package controller perché è il controller dell'avvio: è l'unica
 * classe che conosce insieme model, view e controller.
 */
public class Main extends Application {
    
    private static final String FILE_ARCHIVIO = "archivio.txt"; ///<File dell'archivio, creato nella cartella da cui si avvia il programma (ED4.1).
    private static final String PERCORSO_VISTE = "/it/unisa/diem/ids/view/"; ///<Cartella delle viste dentro src/main/resources.
    private static final String TITOLO = "Prenotazione aule"; ///<Titolo della finestra principale.
    private static final int LARGHEZZA = 1100; ///< Larghezza iniziale della finestra, in pixel.
    private static final int ALTEZZA = 800; ///< Altezza iniziale della finestra, in pixel.

    /**
     * @brief Crea e mostra la finestra principale.
     *
     * 1. Crea Archivio(Clock.systemDefaultZone()) e GestoreFile(FILE_ARCHIVIO)
     *    e chiama carica(). Se lancia IOException: Dialoghi.errore(...),
     *    Platform.exit() e return, senza salvare nulla (FI4.4, UC18-3a).
     * 2. Carica VistaAule.fxml, VistaDocenti.fxml e VistaPrenotazioni.fxml con
     *    caricaVista e chiama setModel(archivio, gestoreFile) su ogni
     *    controller.
     * 3. Crea un TabPane con le schede Aule, Docenti, Prenotazioni (IU1.1).
     *    Aggiunge un listener a getSelectionModel().selectedItemProperty() che
     *    chiama aggiorna() del controller della scheda selezionata.
     * 4. Imposta Scene e titolo e mostra lo Stage.
     *
     * @param[in] stage la finestra principale fornita da JavaFX.
     * @throws Exception se una vista FXML non può essere caricata.
     */
    @Override
    public void start(Stage stage) throws Exception {
        // 1. Model e persistenza
        Archivio archivio = new Archivio(Clock.systemDefaultZone());
        GestoreFile gestoreFile = new GestoreFile(FILE_ARCHIVIO);
        try {
            gestoreFile.carica(archivio);
        } catch (IOException e) {
            Dialoghi.errore("L'archivio non è leggibile e non verrà modificato.\n" + e.getMessage());
            Platform.exit();
            return;
        }

        // 2. Viste e controller
        FXMLLoader loaderAule = caricaVista("VistaAule.fxml");
        ControllerAule controllerAule = loaderAule.getController();
        controllerAule.setModel(archivio, gestoreFile);

        FXMLLoader loaderDocenti = caricaVista("VistaDocenti.fxml");
        ControllerDocenti controllerDocenti = loaderDocenti.getController();
        controllerDocenti.setModel(archivio, gestoreFile);

        FXMLLoader loaderPrenotazioni = caricaVista("VistaPrenotazioni.fxml");
        ControllerPrenotazioni controllerPrenotazioni = loaderPrenotazioni.getController();
        controllerPrenotazioni.setModel(archivio, gestoreFile);

        // 3. Schede
        Parent vistaAule = loaderAule.getRoot();
        Parent vistaDocenti = loaderDocenti.getRoot();
        Parent vistaPrenotazioni = loaderPrenotazioni.getRoot();

        Tab tabAule = new Tab("Aule", vistaAule);
        Tab tabDocenti = new Tab("Docenti", vistaDocenti);
        Tab tabPrenotazioni = new Tab("Prenotazioni", vistaPrenotazioni);
        
        TabPane schede = new TabPane(tabAule, tabDocenti, tabPrenotazioni);
        
        schede.setStyle(
                "-fx-base: #EBDAC0;" +
                        "-fx-background: #F5ECDE;" +
                        "-fx-background-color: #F5ECDE;" +
                        "-fx-control-inner-background: #FFFAF1;" +
                        "-fx-control-inner-background-alt: #F8EEDD;" +
                        "-fx-accent: #24584A;" +
                        "-fx-focus-color: #C45131;" +
                        "-fx-faint-focus-color: rgba(196, 81, 49, 0.18);"
        );
        
        schede.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        schede.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            if (nuova == tabAule) {
                controllerAule.aggiorna();
            } else if (nuova == tabDocenti) {
                controllerDocenti.aggiorna();
            } else if (nuova == tabPrenotazioni) {
                controllerPrenotazioni.aggiorna();
            }
        });

        // 4. Finestra
        stage.setScene(new Scene(schede, LARGHEZZA, ALTEZZA));
        stage.setTitle(TITOLO);
        stage.show();
    }

    /**
     * @brief Carica una vista FXML.
     *
     * new FXMLLoader(getClass().getResource(PERCORSO_VISTE + nomeFile)), poi
     * load(). Restituisce il loader, da cui si ottengono getRoot() e
     * getController(). Le tre viste si caricano allo stesso modo (DRY).
     *
     * @param[in] nomeFile nome del file, es. "VistaAule.fxml".
     * @return il loader dopo load().
     * @throws IOException se il file non esiste o non è valido.
     */
    private FXMLLoader caricaVista(String nomeFile) throws IOException {
        
        URL posizione = getClass().getResource(PERCORSO_VISTE + nomeFile);
        
        if (posizione == null) {
            throw new IOException("Vista non trovata: " + PERCORSO_VISTE + nomeFile);
        }
        
        FXMLLoader loader = new FXMLLoader(posizione);
        loader.load();
        return loader;
    }
    
    /**
     * @brief Avvia JavaFX.
     * @param[in] args argomenti da riga di comando, passati a launch();
     *            l'applicazione non ne usa nessuno, ma aggiunti per convenzione
     *            JavaFX e per far si che la JVM riconosca il main come punto
     *            di avvio
     */
    public static void main(String[] args) {
        launch(args);
    }
}
