package test;

import business.kunde.Sw;
import org.junit.jupiter.api.Test;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SanitaerInstallationSonderwunschKonstellationTest {

    public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl, boolean hausHatDG) {
        Vector<Integer> swOhneAnzahl = new Vector<Integer>();
        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl)
            if (swMitAnzahl[1] == 1)
                swOhneAnzahl.add(swMitAnzahl[0]);

        // 6.2 falls DG
        // 6.3 falls nicht 6.1
        // 6.4 falls nicht 6.2
        // aus Trello > Backlog > "[Info] Konstellation an Sonderwünschen"

        // Durch ausgewaehlteSwMitAnzahl iterieren
        for (int swId: swOhneAnzahl) {
            switch (Sw.findeMitId(swId)) { // Enum über id an Index 0 holen
                case WASCHBECKEN_DG_GROSS: // 6.2 nur wenn DG
                    if (!hausHatDG)
                        return false;
                    break;
                case DUSCHE_OG_TIEF: // 6.3 nur wenn nicht 6.1
                    if (swOhneAnzahl.contains(Sw.WASCHBECKEN_OG_GROSS.id))
                        return false;
                    break;
                case DUSCHE_DG_TIEF: // 6.4 nur wenn nicht 6.2
                    if (swOhneAnzahl.contains(Sw.WASCHBECKEN_DG_GROSS.id))
                        return false;
                    break;
                default:
                    break;
            }
        }
        return true;
    }
    

    @Test
    public void testValidKonstellation() {
        int[][] sw = {
                {Sw.WASCHBECKEN_DG_GROSS.id, 1},
                {Sw.DUSCHE_OG_TIEF.id, 1},
        };

        assertTrue(pruefeKonstellationSonderwuensche(sw, true));
    }

    @Test
    public void testKonfliktGRWaschBeckenOhneDG() {
        int[][] sw = {
                {Sw.WASCHBECKEN_DG_GROSS.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, false));
    }

    @Test
    public void testKonfliktDuscheTiefOGMitGRWaschBeckenOG() {
        int[][] sw = {
                {Sw.DUSCHE_OG_TIEF.id, 1},
                {Sw.WASCHBECKEN_OG_GROSS.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, true));
    }


    @Test
    public void testKonfliktDuscheTiefDGMitGRWaschBeckenDG() {
        int[][] sw = {
                {Sw.DUSCHE_DG_TIEF.id, 1},
                {Sw.WASCHBECKEN_DG_GROSS.id, 1}
        };
        assertFalse(pruefeKonstellationSonderwuensche(sw, true));
    }




}
