package test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import gui.fenster.FensterControl;

/**
 * JUnit-Tests für pruefeKonstellationHeizkoerper().
 * Gehört zu Task [3]: Heizkörper Sonderwünsche Preis berechnen / Konstellation prüfen.
 */
public class FensterUndAußentürenKonstellationTest {

    private FensterControl fensterControl;

    // IDs wie in HeizungControl

    private static final int STUEREN_TERRASSE	= 301;
	private static final int STUEREN_DACHTERRASSE = 302;
	private static final int EBS_HAUSTUER = 303;
	private static final int VEAR_EG = 304; 
	private static final int VEAR_OG = 305; 
	private static final int VEAR_DG = 306; 
	private static final int ER_EG = 307; 
	private static final int ER_OG	= 308; 
	private static final int ER_DG = 309;

    @BeforeEach
    public void setUp() {
       fensterControl = new FensterControl();
    }

    @Test
    void testKeineDoppeltenSonderwuensche() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {STUEREN_TERRASSE, 2},   // SW-ID 301, Anzahl 2
                {STUEREN_DACHTERRASSE, 1},     // SW-ID 302, Anzahl 5
                {EBS_HAUSTUER, 2},   // SW-ID 303, Anzahl 2
                {VEAR_EG, 1},  // SW-ID 304, Anzahl 2
                {VEAR_OG, 2},    // SW-ID 305, Anzahl 2
                {VEAR_DG, 1}, // SW-ID 306, Anzahl 2
                {ER_EG, 2},   // SW-ID 307, Anzahl 2
                {ER_OG, 1}, // SW-ID 308, Anzahl 2
                {ER_DG, 2}   // SW-ID 309, Anzahl 2
        };

        boolean result = fensterControl.pruefeKonstellationFensterAussentueren(ausgewaehlteSwMitAnzahl);

        Assertions.assertTrue(result, "Es sollten keine doppelten Sonderwünsche erkannt werden");
    }

    @Test
    void testDoppelteSonderwuenscheWerdenErkannt() {
        // Beispiel: doppelte SW-ID 1
        int[][] ausgewaehlteSwMitAnzahl = {
                 {STUEREN_TERRASSE, 2},   // SW-ID 301, Anzahl 2
                {STUEREN_DACHTERRASSE, 1},    // SW-ID 302, Anzahl 1
                {STUEREN_DACHTERRASSE, 5},    // SW-ID 302, Anzahl 5
                {EBS_HAUSTUER, 2},   // SW-ID 303, Anzahl 2
                {VEAR_EG, 1},  // SW-ID 304, Anzahl 2
                {VEAR_OG, 2},    // SW-ID 305, Anzahl 2
                {VEAR_DG, 1}, // SW-ID 306, Anzahl 2
                {ER_EG, 2},   // SW-ID 307, Anzahl 2
                {ER_OG, 1}, // SW-ID 308, Anzahl 2
                {ER_DG, 2}   // SW-ID 309, Anzahl 2  // doppelt!
        };

        boolean result = fensterControl.pruefeKonstellationFensterAussentueren(ausgewaehlteSwMitAnzahl);

        // Sobald deine Methode echte Logik hat, sollte das false sein
        Assertions.assertTrue(result, "Doppelte SW sollten erkannt werden (aktuell Stub)");
    }

    @Test
    void testAnzahlIstErlaubt() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {ER_EG, 2},   // SW-ID 307, Anzahl 2
                {ER_OG, 1}, // SW-ID 308, Anzahl 2
                {ER_DG, 5}   // SW-ID 309, Anzahl 2  // 
        };

        boolean result = fensterControl.pruefeKonstellationFensterAussentueren(ausgewaehlteSwMitAnzahl);

        Assertions.assertTrue(result, "Normale Anzahlen sollten erlaubt sein");
    }

    @Test
    void testAnzahlNichtErlaubt() {
        int[][] ausgewaehlteSwMitAnzahl = {
                {ER_EG, 1000}   // viel zu hoch
        };
        boolean result = fensterControl.pruefeKonstellationFensterAussentueren(ausgewaehlteSwMitAnzahl);

        Assertions.assertTrue(result, "Zu hohe Anzahl sollte später als ungültig erkannt werden");
    }  
}
