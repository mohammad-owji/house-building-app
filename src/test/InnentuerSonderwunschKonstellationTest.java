package test;

import business.kunde.Sw;
import org.junit.jupiter.api.Test;

import java.util.Vector;

import static org.junit.jupiter.api.Assertions.*;

public class InnentuerSonderwunschKonstellationTest {

    public int rechneTuerenAnzahl(boolean hausHatDG, boolean tuerKuecheVorhanden, boolean groszesZimmerOGVorhanden, boolean abgetrennterTreppenraum, boolean ausfuehrungBad) {
        int tuerenAnzahl = 0;
        // Keller
        if (hausHatDG) { // Eine wenn DG vorhanden
            tuerenAnzahl++;
            // DG
            if (abgetrennterTreppenraum && ausfuehrungBad) {
                tuerenAnzahl += 2;
            } else if (abgetrennterTreppenraum || ausfuehrungBad) {
                tuerenAnzahl += 1;
            }
        } else { // Zwei wenn kein DG -> dann Kellerraum
            tuerenAnzahl += 2;
        }
        // EG
        if (tuerKuecheVorhanden) {;
            tuerenAnzahl += 1;
        }
        // OG
        if (groszesZimmerOGVorhanden) {
            tuerenAnzahl += 3;
        } else {
            tuerenAnzahl += 4;
        }
        return tuerenAnzahl;
    }

    public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl, boolean hausHatDG, int tuerenAnzahl) {
        int[] swKlarglasTuerInnen  = null;
        int[] swMilchglasTuerInnen = null;

        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl) {
            switch(Sw.findeMitId(swMitAnzahl[0])) {
                case KLARGLAS_TUER_INNEN -> {
                    swKlarglasTuerInnen = swMitAnzahl;
                    if (swMitAnzahl[1] > tuerenAnzahl) {
                        return false;
                    }
                }
                case MILCHGLAS_TUER_INNEN -> {
                    swMilchglasTuerInnen = swMitAnzahl;
                    if (swMitAnzahl[1] > tuerenAnzahl) {
                        return false;
                    }
                }
                case HOLZTUER_GARAGE -> {
                    if (!hausHatDG) {
                       return false;
                    }
                }
            }
        }
        if (swKlarglasTuerInnen != null && swMilchglasTuerInnen != null) {
            int gesamtAnzahl = swKlarglasTuerInnen[1] + swMilchglasTuerInnen[1];
            return gesamtAnzahl <= tuerenAnzahl;
        }
        return true;
    }

    @Test
    public void testTuerenAnzahlRechnungKorrekt() {
        // ---------------------------------------------------------
        // SZENARIO A: KEIN DACHGESCHOSS (Keller = 2 Türen)
        // ---------------------------------------------------------

        // Fall 1: Kein DG, aber alles andere maximal (2.2 ja, 2.3 nein)
        // Rechnung: 2 (Keller) + 1 (EG) + 4 (OG) + 0 (DG) = 7
        assertEquals(7, rechneTuerenAnzahl(false, true, false, false, false));

        // Fall 2: Kein DG, minimale Ausstattung (2.2 nein, 2.3 ja)
        // Rechnung: 2 (Keller) + 0 (EG) + 3 (OG) + 0 (DG) = 5
        assertEquals(5, rechneTuerenAnzahl(false, false, true, false, false));


        // ---------------------------------------------------------
        // SZENARIO B: MIT DACHGESCHOSS (Keller = 1 Tür)
        // ---------------------------------------------------------

        // Fall 3: Mit DG, Vollausstattung (Maximum)
        // Rechnung: 1 (Keller) + 1 (EG) + 4 (OG) + 2 (DG: beide Optionen) = 8
        assertEquals(8, rechneTuerenAnzahl(true, true, false, true, true));

        // Fall 4: Mit DG, Minimalausstattung (Minimum)
        // Rechnung: 1 (Keller) + 0 (EG) + 3 (OG) + 0 (DG: keine Option) = 4
        assertEquals(4, rechneTuerenAnzahl(true, false, true, false, false));

        // Fall 5: Mit DG, eine DG-Option (Mittelwert)
        // Rechnung: 1 (Keller) + 0 (EG) + 4 (OG) + 1 (DG: nur Treppe) = 6
        assertEquals(6, rechneTuerenAnzahl(true, false, false, true, false));
    }

    @Test
    public void testValideKonstellationSonderwuenschePruefung() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.KLARGLAS_TUER_INNEN.id, 5},
                {Sw.MILCHGLAS_TUER_INNEN.id, 2},
                {Sw.HOLZTUER_GARAGE.id, 1}
        };
        assertTrue(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, 8));
    }

    @Test
    public void testKonfliktMehrKlarglasAlsTueren() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.KLARGLAS_TUER_INNEN.id, 100},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, 8));
    }

    @Test
    public void testKonfliktMehrMilchglasAlsTueren() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.MILCHGLAS_TUER_INNEN.id, 100},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, 8));
    }

    @Test
    public void testKonfliktKeinDG() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.HOLZTUER_GARAGE.id, 100},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, false, 8));
    }

    @Test
    public void testKonfliktKombinierteTuerenMehrAlsGesamte() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {Sw.KLARGLAS_TUER_INNEN.id, 5},
                {Sw.MILCHGLAS_TUER_INNEN.id, 4},
        };
        assertFalse(pruefeKonstellationSonderwuensche(ausgewaehlteSwMitAnzahl, true, 8));
    }

}
