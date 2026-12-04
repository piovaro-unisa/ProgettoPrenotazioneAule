/**
 * @file ElencoPrenotazioni.java
 * @brief Insieme delle prenotazioni e regole su conflitti e ricorrenze.
 * @author rosaleporace
 * @version 1.0.2
 */
package it.unisa.diem.ids.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * @brief Gestisce tutte le prenotazioni: inserimento singolo e ricorrente
 *        senza sovrapposizioni, cancellazioni, ordinamento e filtri
 *        (requisiti FI3).
 *
 * L'orologio è passato nel costruttore: nel programma è quello di sistema,
 * nei test JUnit un Clock.fixed(...), così i controlli su "data passata" e
 * "occorrenza già iniziata" danno risultati ripetibili (NF10).
 *
 * @invariant Non esistono due prenotazioni in conflitto tra loro (NF7):
 *            per ogni coppia p, q con p != q vale `!p.isInConflittoCon(q)`.
 * @invariant `prossimoIdSerie` è maggiore di ogni idSerie presente.
 */
public class ElencoPrenotazioni {
    public static final int GIORNI_MINIMI_SERIE = 7; ///<Distanza minima tra la prima data e la data di termine di una serie (ED3.6).

    private final List<Prenotazione> prenotazioni = new ArrayList<>();
    private final Clock orologio;
    private int prossimoIdSerie = 1;

    /**
     * @brief Crea un elenco vuoto.
     * @param[in] orologio l'orologio usato per stabilire "adesso".
     * @pre `orologio != null`
     * @post L'elenco è vuoto e `prossimoIdSerie == 1`.
     */
    public ElencoPrenotazioni(Clock orologio) {
        this.orologio = orologio;
    }

    /**
     * @brief Inserisce una prenotazione singola (UC12 con UC14).
     *
     * Crea la prenotazione, controlla che la data non sia passata e cerca i
     * conflitti con quelle già registrate.
     *
     * @param[in] aula aula da prenotare.
     * @param[in] docente docente responsabile.
     * @param[in] tipo tipo di attività.
     * @param[in] denominazione denominazione dell'attività.
     * @param[in] data giorno.
     * @param[in] inizio ora di inizio.
     * @param[in] fine ora di fine.
     * @pre parametri non null.
     * @post Se non viene lanciata eccezione la prenotazione è registrata;
     *       altrimenti l'elenco non è cambiato.
     * @throws IllegalArgumentException se i campi non sono validi o se la data
     *         è precedente a oggi (FI3.9).
     * @throws ConflittoException se l'aula o il docente sono già impegnati
     *         (FI3.4, FI3.5); l'eccezione contiene i conflitti (FI3.7).
     */
    public void inserisciSingola(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                                 LocalDate data, LocalTime inizio, LocalTime fine) throws ConflittoException {
        //Da implementare, c'è bisogno di implementare prima trovaConflitti
        // Ciao Rosa sono Greta mentre vedevo la dipendenza con la classe ConflittoException
        //ho visto che mi serviva di questa classe, pensavo mi servisse trovaConfliti
        //in realtà serve a te come nel seguente esempio:
        //Prenotazione candidata = new Prenotazione(aula, docente, tipo, denominazione,
        //                                   data, inizio, fine, Prenotazione.NESSUNA_SERIE);
        //List<Prenotazione> conflitti = trovaConflitti(candidata);  
        //if (!conflitti.isEmpty()) {
            //throw new ConflittoException(conflitti); ///< a me in ConflittoException arriva questo
        //}
        //prenotazioni.add(candidata);
    }

    /**
     * @brief Inserisce una serie settimanale (UC12 con UC13 e UC14).
     *
     * Controlla che la data di termine sia almeno GIORNI_MINIMI_SERIE giorni
     * dopo la prima data, genera un'occorrenza per settimana (stesso giorno
     * della settimana e stesso orario) fino alla data di termine inclusa, con
     * un nuovo idSerie, e raccoglie i conflitti di tutte le occorrenze.
     * Basta un conflitto per rifiutare l'intera serie (FI3.6).
     *
     * @param[in] aula aula da prenotare.
     * @param[in] docente docente responsabile.
     * @param[in] tipo tipo di attività.
     * @param[in] denominazione denominazione dell'attività.
     * @param[in] data giorno della prima occorrenza.
     * @param[in] inizio ora di inizio.
     * @param[in] fine ora di fine.
     * @param[in] dataTermine ultimo giorno in cui può cadere un'occorrenza.
     * @pre parametri non null.
     * @post Se non viene lanciata eccezione tutte le occorrenze sono
     *       registrate con lo stesso idSerie; altrimenti l'elenco non è
     *       cambiato (tutto o niente).
     * @throws IllegalArgumentException se i campi non sono validi, se la prima
     *         data è passata o se dataTermine non rispetta ED3.6.
     * @throws ConflittoException se almeno un'occorrenza è in conflitto;
     *         contiene i conflitti di tutte le occorrenze.
     */
    public void inserisciRicorrente(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
                                    LocalDate data, LocalTime inizio, LocalTime fine,
                                    LocalDate dataTermine) throws ConflittoException {
        //Da implementare
    }

    /**
     * @brief Prenotazioni già registrate in conflitto con una candidata (UC14).
     * @param[in] candidata la prenotazione da verificare (non ancora registrata).
     * @pre `candidata != null`
     * @return le prenotazioni in conflitto (lista vuota se nessuna).
     */
    public List<Prenotazione> trovaConflitti(Prenotazione candidata) {
        //Da implementare
    }

