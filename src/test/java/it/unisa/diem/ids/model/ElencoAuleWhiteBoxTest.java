package it.unisa.diem.ids.model;

import java.util.Arrays;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ElencoAuleWhiteBoxTest {
    @Test
    public void testCercaPerCapienzaMinimaSenzaAule() {
        ElencoAule elenco = new ElencoAule();

        assertTrue(elenco.cercaPerCapienzaMinima(30).isEmpty());
    }

    @Test
    public void testCercaPerCapienzaMinimaConAuleSottoEAlmenoAllaSoglia() {
        ElencoAule elenco = new ElencoAule();
        Aula piccola = new Aula("A1", "Laboratorio", "F", 0, 29);
        Aula allaSoglia = new Aula("A2", "Aula studio", "F", 0, 30);
        Aula grande = new Aula("A3", "Aula magna", "F", 0, 31);
        elenco.aggiungi(piccola);
        elenco.aggiungi(allaSoglia);
        elenco.aggiungi(grande);

        assertEquals(Arrays.asList(allaSoglia, grande), elenco.cercaPerCapienzaMinima(30));
    }
}
