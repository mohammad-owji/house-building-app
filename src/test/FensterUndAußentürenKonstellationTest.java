package test;

import business.kunde.Sw;
import business.kunde.KundeModel;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Vector;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FensterUndAußentürenKonstellationTest {

    private KundeModel kundeModel = KundeModel.getInstance();

    public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl) {
        // Prüfe, ob DG vorhanden ist
        boolean hausHatDG;
        try {
            hausHatDG = kundeModel.hatKundeDG();
        } catch (Exception e) {
            System.out.println(
                    "Fehler beim Prüfen des Haustyps , Es konnte nicht herausgefunden werden, ob das Haus ein Dachgeschoss hat");
            return false;
        }

        String text = "";

        // Aussenanlagen-Varianten haben alle Anzahl 0 oder 1
        Vector<Integer> swOhneAnzahl = new Vector<Integer>();
        for (int[] swMitAnzahl : ausgewaehlteSwMitAnzahl)
            if (swMitAnzahl[1] == 1)
                swOhneAnzahl.add(swMitAnzahl[0]);

        // 3.2 falls DG
        // 3.7 falls 3.4
        // 3.8 falls 3.5
        // 3.9 falls 3.6
        // aus Trello > Backlog > "[Info] Konstellation an Sonderwünschen"

        // Durch ausgewaehlteSwMitAnzahl iterieren
        for (int swId : swOhneAnzahl) {
            switch (Sw.findeMitId(swId)) { // Enum über id an Index 0 holen
                case STUEREN_DACHTERRASSE: // 3.2 nur wenn DG
                    if (!hausHatDG)
                        text += "" + Sw.idZuText(Sw.STUEREN_DACHTERRASSE)
                                + " kann nicht ohne Dachgeschoss ausgewählt werden";
                    break;
                case ER_EG: // 3.7 nur wenn 3.4
                    if (!swOhneAnzahl.contains(Sw.VEAR_EG.id))
                        text += "" + Sw.idZuText(Sw.ER_EG) + " kann nur mit " +
                                Sw.idZuText(Sw.VEAR_EG) + " ausgewählt werden\n";
                    break;
                case ER_OG: // 3.8 nur wenn 3.5
                    if (!swOhneAnzahl.contains(Sw.VEAR_OG.id))
                        text += "" + Sw.idZuText(Sw.ER_OG) + " kann nur mit " +
                                Sw.idZuText(Sw.VEAR_OG) + " ausgewählt werden\n";
                    break;
                case ER_DG: // 3.9 nur wenn 3.6
                    if (!swOhneAnzahl.contains(Sw.VEAR_DG.id))
                        text += "" + Sw.idZuText(Sw.ER_DG) + " kann nur mit " +
                                Sw.idZuText(Sw.VEAR_DG) + " ausgewählt werden\n";
                    break;
                default:
                    break;
            }
        }

        // Wenn mindestens ein Verstoß, zeige alle Verstöße und gebe false zurück
        if (!text.isEmpty()) {
            System.out.println("Konstellation nicht erlaubt:," + text);
            return false;
        }
        return true;
    }

    @BeforeEach
    public void setUp() {
    }

    @Test
    void testDachterrasseOhneDG() {

        int[][] ausgewaehlt = {
                { Sw.STUEREN_DACHTERRASSE.id, 1 }
        };

        boolean result = pruefeKonstellationSonderwuensche(ausgewaehlt);

        assertFalse(result);
    }

    /**
     * ER_EG ohne VEAR_EG → nicht erlaubt
     */
    @Test
    void testErEgOhneVearEg() {

        int[][] ausgewaehlt = {
                { Sw.ER_EG.id, 1 }
        };

        boolean result = pruefeKonstellationSonderwuensche(ausgewaehlt);

        assertFalse(result);
    }

    /**
     * ER_EG mit VEAR_EG → erlaubt
     */
    @Test
    void testErEgMitVearEg() {
        int[][] ausgewaehlt = {
                { Sw.ER_EG.id, 1 },
                { Sw.VEAR_EG.id, 1 }
        };

        boolean result = pruefeKonstellationSonderwuensche(ausgewaehlt);

        assertTrue(result);
    }

    /**
     * Exception bei hatKundeDG
     */
    @Test
    void testExceptionBeiHausHatDG() {

        int[][] ausgewaehlt = {
                { Sw.STUEREN_DACHTERRASSE.id, 1 }
        };

        boolean result = pruefeKonstellationSonderwuensche(ausgewaehlt);

        assertFalse(result);
    }
}
