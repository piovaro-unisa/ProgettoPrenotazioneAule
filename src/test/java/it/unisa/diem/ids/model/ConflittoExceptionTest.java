package it.unisa.diem.ids.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class ConflittoExceptionTest {
    private Prenotazione lezione;
    private Prenotazione esame;
    private Prenotazione seminario;

    @Before
    public void setUp() {
        Aula aula = new Aula("A1", "Aula Magna", "F", 0, 30);
        Aula aula2 = new Aula("A2", "Aula Magna", "F", 0, 30);
        Docente docente = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        LocalDate data = LocalDate.of(2026, 12, 15);

        lezione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi I",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0), Prenotazione.NESSUNA_SERIE);
        esame = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Analisi II",
                data, LocalTime.of(10, 0), LocalTime.of(11, 0), Prenotazione.NESSUNA_SERIE);
        seminario = new Prenotazione(aula2, docente, TipoAttivita.SEMINARIO, "Crittografia Post-Quantum",
                data, LocalTime.of(9, 0),  LocalTime.of(10, 0), Prenotazione.NESSUNA_SERIE);
    }

    @Test
    public void testGetConflittiRestituisceTutteLePrenotazioniRicevute() {
        ConflittoException eccezione = new ConflittoException(Arrays.asList(lezione, esame));

        assertEquals(Arrays.asList(lezione, esame), eccezione.getConflitti());
    }

    @Test
    public void testGetConflittiRestituisceUnaListaNonModificabile() {
        List<Prenotazione> input = new ArrayList<>();
        input.add(lezione);
        ConflittoException eccezione = new ConflittoException(input);
        List<Prenotazione> conflitti = eccezione.getConflitti();

        assertThrows(UnsupportedOperationException.class, () -> conflitti.add(esame)); //verifica che la lista sia immutabile
    }
    @Test
    public void testGetConflittiInCasoDiOrari(){
        ConflittoException eccezione = new ConflittoException(Arrays.asList(lezione, seminario));
        assertEquals(Arrays.asList(lezione, seminario), eccezione.getConflitti());
    }
}