    /**
     * @brief Dice se un'aula è libera in un intervallo (FI3.1).
     * @param[in] aula l'aula da controllare.
     * @param[in] data giorno.
     * @param[in] inizio ora di inizio.
     * @param[in] fine ora di fine.
     * @pre parametri non null e `fine` successiva a `inizio`.
     * @return true se nessuna prenotazione dell'aula si sovrappone
     *         all'intervallo.
     */
    public boolean isAulaLibera(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        //Da implementare
    }

    /**
     * @brief Dice se una prenotazione è già iniziata (UC16-2b).
     * @param[in] prenotazione la prenotazione da controllare.
     * @pre `prenotazione != null`
     * @return true se il suo inizio non è successivo a `LocalDateTime.now(orologio)`.
     */
    public boolean isIniziata(Prenotazione prenotazione) {
        //Da implementare
    }

    /**
     * @brief Cancella una singola occorrenza, anche se fa parte di una serie
     *        (FI3.12).
     * @param[in] prenotazione la prenotazione da cancellare.
     * @pre `prenotazione != null`
     * @post La prenotazione non è più nell'elenco; le altre occorrenze della
     *       serie restano.
     */
    public void rimuovi(Prenotazione prenotazione) {
        //Da implementare
    }

    /**
     * @brief Conta le occorrenze future di una serie a partire da una
     *        prenotazione (messaggio di avviso di UC17).
     * @param[in] prenotazione l'occorrenza selezionata.
     * @pre `prenotazione != null && prenotazione.isRicorrente()`
     * @return il numero di occorrenze con lo stesso idSerie e inizio uguale o
     *         successivo a quello di prenotazione (compresa prenotazione).
     */
    public int contaOccorrenzeFuture(Prenotazione prenotazione) {
        //Da implementare
    }

    /**
     * @brief Cancella le occorrenze future di una serie (FI3.13).
     * @param[in] prenotazione l'occorrenza da cui partire (compresa).
     * @pre `prenotazione != null && prenotazione.isRicorrente()`
     * @post Le occorrenze della serie con inizio uguale o successivo a quello
     *       di prenotazione non ci sono più; quelle precedenti sono invariate.
     * @return il numero di occorrenze cancellate.
     */
    public int rimuoviOccorrenzeFuture(Prenotazione prenotazione) {
        //Da implementare
    }

    /**
     * @brief Elenco completo delle prenotazioni (FI3.10).
     * @return una nuova lista ordinata per data e ora di inizio.
     */
    public List<Prenotazione> getTutte() {
        //Da implementare
    }

    /**
     * @brief Prenotazioni di un'aula (FI3.11).
     * @param[in] aula l'aula.
     * @pre `aula != null`
     * @return una nuova lista ordinata per data e ora di inizio.
     */
    public List<Prenotazione> filtraPerAula(Aula aula) {
        //Da implementare
    }

    /**
     * @brief Prenotazioni di un docente (FI3.11).
     * @param[in] docente il docente.
     * @pre `docente != null`
     * @return una nuova lista ordinata per data e ora di inizio.
     */
    public List<Prenotazione> filtraPerDocente(Docente docente) {
        //Da implementare
    }

    /**
     * @brief Cancella tutte le prenotazioni di un'aula (FI3.15).
     * @param[in] aula l'aula.
     * @pre `aula != null`
     * @post `filtraPerAula(aula).isEmpty()`
     * @return il numero di prenotazioni cancellate.
     */
    public int rimuoviPerAula(Aula aula) {
        //Da implementare
    }

    /**
     * @brief Cancella tutte le prenotazioni di un docente (FI3.15).
     * @param[in] docente il docente.
     * @pre `docente != null`
     * @post `filtraPerDocente(docente).isEmpty()`
     * @return il numero di prenotazioni cancellate.
     */
    public int rimuoviPerDocente(Docente docente) {
        //Da implementare
    }

    /**
     * @brief Aggiunge una prenotazione letta dal file dell'archivio (UC18).
     *
     * A differenza di inserisciSingola non controlla le date passate: nel file
     * ci sono anche prenotazioni già svolte. Aggiorna prossimoIdSerie perché
     * sia maggiore di ogni idSerie letto.
     *
     * @param[in] prenotazione la prenotazione letta.
     * @pre `prenotazione != null`
     * @post La prenotazione è registrata e `prossimoIdSerie > prenotazione.getIdSerie()`.
     * @throws IllegalArgumentException se è in conflitto con una prenotazione
     *         già caricata (il file è corrotto).
     */
    public void aggiungiDaArchivio(Prenotazione prenotazione) {
        //Da implementare
    }

    /**
     * @brief Genera le occorrenze settimanali di una serie (UC13).
     * @return una occorrenza per ogni settimana, da data a dataTermine inclusa.
     */
    private List<Prenotazione> generaOccorrenze(Aula aula, Docente docente, TipoAttivita tipo,
                                                String denominazione, LocalDate data, LocalTime inizio,
                                                LocalTime fine, LocalDate dataTermine, int idSerie) {
       //Da implementare
    }

    /**
     * @brief Ciclo di selezione comune a filtra*, rimuovi* e conta* (DRY).
     * @param[in] criterio la condizione che una prenotazione deve soddisfare.
     * @return una nuova lista, ordinata, delle prenotazioni che la soddisfano.
     */
    private List<Prenotazione> filtra(Predicate<Prenotazione> criterio) {
        //Da implementare
    }
}
