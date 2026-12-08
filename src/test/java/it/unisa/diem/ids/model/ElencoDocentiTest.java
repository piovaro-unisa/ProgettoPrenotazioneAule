package it.unisa.diem.ids.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ElencoDocentiTest {
    private ElencoDocenti elenco;
    private Docente marioRossi;
    private Docente annaRossi;
    private Docente lucaBianchi;

    @Before
    public void setUp() {
        elenco = new ElencoDocenti();
        marioRossi = new Docente("a@unisa.it", "Mario", "Rossi");
        annaRossi = new Docente("z@unisa.it", "Anna", "Rossi");
        lucaBianchi = new Docente("m@unisa.it", "Luca", "Bianchi");
    }

    @Test
    public void testAggiungiRendeIlDocenteReperibilePerEmail() {
        elenco.aggiungi(marioRossi);

        assertSame(marioRossi, elenco.cercaPerEmail("a@unisa.it"));
    }

    @Test
    public void testAggiungiRifiutaEmailDuplicataAncheConMaiuscole() {
        elenco.aggiungi(marioRossi);
        Docente duplicato = new Docente("A@UNISA.IT", "Sara", "Verdi");

        assertThrows(IllegalArgumentException.class, () -> elenco.aggiungi(duplicato));
        assertSame(marioRossi, elenco.cercaPerEmail("a@unisa.it"));
        assertEquals(1, elenco.getTutti().size());
    }

    @Test
    public void testRimuoviToglieSoloIlDocenteScelto() {
        elenco.aggiungi(marioRossi);
        elenco.aggiungi(lucaBianchi);

        elenco.rimuovi(marioRossi);

        assertNull(elenco.cercaPerEmail("a@unisa.it"));
        assertEquals(Collections.singletonList(lucaBianchi), elenco.getTutti());
    }

    @Test
    public void testCercaPerEmailIgnoraMaiuscoleEMinuscole() {
        elenco.aggiungi(marioRossi);

        assertSame(marioRossi, elenco.cercaPerEmail("A@UNISA.IT"));
    }

    @Test
    public void testCercaPerEmailRestituisceNullSeIlDocenteNonEsiste() {
        elenco.aggiungi(marioRossi);

        assertNull(elenco.cercaPerEmail("assente@unisa.it"));
    }

    @Test
    public void testGetTuttiRestituisceUnaListaVuotaQuandoNonCiSonoDocenti() {
        assertTrue(elenco.getTutti().isEmpty());
    }

    @Test
    public void testGetTuttiOrdinaPerCognomeEPoiPerNome() {
        elenco.aggiungi(marioRossi);
        elenco.aggiungi(annaRossi);
        elenco.aggiungi(lucaBianchi);

        assertEquals(Arrays.asList(lucaBianchi, annaRossi, marioRossi), elenco.getTutti());
    }

    @Test
    public void testGetTuttiRestituisceUnaListaNonModificabile() {
        elenco.aggiungi(marioRossi);
        List<Docente> docenti = elenco.getTutti();

        assertThrows(UnsupportedOperationException.class, () -> docenti.add(annaRossi));
    }

    @Test
    public void testCercaPerCognomeTrovaUnTestoParzialeInMaiuscolo() {
        elenco.aggiungi(marioRossi);
        elenco.aggiungi(lucaBianchi);

        assertEquals(Arrays.asList(marioRossi), elenco.cercaPerCognome("OSS"));
    }

    @Test
    public void testCercaPerCognomeOrdinaIRisultatiPerCognomeEPoiPerNome() {
        elenco.aggiungi(marioRossi);
        elenco.aggiungi(annaRossi);
        elenco.aggiungi(lucaBianchi);
        elenco.aggiungi(new Docente("s@unisa.it", "Sara", "Verde"));

        assertEquals(Arrays.asList(lucaBianchi, annaRossi, marioRossi),
                elenco.cercaPerCognome("I"));
    }

    @Test
    public void testCercaPerCognomeRestituisceUnaListaVuotaSenzaRisultati() {
        elenco.aggiungi(marioRossi);

        assertTrue(elenco.cercaPerCognome("Neri").isEmpty());
    }
}
