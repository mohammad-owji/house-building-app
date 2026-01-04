package test;

import business.kunde.Sw;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HeizkoerperSonderwunschKonstellationTest {

    public int rechneHeizungenAnzahl(boolean hausHatDG, boolean groszesZimmerOGVorhanden, boolean ausfuehrungBad) {
        int heizungenAnzahl = 0;
        // Keller
        if (hausHatDG) { // Eine wenn DG vorhanden
            heizungenAnzahl++;
            // DG
            // 3 wenn Bad, sonst 2
            if (ausfuehrungBad) {
                heizungenAnzahl += 3;
            } else {
                heizungenAnzahl += 2;
            }
        } else { // Zwei wenn kein DG -> dann Kellerraum
            heizungenAnzahl += 2;
        }
        // EG
        heizungenAnzahl += 2; // Immer 2 im EG
        // OG
        // 3 wenn großes Zimmer, sonst 4
        if (groszesZimmerOGVorhanden) {
            heizungenAnzahl += 3;
        } else {
            heizungenAnzahl += 4;
        }
        return heizungenAnzahl;
    }

    public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl, boolean hausHatDG, boolean ausfuehrungBad, int heizungenAnzahl) {
        int stdHeizkoerperAnzahl = 0;
        int gewuenschteGlatteHeizkoerperAnzahl = 0;

        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl) {
            switch (Sw.findeMitId(swMitAnzahl[0])) {
                case STD_HEIZKOERPER -> {
                    stdHeizkoerperAnzahl = swMitAnzahl[1];
                    if (swMitAnzahl[1] > 5) {
                        return false;
                    }
                }
                case GLATT_HEIZKOERPER -> {
                    gewuenschteGlatteHeizkoerperAnzahl = swMitAnzahl[1];
                }
                case HANDTUCH -> {
                    if (swMitAnzahl[1] == 2) {
                        if (!hausHatDG || !ausfuehrungBad) {
                            return false;
                        }
                    } else if (swMitAnzahl[1] > 2) {
                        return false;
                    }
                }
                case FBH_OHNE_DG -> {
                    if (hausHatDG) {
                        return false;
                    }
                }
                case FBH_MIT_DG -> {
                    if (!hausHatDG) {
                        return false;
                    }
                }
            }
        }
        if (gewuenschteGlatteHeizkoerperAnzahl > stdHeizkoerperAnzahl + heizungenAnzahl) {
            return false;
        }
        return true;
    }

    @Test
    public void testHeizungenAnzahlRechnungKorrekt() {
        // ---------------------------------------------------------
        // SZENARIO A: KEIN DACHGESCHOSS (Keller = 2, DG = 0)
        // ---------------------------------------------------------

        // Fall 1: Kein DG, minimales OG (2.3 ja) -> ABSOLUTES MINIMUM
        // Rechnung: 2 (Keller) + 2 (EG) + 3 (OG) + 0 (DG) = 7
        // Parameter: hausHatDG=false, groszesZimmer=true, ausfuehrungBad=egal
        assertEquals(7, rechneHeizungenAnzahl(false, true, false));

        // Fall 2: Kein DG, maximales OG (2.3 nein)
        // Rechnung: 2 (Keller) + 2 (EG) + 4 (OG) + 0 (DG) = 8
        // Parameter: hausHatDG=false, groszesZimmer=false, ausfuehrungBad=egal
        assertEquals(8, rechneHeizungenAnzahl(false, false, true));


        // ---------------------------------------------------------
        // SZENARIO B: MIT DACHGESCHOSS (Keller = 1, DG = 2 oder 3)
        // ---------------------------------------------------------

        // Fall 3: Mit DG, alles Minimum (2.3 ja, 2.6 nein)
        // Rechnung: 1 (Keller) + 2 (EG) + 3 (OG) + 2 (DG) = 8
        // Parameter: hausHatDG=true, groszesZimmer=true, ausfuehrungBad=false
        assertEquals(8, rechneHeizungenAnzahl(true, true, false));

        // Fall 4: Mit DG, gemischt (2.3 ja, 2.6 ja -> Bad im DG)
        // Rechnung: 1 (Keller) + 2 (EG) + 3 (OG) + 3 (DG) = 9
        // Parameter: hausHatDG=true, groszesZimmer=true, ausfuehrungBad=true
        assertEquals(9, rechneHeizungenAnzahl(true, true, true));

        // Fall 5: Mit DG, alles Maximum (2.3 nein, 2.6 ja) -> ABSOLUTES MAXIMUM
        // Rechnung: 1 (Keller) + 2 (EG) + 4 (OG) + 3 (DG) = 10
        // Parameter: hausHatDG=true, groszesZimmer=false, ausfuehrungBad=true
        assertEquals(10, rechneHeizungenAnzahl(true, false, true));
    }

    @Test
    public void testValideKonstellationSonderwuenschePruefung() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.STD_HEIZKOERPER.id, 5},
                {Sw.GLATT_HEIZKOERPER.id, 2},
                {Sw.HANDTUCH.id, 2},
                {Sw.FBH_MIT_DG.id, 1}
        };
        assertTrue(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, true, 7));
    }

    @Test
    public void testKonfliktStdHeizkoerper() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.STD_HEIZKOERPER.id, 7},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, false, 7));
    }

    @Test
    public void testKonfliktGlattHeizkoerper() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.STD_HEIZKOERPER.id, 3},
                {Sw.GLATT_HEIZKOERPER.id, 15},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, false, 10));
    }

    @Test
    public void testKonfliktHandtuchKeinDG() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.HANDTUCH.id, 2},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, false, true, 10));
    }

    @Test
    public void testKonfliktHandtuchKeinBad() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.HANDTUCH.id, 2},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, false, 10));
    }

    @Test
    public void testKonfliktHandtuchZuViel() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.HANDTUCH.id, 3},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, true, 10));
    }

    @Test
    public void testKonfliktFBHOhneDGMitDG() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.FBH_OHNE_DG.id, 1},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, true, 10));
    }

    @Test
    public void testKonfliktFBMitDGOhneDG() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.FBH_MIT_DG.id, 1},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, false, true, 10));
    }







}
