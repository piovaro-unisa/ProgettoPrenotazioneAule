/**
 * @file ElencoPrenotazioni.java
 * @brief Insieme delle prenotazioni e regole su conflitti e ricorrenze.
 * @author rosaleporace
 * @version 1.3
 */
package it.unisa.diem.ids.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.time.LocalDateTime;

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
       Prenotazione candidata = new Prenotazione(aula, docente, tipo, denominazione,
                data, inizio, fine, Prenotazione.NESSUNA_SERIE);
        if (data.isBefore(LocalDate.now(orologio))) {
            throw new IllegalArgumentException("Data non valida: non può precedere la data attuale");
        }
        List<Prenotazione> conflitti = trovaConflitti(candidata);
        if (!conflitti.isEmpty()) {
            throw new ConflittoException(conflitti);
        }
        prenotazioni.add(candidata);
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
        if (data.isBefore(LocalDate.now(orologio))) {
            throw new IllegalArgumentException("Data non valida: non può precedere la data attuale");
        }
        if (dataTermine.isBefore(data.plusDays(GIORNI_MINIMI_SERIE))) {
            throw new IllegalArgumentException("Data di termine non valida: deve distare almeno 7 giorni dalla prima occorrenza");
        }
        if (prossimoIdSerie == Integer.MAX_VALUE) {
            throw new IllegalStateException("Identificativi di serie esauriti");
        }

        List<Prenotazione> occorrenze = generaOccorrenze(aula, docente, tipo,
                denominazione, data, inizio, fine, dataTermine, prossimoIdSerie);
        List<Prenotazione> conflitti = new ArrayList<>();
        for (Prenotazione candidata : occorrenze) {
            conflitti.addAll(trovaConflitti(candidata));
        }
        if (!conflitti.isEmpty()) {
            throw new ConflittoException(conflitti);
        }

        prenotazioni.addAll(occorrenze);
        prossimoIdSerie++;
    }

    /**
     * @brief Prenotazioni già registrate in conflitto con una candidata (UC14).
     * @param[in] candidata la prenotazione da verificare (non ancora registrata).
     * @pre `candidata != null`
     * @return le prenotazioni in conflitto (lista vuota se nessuna).
     */
    public List<Prenotazione> trovaConflitti(Prenotazione candidata) {
         return filtra(p -> candidata.isInConflittoCon(p));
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
       for (Prenotazione p : prenotazioni) {
            if (p.getAula().equals(aula) && p.siSovrappone(data, inizio, fine)) {
                return false;
            }
        }
        return true;
    }

    /**
     * @brief Dice se una prenotazione è già iniziata (UC16-2b).
     * @param[in] prenotazione la prenotazione da controllare.
     * @pre `prenotazione != null`
     * @return true se il suo inizio non è successivo a `LocalDateTime.now(orologio)`.
     */
    public boolean isIniziata(Prenotazione prenotazione) {
        return !prenotazione.getInizio().isAfter(LocalDateTime.now(orologio));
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
        prenotazioni.remove(prenotazione);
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
        return filtra(p -> p.getIdSerie() == prenotazione.getIdSerie()
                && !p.getInizio().isBefore(prenotazione.getInizio())).size();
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
        List<Prenotazione> daRimuovere = filtra(p -> p.getIdSerie() == prenotazione.getIdSerie()
                && !p.getInizio().isBefore(prenotazione.getInizio()));
        prenotazioni.removeAll(daRimuovere);
        return daRimuovere.size();
    }

    /**
     * @brief Elenco completo delle prenotazioni (FI3.10).
     * @return una nuova lista ordinata per data e ora di inizio.
     */
    public List<Prenotazione> getTutte() {
         return filtra(p -> true);
    }

    /**
     * @brief Prenotazioni di un'aula (FI3.11).
     * @param[in] aula l'aula.
     * @pre `aula != null`
     * @return una nuova lista ordinata per data e ora di inizio.
     */
    public List<Prenotazione> filtraPerAula(Aula aula) {
        return filtra(p -> p.getAula().equals(aula));
    }

    /**
     * @brief Prenotazioni di un docente (FI3.11).
     * @param[in] docente il docente.
     * @pre `docente != null`
     * @return una nuova lista ordinata per data e ora di inizio.
     */
    public List<Prenotazione> filtraPerDocente(Docente docente) {
        return filtra(p -> p.getDocente().equals(docente));
    }

    /**
     * @brief Cancella tutte le prenotazioni di un'aula (FI3.15).
     * @param[in] aula l'aula.
     * @pre `aula != null`
     * @post `filtraPerAula(aula).isEmpty()`
     * @return il numero di prenotazioni cancellate.
     */
    public int rimuoviPerAula(Aula aula) {
        List<Prenotazione> daRimuovere = filtraPerAula(aula);
        prenotazioni.removeAll(daRimuovere);
        return daRimuovere.size();
    }

    /**
     * @brief Cancella tutte le prenotazioni di un docente (FI3.15).
     * @param[in] docente il docente.
     * @pre `docente != null`
     * @post `filtraPerDocente(docente).isEmpty()`
     * @return il numero di prenotazioni cancellate.
     */
    public int rimuoviPerDocente(Docente docente) {
        List<Prenotazione> daRimuovere = filtraPerDocente(docente);
        prenotazioni.removeAll(daRimuovere);
        return daRimuovere.size();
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
        if (!trovaConflitti(prenotazione).isEmpty()) {
            throw new IllegalArgumentException("Prenotazione non valida: sovrapposizione con una prenotazione già caricata");
        }
        if (prenotazione.getIdSerie() == Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Identificativo di serie non valido: non permette di generare un identificativo successivo");
        }
        
        if (prenotazione.isRicorrente()) {
            // Basta confrontare una delle occorrenze già verificate.
            // Sono ammesse settimane mancanti dopo una cancellazione singola.
            for (Prenotazione p : prenotazioni) {
                if (p.getIdSerie() != prenotazione.getIdSerie()) {
                    continue;
                }
                if (!p.getAula().equals(prenotazione.getAula())
                        || !p.getDocente().equals(prenotazione.getDocente())
                        || p.getTipo() != prenotazione.getTipo()
                        || !p.getDenominazione().equals(prenotazione.getDenominazione())
                        || p.getData().getDayOfWeek() != prenotazione.getData().getDayOfWeek()
                        || !p.getOraInizio().equals(prenotazione.getOraInizio())
                        || !p.getOraFine().equals(prenotazione.getOraFine())) {
                    throw new IllegalArgumentException("Serie incoerente: " + p.getIdSerie());
                }
                break;
            }
        }
        
        
        prenotazioni.add(prenotazione);
        if (prenotazione.getIdSerie() >= prossimoIdSerie) {
            prossimoIdSerie = prenotazione.getIdSerie() + 1;
        }
    }

    /**
     * @brief Genera le occorrenze settimanali di una serie (UC13).
     * @return una occorrenza per ogni settimana, da data a dataTermine inclusa.
     */
    private List<Prenotazione> generaOccorrenze(Aula aula, Docente docente, TipoAttivita tipo,
                                                String denominazione, LocalDate data, LocalTime inizio,
                                                LocalTime fine, LocalDate dataTermine, int idSerie) {
        List<Prenotazione> occorrenze = new ArrayList<>();
        LocalDate giorno = data;
        while (!giorno.isAfter(dataTermine)) {
            occorrenze.add(new Prenotazione(aula, docente, tipo, denominazione,
                    giorno, inizio, fine, idSerie));
            // Non si genera una data oltre il termine della serie.
            if (giorno.isAfter(dataTermine.minusWeeks(1))) {
                break;
            }
            giorno = giorno.plusWeeks(1);
        }
        return occorrenze;
    }

    /**
     * @brief Ciclo di selezione comune a filtra*, rimuovi* e conta* (DRY).
     * @param[in] criterio la condizione che una prenotazione deve soddisfare.
     * @return una nuova lista, ordinata, delle prenotazioni che la soddisfano.
     */
    private List<Prenotazione> filtra(Predicate<Prenotazione> criterio) {
        List<Prenotazione> risultato = new ArrayList<>();
        for (Prenotazione p : prenotazioni) {
            if (criterio.test(p)) {
                risultato.add(p);
            }
        }
        risultato.sort((p1, p2) -> p1.compareTo(p2));
        return risultato;
    }
}
