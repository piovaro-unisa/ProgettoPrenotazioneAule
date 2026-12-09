/**
 * @file Archivio.java
 * @brief Archivio complessivo di aule, docenti e prenotazioni.
 * @author RaffaeleTucci
 * @version 1.1
 */
package it.unisa.diem.ids.model;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Contiene i tre elenchi e le sole operazioni che ne coinvolgono più di
 *        uno: cancellazione a cascata e ricerca delle aule disponibili.
 *
 * Non legge né scrive file (lo fa GestoreFile) e non conosce la GUI. Le
 * operazioni su un solo elenco si fanno direttamente sull'elenco ottenuto con
 * i getter, così Archivio non deve ripetere i loro metodi.
 *
 * @invariant Ogni prenotazione fa riferimento a un'aula presente in
 *            `getAule()` e a un docente presente in `getDocenti()`.
 */
public class Archivio {

    private final ElencoAule aule;
    private final ElencoDocenti docenti;
    private final ElencoPrenotazioni prenotazioni;

    /**
     * @brief Crea un archivio vuoto.
     * @param[in] orologio orologio passato a ElencoPrenotazioni.
     * @pre `orologio != null`
     * @post I tre elenchi sono vuoti.
     */
    public Archivio(Clock orologio) {
        this.aule = new ElencoAule();
        this.docenti = new ElencoDocenti();
        this.prenotazioni = new ElencoPrenotazioni(orologio);
    }

    /**
     * @brief Restituisce l'elenco delle aule.
     * @return l'elenco delle aule.
     */
    public ElencoAule getAule() {
        return aule;
    }

    /**
     * @brief Restituisce l'elenco dei docenti.
     * @return l'elenco dei docenti.
     */
    public ElencoDocenti getDocenti() {
        return docenti;
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni.
     * @return l'elenco delle prenotazioni.
     */
    public ElencoPrenotazioni getPrenotazioni() {
        return prenotazioni;
    }

    /**
     * @brief Cancella un'aula e tutte le sue prenotazioni (UC3, FI3.15).
     * @param[in] aula l'aula da cancellare.
     * @pre `aula != null`
     * @post L'aula non è più in `getAule()` e nessuna prenotazione la usa.
     * @return il numero di prenotazioni cancellate.
     */
    public int rimuoviAula(Aula aula) {
        int rimosse = prenotazioni.rimuoviPerAula(aula);
        aule.rimuovi(aula);
        return rimosse;
    }

    /**
     * @brief Cancella un docente e tutte le sue prenotazioni (UC8, FI3.15).
     * @param[in] docente il docente da cancellare.
     * @pre `docente != null`
     * @post Il docente non è più in `getDocenti()` e nessuna prenotazione lo
     *       usa.
     * @return il numero di prenotazioni cancellate.
     */
    public int rimuoviDocente(Docente docente) {
        int rimosse = prenotazioni.rimuoviPerDocente(docente);
        docenti.rimuovi(docente);
        return rimosse;
    }

    /**
     * @brief Aule libere in un intervallo e con capienza sufficiente (UC11,
     *        FI3.1).
     * @param[in] data giorno.
     * @param[in] inizio ora di inizio.
     * @param[in] fine ora di fine.
     * @param[in] capienzaMinima numero minimo di posti.
     * @pre `data`, `inizio`, `fine` non null e `capienzaMinima > 0`.
     * @return le aule con capienza almeno pari a capienzaMinima e senza
     *         prenotazioni sovrapposte all'intervallo, ordinate per codice.
     * @throws IllegalArgumentException se fine non è successiva a inizio
     *         (UC11-4a).
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine,
                                           int capienzaMinima) {
        if (!fine.isAfter(inizio)) {
            throw new IllegalArgumentException(
                 "Ora di fine non valida: deve essere successiva all'ora di inizio");
        }
        List<Aula> disponibili = new ArrayList<>();
        for (Aula aula : aule.cercaPerCapienzaMinima(capienzaMinima)) {
            if (prenotazioni.isAulaLibera(aula, data, inizio, fine)) {
                disponibili.add(aula);
            }
        }
        return disponibili;
    }
}