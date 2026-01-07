package test;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import business.kunde.Kunde;
import business.kunde.KundeModel;
import business.kunde.SonderwuenscheDAOImplementation;
import business.kunde.Sw;
import business.kunde.SwKategorie;
import gui.fenster.FensterControl;
import gui.fenster.FensterView;
import javafx.application.Platform;

class FensterAnzeigenTest {

    @BeforeAll
    static void initFx() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        Platform.startup(latch::countDown);
        assertTrue(latch.await(10, TimeUnit.SECONDS),
                "JavaFX konnte nicht initialisiert werden");
    }

    @Test
    void ausgewaehlteFensterSonderwuenscheWerdenAngezeigt() throws Exception {

        int hausnummer = 20;

        // Alle 9 Fenster-/Außentür-SWs mit Anzahl 1
        int[][] ausgewaehlteFensterSwMitAnzahl = {
            { Sw.STUEREN_TERRASSE.id,      1 },
            { Sw.STUEREN_DACHTERRASSE.id,  1 },
            { Sw.EBS_HAUSTUER.id,          1 },
            { Sw.VEAR_EG.id,               1 },
            { Sw.VEAR_OG.id,               1 },
            { Sw.VEAR_DG.id,               1 },
            { Sw.ER_EG.id,                 1 },
            { Sw.ER_OG.id,                 1 },
            { Sw.ER_DG.id,                 1 }
        };

        KundeModel kundeModel = KundeModel.getInstance();

        // kunde-Feld per Reflection setzen
        Field kundeField = KundeModel.class.getDeclaredField("kunde");
        kundeField.setAccessible(true);
        kundeField.set(kundeModel, new Kunde(
                hausnummer, "Max", "Mustermann", "0123456789", "max@example.com"
        ));

        // Fake DAO: liefert immer unsere Auswahl zurück
        class FakeSwDao extends SonderwuenscheDAOImplementation {

            @Override
            public int[][] getMitAnzahl(int hausnr, int kategorieId) {
                assertEquals(hausnummer, hausnr);
                assertEquals(SwKategorie.FENSTER_AUSSENTUEREN.id, kategorieId);
                return deepCopy(ausgewaehlteFensterSwMitAnzahl);
            }

            @Override
            public int[][] getMitAnzahl(int hausnr) {
                assertEquals(hausnummer, hausnr);
                return deepCopy(ausgewaehlteFensterSwMitAnzahl);
            }

            private int[][] deepCopy(int[][] arr) {
                if (arr == null) return null;
                int[][] copy = new int[arr.length][];
                for (int i = 0; i < arr.length; i++) {
                    copy[i] = arr[i].clone();
                }
                return copy;
            }
        }

        // swDao austauschen
        Field swDaoField = KundeModel.class.getDeclaredField("swDao");
        swDaoField.setAccessible(true);
        swDaoField.set(kundeModel, new FakeSwDao());

        // Cache-Feld ausgewaehlteSwMitAnzahl auf null setzen (damit neu geladen wird)
        try {
            Field cache = KundeModel.class.getDeclaredField("ausgewaehlteSwMitAnzahl");
            cache.setAccessible(true);
            cache.set(kundeModel, null);
        } catch (NoSuchFieldException ignored) {
            // falls Feld anders heißt -> nicht schlimm
        }

        CountDownLatch latch = new CountDownLatch(1);
        final boolean[][] selectedHolder = new boolean[1][];

        Platform.runLater(() -> {
            try {
                FensterControl control = new FensterControl();

                // läd jetzt int[][] + updateSwInView(...)
                control.leseFensterSonderwuensche();

                Field viewField = FensterControl.class.getDeclaredField("fensterView");
                viewField.setAccessible(true);
                FensterView view = (FensterView) viewField.get(control);

                selectedHolder[0] = view.holeIsSelectedFuerCheckboxen();

            } catch (Exception e) {
                e.printStackTrace();
                fail(e);
            } finally {
                latch.countDown();
            }
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));

        boolean[] selected = selectedHolder[0];
        assertNotNull(selected);
        assertEquals(9, selected.length);

        for (int i = 0; i < selected.length; i++) {
            assertTrue(selected[i], "Checkbox an Index " + i + " sollte selektiert sein");
        }
    }
}
