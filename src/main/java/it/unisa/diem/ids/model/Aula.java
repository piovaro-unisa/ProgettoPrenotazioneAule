/**
 * @file Aula.java
 * @brief Entità aula del dipartimento.
 * @author Pietro Iovaro
 * @version 1.2
 */
package it.unisa.diem.ids.model;

import java.util.Locale;
/**
 * @brief Rappresenta un'aula prenotabile (requisiti ED1.1–ED1.5).
 *
 * L'aula conosce e fa rispettare i propri vincoli: ogni modifica passa dal
 * costruttore o da aggiorna(), che validano tutti i valori prima di
 * applicarli.
 *
 * @invariant `codice` è non vuoto, alfanumerico, in maiuscolo e non cambia
 *            dopo la creazione.
 * @invariant `nome` ed `edificio` sono non vuoti e non contengono '|'.
 * @invariant `capienza > 0`.
 */
public class Aula {
    private static final String FORMATO_CODICE = "[A-Za-z0-9]+"; ///< Formato ammesso per il codice: solo lettere e cifre.

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    /**
     * @brief Crea una nuova aula validando tutti i campi.
     *
     * Il codice viene memorizzato in maiuscolo, così "a1" e "A1" sono lo stesso
     * codice.
     *
     * @param[in] codice codice identificativo alfanumerico (ED1.1).
     * @param[in] nome nome dell'aula (ED1.2).
     * @param[in] edificio edificio di appartenenza (ED1.3).
     * @param[in] piano piano; negativo per i seminterrati (ED1.4).
     * @param[in] capienza numero massimo di posti (ED1.5).
     * @post L'aula rispetta tutte le invarianti della classe.
     * @throws IllegalArgumentException se un campo non rispetta il proprio
     *         vincolo; il messaggio indica campo e vincolo.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) throws IllegalArgumentException {
        String codiceValidato = Validatore.testoObbligatorio(codice, "Codice");
        if(!codiceValidato.matches(FORMATO_CODICE)) {
            throw new IllegalArgumentException("Formato di codice invalido");
        }
        aggiorna(nome, edificio, piano, capienza);
        this.codice = codiceValidato.toUpperCase(Locale.ROOT);
    }
    /** @return il codice identificativo, in maiuscolo. */
    public String getCodice() {
        return codice;
    }

    /** @return il nome dell'aula. */
    public String getNome() {
        return nome;
    }

    /** @return l'edificio di appartenenza. */
    public String getEdificio() {
        return edificio;
    }

    /** @return il piano (negativo per i seminterrati). */
    public int getPiano() {
        return piano;
    }

    /** @return la capienza massima. */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica i dati dell'aula, tranne il codice (UC2).
     *
     * Valida tutti i nuovi valori e solo se sono tutti validi li applica: una
     * modifica rifiutata lascia l'aula esattamente com'era.
     *
     * @param[in] nome nuovo nome.
     * @param[in] edificio nuovo edificio.
     * @param[in] piano nuovo piano.
     * @param[in] capienza nuova capienza.
     * @post Se non viene lanciata eccezione, l'aula ha i nuovi valori e lo
     *       stesso codice; altrimenti l'aula non è cambiata.
     * @throws IllegalArgumentException se un valore non rispetta i vincoli
     *         ED1.2–ED1.5.
     */
    public void aggiorna(String nome, String edificio, int piano, int capienza) throws IllegalArgumentException {
        String nomeValidato = Validatore.testoObbligatorio(nome, "Nome");
        String edificioValidato =  Validatore.testoObbligatorio(edificio, "Edificio");
        if(capienza <= 0){
            throw new IllegalArgumentException("Capienza: deve essere un intero maggiore di zero.");
        }
        this.nome = nomeValidato;
        this.edificio = edificioValidato;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Dice se il nome dell'aula contiene un testo, senza distinguere
     *        maiuscole e minuscole (FI1.7).
     * @param[in] testo il testo cercato.
     * @pre `testo != null`
     * @return true se il nome contiene il testo.
     */
    public boolean nomeContiene(String testo) {
        String nome = this.nome.toUpperCase(Locale.ROOT);
        return nome.contains(testo.toUpperCase(Locale.ROOT));
    }

    /**
     * @brief Due aule sono uguali se hanno lo stesso codice.
     * @param[in] obj l'oggetto da confrontare.
     * @return true se obj è un'Aula con lo stesso codice.
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Aula)) {
            return false;
        }
        Aula a = (Aula) obj;
        return this.codice.equals(a.getCodice());
    }

    /** @return un hash coerente con equals(), calcolato sul codice. */
    @Override
    public int hashCode() {
        return 31*codice.hashCode();
    }

    /**
     * @brief Testo mostrato nelle ComboBox, nelle tabelle e nei messaggi.
     * @return una stringa del tipo "A1 - Aula Magna".
     */
    @Override
    public String toString() {
        return codice + " - " + nome;
    }
}
