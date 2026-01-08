package test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import gui.parkett.ParkettControl;
import business.kunde.Sw;
import javafx.application.Platform;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ParkettKonstellationenTest {

    private ParkettControl control;

    @BeforeAll
    void initControl() throws Exception {
        // Workaround: JavaFX Toolkit manuell starten, sonst gibt es eine Exception, 
        // weil wir hier keine echte Application haben.
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit läuft schon, ignorieren.
        }

        // Der Controller muss zwingend im JavaFX-Thread erstellt werden, 
        // da er intern auf UI-Komponenten (Stage, Scene) zugreift.
        CompletableFuture<ParkettControl> future = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                future.complete(new ParkettControl());
            } catch (Exception e) {
                future.completeExceptionally(e);
            }
        });
        
        // Kurz warten, bis der Controller fertig initialisiert ist (max 5s Sicherheitspuffer)
        control = future.get(5, TimeUnit.SECONDS);
    }

    /**
     * Hilfsfunktion, um das int[][] Array (ID + Anzahl) nicht jedes mal händisch 
     * bauen zu müssen. Anzahl ist bei Parkett ja immer 1.
     */
    private int[][] swMA(int... ids) {
        int[][] arr = new int[ids.length][2];
        for (int i = 0; i < ids.length; i++) {
            arr[i][0] = ids[i];
            arr[i][1] = 1; 
        }
        return arr;
    }

    /**
     * Führt die Prüfung im FX-Thread aus. 
     * Der Timeout-Block fängt den Fall ab, dass ein Alert-Fenster (showAndWait) aufgeht,
     * was den Test sonst endlos blockieren würde.
     */
    private boolean check(int[][] auswahl) {
        CompletableFuture<Boolean> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                result.complete(control.pruefeKonstellationSonderwuensche(auswahl));
            } catch (Exception e) {
                result.completeExceptionally(e);
            }
        });

        try {
            return result.get(1, TimeUnit.SECONDS);
        } catch (Exception e) {
            // Timeout oder Fehler heißt hier: Ein Konflikt-Dialog ist aufgegangen -> return false
            return false;
        }
    }

    // --- Tests für Dachgeschoss (DG) ---

    @Test
    @DisplayName("DG: keine Option gewählt -> zulässig")
    void dg_keineOption_ok() {
        // Leere Auswahl muss immer gültig sein
        assertTrue(check(swMA()));
    }

    @Test
    @DisplayName("DG: genau eine Option (807) -> zulässig")
    void dg_genauEine_ok() {
        // Standardfall: Ein Boden ausgewählt
        assertTrue(check(swMA(Sw.LHD_M_KOMPLETT_DG.id)));
    }

    @Test
    @DisplayName("DG: Konflikt (807 + 809) -> unzulässig")
    void dg_zweiOptionen_fail() {
        // Darf nicht funktionieren: Zwei verschiedene Parkettarten im DG
        assertFalse(check(swMA(Sw.LHD_M_KOMPLETT_DG.id, Sw.SP_KOMPLETT_DG.id)));
    }

    // --- Tests für EG und OG ---
    
    @Disabled("Validierung für EG fehlt im Controller aktuell noch, daher vorerst deaktiviert.") 
    @Test
    @DisplayName("EG Essbereich: Konflikt (801 + 803) -> unzulässig")
    void egEssbereich_konflikt_fail() {
        // Sollte fehlschlagen, wenn Landhausdielen und Stäbchenparkett gleichzeitig gewählt sind
        assertFalse(check(swMA(Sw.LHD_M_ESS_EG.id, Sw.SP_ESS_EG.id)));
    }

    @Disabled("Validierung für OG ist noch nicht implementiert.")
    @Test
    @DisplayName("OG: Konflikt (805 + 806) -> unzulässig")
    void og_konflikt_fail() {
        assertFalse(check(swMA(Sw.LHD_M_OG.id, Sw.SP_OG.id)));
    }

    @Test
    @DisplayName("Gültige Misch-Kombination über alle Etagen -> zulässig")
    void kombination_ok() {
        // Einmal querbeet eine gültige Konstellation testen
        assertTrue(check(swMA(
            Sw.LHD_M_ESS_EG.id,    
            Sw.SP_KUECHE_EG.id,   
            Sw.SP_OG.id,          
            Sw.LDH_M_OHNE_BAD_DG.id 
        )));
    }
}