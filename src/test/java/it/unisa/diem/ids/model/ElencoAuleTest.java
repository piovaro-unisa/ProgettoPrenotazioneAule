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

public class ElencoAuleTest {
    private ElencoAule elenco;
    private Aula aula1;
    private Aula aula2;
    private Aula aula3;

    @Before
    public void setUp() {
        elenco = new ElencoAule();
        aula1 = new Aula("A1", "Laboratorio reti", "F", 0, 29);
        aula2 = new Aula("A2", "Aula Magna", "F", 0, 30);
        aula3 = new Aula("A3", "Laboratorio sistemi", "F", 0, 31);
    }

    @Test
    public void testAggiungiRendeLAulaReperibilePerCodice() {
        elenco.aggiungi(aula1);

        assertSame(aula1, elenco.cercaPerCodice("A1"));
    }

    @Test
    public void testAggiungiRifiutaUnCodiceDuplicatoEConservaLAulaOriginale() {
        elenco.aggiungi(aula1);
        Aula duplicata = new Aula("A1", "Altra aula", "F", 0, 50);

        assertThrows(IllegalArgumentException.class, () -> elenco.aggiungi(duplicata));
        assertSame(aula1, elenco.cercaPerCodice("A1"));
        assertEquals(1, elenco.getTutte().size());
    }

    @Test
    public void testAggiungiRifiutaUnCodiceDuplicatoAncheSeMinuscolo() {
        elenco.aggiungi(aula1);
        Aula duplicata = new Aula("a1", "Altra aula", "F", 0, 50);

        assertThrows(IllegalArgumentException.class, () -> elenco.aggiungi(duplicata));
        assertSame(aula1, elenco.cercaPerCodice("A1"));
        assertEquals(1, elenco.getTutte().size());
    }

    @Test
    public void testRimuoviToglieSoloLAulaScelta() {
        elenco.aggiungi(aula1);
        elenco.aggiungi(aula2);

        elenco.rimuovi(aula1);

        assertNull(elenco.cercaPerCodice("A1"));
        assertEquals(Collections.singletonList(aula2), elenco.getTutte());
    }

    @Test
    public void testCercaPerCodiceIgnoraMaiuscoleEMinuscole() {
        elenco.aggiungi(aula1);

        assertSame(aula1, elenco.cercaPerCodice("a1"));
    }

    @Test
    public void testCercaPerCodiceRestituisceNullPerUnCodiceAssenteOParziale() {
        elenco.aggiungi(aula1);

        assertNull(elenco.cercaPerCodice("A99"));
        assertNull(elenco.cercaPerCodice("A"));
    }

    @Test
    public void testGetTutteRestituisceUnaListaVuotaQuandoNonCiSonoAule() {
        assertTrue(elenco.getTutte().isEmpty());
    }

    @Test
    public void testGetTutteOrdinaPerCodice() {
        elenco.aggiungi(aula3);
        elenco.aggiungi(aula1);
        elenco.aggiungi(aula2);

        assertEquals(Arrays.asList(aula1, aula2, aula3), elenco.getTutte());
    }

    @Test
    public void testGetTutteRestituisceUnaListaNonModificabile() {
        elenco.aggiungi(aula1);
        List<Aula> aule = elenco.getTutte();

        assertThrows(UnsupportedOperationException.class, () -> aule.add(aula2));
    }

    @Test
    public void testCercaPerNomeTrovaUnTestoParzialeEOrdinaPerCodice() {
        elenco.aggiungi(aula3);
        elenco.aggiungi(aula2);
        elenco.aggiungi(aula1);

        assertEquals(Arrays.asList(aula1, aula3), elenco.cercaPerNome("BORATORIO"));
    }

    @Test
    public void testCercaPerNomeRestituisceUnaListaVuotaSenzaRisultati() {
        elenco.aggiungi(aula1);

        assertTrue(elenco.cercaPerNome("Biblioteca").isEmpty());
    }

    @Test
    public void testCercaPerCapienzaMinimaRestituisceListaVuotaSenzaAule() {
        assertTrue(elenco.cercaPerCapienzaMinima(30).isEmpty());
    }

    @Test
    public void testCercaPerCapienzaMinimaIncludeLaSogliaEdEscludeChiStaSotto() {
        elenco.aggiungi(aula3);
        elenco.aggiungi(aula1);
        elenco.aggiungi(aula2);

        assertEquals(Arrays.asList(aula2, aula3), elenco.cercaPerCapienzaMinima(30));
    }

    @Test
    public void testCercaPerCapienzaMinimaRestituisceListaVuotaOltreIlMassimo() {
        elenco.aggiungi(aula3);

        assertTrue(elenco.cercaPerCapienzaMinima(32).isEmpty());
    }
}
