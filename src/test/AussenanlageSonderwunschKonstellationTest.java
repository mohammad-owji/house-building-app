package test;

import business.kunde.Sw;
import gui.Main;
import gui.aussenanlagen.AussenanlagenControl;
import javafx.application.Platform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AussenanlageSonderwunschKonstellationTest {

    public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl, boolean hausHatDG) {
        Vector<Integer> swOhneAnzahl = new Vector<Integer>();
        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl)
            if (swMitAnzahl[1] == 1)
                swOhneAnzahl.add(swMitAnzahl[0]);

        for (int swId: swOhneAnzahl) {
            switch (Sw.findeMitId(swId)) { // Enum über id an Index 0 holen
                case VEA_MARKISE_DG: // 9.3 nur wenn DG
                    if (!hausHatDG)
                        return false;
                    break;
                case E_MARKISE_EG: // 9.4 nur wenn 9.2
                    if (!swOhneAnzahl.contains(Sw.VEA_MARKISE_EG.id))
                       return false;
                    break;
                case E_MARKISE_DG: // 9.5 nur wenn DG und 9.3
                    if (!hausHatDG || !swOhneAnzahl.contains(Sw.VEA_MARKISE_DG.id))
                        return false;
                    break;
                case EA_GARAGENTOR: // 9.6 nur wenn DG
                    if (!hausHatDG)
                        return false;
                    break;
                case ST_GARAGENTOR: // 9.7 nur wenn DG und 9.6
                    if (!hausHatDG || !swOhneAnzahl.contains(Sw.EA_GARAGENTOR.id))
                        return  false;
                    break;
                default:
                    return true;
            }
        }
        return true;
    }
    

    @Test
    public void testValidKonstellation() {
        int[][] sw = {
                {Sw.VEA_MARKISE_DG.id, 1},
                {Sw.E_MARKISE_EG.id, 1},
                {Sw.VEA_MARKISE_EG.id, 1},
        };

        assertTrue(pruefeKonstellationSonderwuensche(sw, true));
    }

    @Test
    public void testKonfliktVEAMohneDG() {
        int[][] sw = {
                {Sw.VEA_MARKISE_DG.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, false));
    }

    @Test
    public void testKonfliktEMarkiseOhneVEAM() {
        int[][] sw = {
                {Sw.E_MARKISE_EG.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, true));
    }

    @Test
    public void testKonfliktEMarkiseDGOhneDG() {
        int[][] sw = {
                {Sw.E_MARKISE_DG.id, 1},
                {Sw.VEA_MARKISE_DG.id, 1},
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, false));
    }

    @Test
    public void testKonfliktEMarkiseDGOhneVEAM() {
        int[][] sw = {
                {Sw.E_MARKISE_DG.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, true));
    }

    @Test
    public void testKonfliktEAGaragentorOhneDG() {
        int[][] sw = {
                {Sw.EA_GARAGENTOR.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, false));
    }

    @Test
    public void testKonfliktSektSchwGaragentorOhneDG() {
        int[][] sw = {
                {Sw.ST_GARAGENTOR.id, 1},
                {Sw.EA_GARAGENTOR.id, 1}
        };

        assertFalse(pruefeKonstellationSonderwuensche(sw, false));
    }

    @Test
    public void testKonfliktSektSchwGaragentorOhneEAGaragentor() {
        int[][] sw = {
                {Sw.ST_GARAGENTOR.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, true));
    }




}
