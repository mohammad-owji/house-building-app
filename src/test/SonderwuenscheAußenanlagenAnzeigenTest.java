package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import business.kunde.Sw;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Vector;

import javax.swing.JCheckBox;

public class SonderwuenscheAußenanlagenAnzeigenTest {

    private TestableAussenanlagenView view;

    class TestableAussenanlagenView {

        JCheckBox chckBxAbstellTerrasseEG = new JCheckBox();
        JCheckBox chckBxVEAMarkiseEG = new JCheckBox();
        JCheckBox chckBxVEAMarkiseDG = new JCheckBox();
        JCheckBox chckBxEMarkiseEG = new JCheckBox();
        JCheckBox chckBxEMarkiseDG = new JCheckBox();
        JCheckBox chckBxEAGaragentor = new JCheckBox();
        JCheckBox chckBxSTGaragentor = new JCheckBox();

        // updateSwCheckboxen()
        // updateSwInView()
        // checkboxenZuIntArray()
        // holeIsSelectedFuerCheckboxen()

        public TestableAussenanlagenView() {
        }

        public void updateSwCheckboxen(int[] ausgewaehlteSw) {
            // Alles zurücksetzen
            chckBxAbstellTerrasseEG.setSelected(false);
            chckBxVEAMarkiseEG.setSelected(false);
            chckBxVEAMarkiseDG.setSelected(false);
            chckBxEMarkiseEG.setSelected(false);
            chckBxEMarkiseDG.setSelected(false);
            chckBxEAGaragentor.setSelected(false);
            chckBxSTGaragentor.setSelected(false);

            // Checkboxen für vorkommende IDs ankreuzen
            if (ausgewaehlteSw == null)
                return;
            for (int sw : ausgewaehlteSw) {
                switch (Sw.findeMitId(sw)) {
                    case ABSTELL_TERRASSE_EG:
                        chckBxAbstellTerrasseEG.setSelected(true);
                        break;
                    case VEA_MARKISE_EG:
                        chckBxVEAMarkiseEG.setSelected(true);
                        break;
                    case VEA_MARKISE_DG:
                        chckBxVEAMarkiseDG.setSelected(true);
                        break;
                    case E_MARKISE_EG:
                        chckBxEMarkiseEG.setSelected(true);
                        break;
                    case E_MARKISE_DG:
                        chckBxEMarkiseDG.setSelected(true);
                        break;
                    case EA_GARAGENTOR:
                        chckBxEAGaragentor.setSelected(true);
                        break;
                    case ST_GARAGENTOR:
                        chckBxSTGaragentor.setSelected(true);
                        break;
                    default:
                        System.out.println("Unbekannte Sonderwunsch-ID zu Aussenanlagen: " + sw);
                        break;
                }
            }
            // TODO
        }

        public void updateSwInView(int[][] ausgewaehlteSw) {
            // Alles zurücksetzen
            chckBxAbstellTerrasseEG.setSelected(false);
            chckBxVEAMarkiseEG.setSelected(false);
            chckBxVEAMarkiseDG.setSelected(false);
            chckBxEMarkiseEG.setSelected(false);
            chckBxEMarkiseDG.setSelected(false);
            chckBxEAGaragentor.setSelected(false);
            chckBxSTGaragentor.setSelected(false);

            // Checkboxen für vorkommende IDs ankreuzen
            if (ausgewaehlteSw == null)
                return;
            for (int[] sw : ausgewaehlteSw) {
                if (sw == null || sw.length != 2)
                    continue;
                switch (Sw.findeMitId(sw[0])) {
                    case ABSTELL_TERRASSE_EG:
                        chckBxAbstellTerrasseEG.setSelected(true);
                        break;
                    case VEA_MARKISE_EG:
                        chckBxVEAMarkiseEG.setSelected(true);
                        break;
                    case VEA_MARKISE_DG:
                        chckBxVEAMarkiseDG.setSelected(true);
                        break;
                    case E_MARKISE_EG:
                        chckBxEMarkiseEG.setSelected(true);
                        break;
                    case E_MARKISE_DG:
                        chckBxEMarkiseDG.setSelected(true);
                        break;
                    case EA_GARAGENTOR:
                        chckBxEAGaragentor.setSelected(true);
                        break;
                    case ST_GARAGENTOR:
                        chckBxSTGaragentor.setSelected(true);
                        break;
                    default:
                        System.out.println("Unbekannte Sonderwunsch-ID zu Aussenanlagen: " + sw[0]);
                        break;
                }
            }
        }

        public boolean[] holeIsSelectedFuerCheckboxen() {
            return new boolean[] {
                    chckBxAbstellTerrasseEG.isSelected(),
                    chckBxVEAMarkiseEG.isSelected(),
                    chckBxVEAMarkiseDG.isSelected(),
                    chckBxEMarkiseEG.isSelected(),
                    chckBxEMarkiseDG.isSelected(),
                    chckBxEAGaragentor.isSelected(),
                    chckBxSTGaragentor.isSelected()
            };
        }

        protected int[] checkboxenZuIntArray() {
            Vector<Integer> v = new Vector<>();

            if (chckBxAbstellTerrasseEG.isSelected())
                v.add(Sw.ABSTELL_TERRASSE_EG.id);

            if (chckBxVEAMarkiseEG.isSelected())
                v.add(Sw.VEA_MARKISE_EG.id);

            if (chckBxVEAMarkiseDG.isSelected())
                v.add(Sw.VEA_MARKISE_DG.id);

            if (chckBxEMarkiseEG.isSelected())
                v.add(Sw.E_MARKISE_EG.id);

            if (chckBxEMarkiseDG.isSelected())
                v.add(Sw.E_MARKISE_DG.id);

            if (chckBxEAGaragentor.isSelected())
                v.add(Sw.EA_GARAGENTOR.id);

            if (chckBxSTGaragentor.isSelected())
                v.add(Sw.ST_GARAGENTOR.id);

            int[] aussenanlagenSw = new int[v.size()];
            for (int i = 0; i < v.size(); i++)
                aussenanlagenSw[i] = v.get(i);

            return aussenanlagenSw;
        }
    }

    @BeforeEach
    void setup() {
        view = new TestableAussenanlagenView();
    }

    @Test
    void testUpdateSwCheckboxen_setsCorrectCheckboxes() {

        // GIVEN – zwei ausgewählte Sonderwünsche
        int[] ids = {
                Sw.ABSTELL_TERRASSE_EG.id,
                Sw.EA_GARAGENTOR.id
        };

        // WHEN – Checkboxen setzen
        view.updateSwCheckboxen(ids);

        // THEN – diese beiden müssen true sein
        boolean[] selected = view.holeIsSelectedFuerCheckboxen();

        assertTrue(selected[0]); // Abstell Terrasse EG
        assertFalse(selected[1]); // VEA Markise EG
        assertFalse(selected[2]); // VEA Markise DG
        assertFalse(selected[3]); // E Markise EG
        assertFalse(selected[4]); // E Markise DG
        assertTrue(selected[5]); // EA Garagentor
        assertFalse(selected[6]); // ST Garagentor
    }

    @Test
    void testUpdateSwInView_setsCorrectCheckboxes() {

        // GIVEN – Mock-Daten wie aus der DB: {ID, Anzahl}
        int[][] ausgewaehlteSw = {
                { Sw.ABSTELL_TERRASSE_EG.id, 1 },
                { Sw.E_MARKISE_DG.id, 1 },
                { Sw.ST_GARAGENTOR.id, 1 }
        };

        // WHEN – View aktualisieren
        view.updateSwInView(ausgewaehlteSw);

        // THEN – holeIsSelectedFuerCheckboxen() prüfen
        boolean[] selected = view.holeIsSelectedFuerCheckboxen();

        assertTrue(selected[0]); // Abstell Terrasse EG
        assertFalse(selected[1]); // VEA Markise EG
        assertFalse(selected[2]); // VEA Markise DG
        assertFalse(selected[3]); // E Markise EG
        assertFalse(selected[4]); // E Markise DG
        assertFalse(selected[5]); // EA Garagentor
        assertTrue(selected[6]); // ST Garagentor
    }

    @Test
    void testUpdateSwInViewAndCheckboxenZuIntArray() {

        int[][] ausgewaehlteSw = {
                { Sw.VEA_MARKISE_EG.id, 1 },
                { Sw.E_MARKISE_DG.id, 1 },
                { Sw.ST_GARAGENTOR.id, 1 }
        };

        // WHEN – View aktualisieren
        view.updateSwInView(ausgewaehlteSw);

        // WHEN – IDs wieder auslesen
        int[] ids = view.checkboxenZuIntArray();

        // THEN – Roundtrip muss stimmen
        assertArrayEquals(
                new int[] {
                        Sw.VEA_MARKISE_EG.id,
                        Sw.E_MARKISE_DG.id,
                        Sw.ST_GARAGENTOR.id
                },
                ids);
    }

    @Test
    void testUpdateSwCheckboxen_and_checkboxenZuIntArray_roundtrip() {
        // GIVEN – eine Auswahl wie sie aus der DB kommen würde
        int[] ids = {
                Sw.VEA_MARKISE_EG.id,
                Sw.E_MARKISE_DG.id,
                Sw.ST_GARAGENTOR.id
        };

        // WHEN – View setzt Checkboxen
        view.updateSwCheckboxen(ids);

        // THEN – holeIsSelectedFuerCheckboxen muss stimmen
        boolean[] selected = view.holeIsSelectedFuerCheckboxen();

        assertFalse(selected[0]); // Abstell Terrasse EG
        assertTrue(selected[1]); // VEA Markise EG
        assertFalse(selected[2]); // VEA Markise DG
        assertFalse(selected[3]); // E Markise EG
        assertTrue(selected[4]); // E Markise DG
        assertFalse(selected[5]); // EA Garagentor
        assertTrue(selected[6]); // ST Garagentor

        // WHEN – IDs wieder auslesen
        int[] backToIds = view.checkboxenZuIntArray();

        // THEN – Roundtrip muss identisch sein
        assertArrayEquals(ids, backToIds);
    }

}
