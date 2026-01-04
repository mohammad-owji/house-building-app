package gui.heizung;

import java.io.File;
import java.io.FileWriter;

import business.kunde.KundeModel;
import business.kunde.Sw;
import business.kunde.SwKategorie;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class HeizungControl {

    private final HeizungView heizungView;
    private final KundeModel kundeModel;

    public HeizungControl() {
        Stage stageHeizung = new Stage();
        stageHeizung.initModality(Modality.APPLICATION_MODAL);
        this.kundeModel = KundeModel.getInstance();
        this.heizungView = new HeizungView(this, stageHeizung);
    }
    
    public void oeffneHeizungView() {
        leseHeizungsSonderwuensche();
        heizungView.oeffneHeizungView();
    }

    public void leseHeizungsSonderwuensche() {
        int[][] swHeizung = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.HEIZKOERPER.id);
        if (swHeizung != null)
            heizungView.updateSwInView(swHeizung);
    }

	// Aktuellste Version
	public void speichereSonderwuensche(int[][] heizungsSwMitAnzahl) {
		// Erst Konstellation prüfen
        if (!pruefeKonstellationSonderwuensche(heizungsSwMitAnzahl)) {
            // Konflikt -> nicht speichern
            return;
        }
        
        try {
            kundeModel.speichereSonderwuenscheFuerKategorie_valide(
            		heizungsSwMitAnzahl,
                    SwKategorie.HEIZKOERPER.id
            );
        } catch (Exception e) {
            System.out.println("Sonderwünsche zu Heizungen-Varianten konnten nicht gespeichert werden.");
            e.printStackTrace();
        }
	} 
    

	// Aktuellste Version
	public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl){
        boolean hausHatDG;
        try {
            hausHatDG = kundeModel.hatKundeDG();
        } catch (Exception e) {
            heizungView.zeigeKonfliktFenster("Fehler beim Prüfen des Haustyps",
                    "Es konnte nicht herausgefunden werden, ob das Haus ein Dachgeschoss hat");
            return false;
        }

        int[][] ausgewaehlteSwMitAnzahlAusDBGrundriss = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.GRUNDRISS.id);
        assert ausgewaehlteSwMitAnzahlAusDBGrundriss != null;
        boolean groszesZimmerOGVorhanden = false;
        boolean ausfuehrungBad = false;
        for (int[] swMitAnzahlGrundriss: ausgewaehlteSwMitAnzahlAusDBGrundriss) {
            if(swMitAnzahlGrundriss[0] == Sw.GROSSES_ZIMMER_OG.id) {
                groszesZimmerOGVorhanden = true;
            } else if(swMitAnzahlGrundriss[0] == Sw.AUSFUEHRUNG_BAD_DG.id) {
                ausfuehrungBad = true;
            }
        }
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

        String text = "";

        int stdHeizkoerperAnzahl = 0;
        int gewuenschteGlatteHeizkoerperAnzahl = 0;

        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl) {
            switch (Sw.findeMitId(swMitAnzahl[0])) {
                case STD_HEIZKOERPER -> {
                    stdHeizkoerperAnzahl = swMitAnzahl[1];
                    if (swMitAnzahl[1] > 5) {
                        text += String.format("Die Anzahl der ausgewählten '%s' (%d) überschreitet die mögliche Anzahl (5).\n",
                                "zusätzlichen Standard Heizkörper", swMitAnzahl[1]);
                    }
                }
                case GLATT_HEIZKOERPER -> {
                    gewuenschteGlatteHeizkoerperAnzahl = swMitAnzahl[1];
                }
                case HANDTUCH -> {
                    if (swMitAnzahl[1] == 2) {
                        if (!hausHatDG || !ausfuehrungBad) {
                            text += String.format("Die Anzahl der ausgewählten '%s' (%d) überschreitet die mögliche Anzahl (1) für Häuser ohne Dachgeschoss und ohne Ausführung eines Bad.\n",
                                    "Handtuchheizkörper", swMitAnzahl[1]);
                        }
                    } else if (swMitAnzahl[1] > 2) {
                        text += String.format("Die Anzahl der ausgewählten '%s' (%d) überschreitet die mögliche Anzahl (2).\n",
                                "Handtuchheizkörper", swMitAnzahl[1]);
                    }
                }
                case FBH_OHNE_DG -> {
                    if (hausHatDG) {
                        text += String.format("Die Auswahl von '%s' ist nicht erlaubt, da das Haus ein Dachgeschoss hat.\n",
                                "Fußbodenheizung ohne Dachgeschoss");
                    }
                }
                case FBH_MIT_DG -> {
                    if (!hausHatDG) {
                        text += String.format("Die Auswahl von '%s' ist nicht erlaubt, da das Haus kein Dachgeschoss hat.\n",
                                "Fußbodenheizung mit Dachgeschoss");
                    }
                }
            }
        }


       if (gewuenschteGlatteHeizkoerperAnzahl > stdHeizkoerperAnzahl + heizungenAnzahl) {
           text += String.format("Die Gesamtanzahl der ausgewählten glatten Heizkörper (%d) überschreitet die mögliche Anzahl (%d).\n",
                   gewuenschteGlatteHeizkoerperAnzahl, stdHeizkoerperAnzahl + heizungenAnzahl);
       }

        // Wenn mindestens ein Verstoß, zeige alle Verstöße und gebe false zurück
        if (!text.isEmpty()) {
            heizungView.zeigeKonfliktFenster("Konstellation nicht erlaubt", text);
            return false;
        }
        return true;
	}
	
	public void exportiereSonderwuenscheAlsCsv(int[][] heizungSwMitAnzahl) {
	    try {
	        if (heizungSwMitAnzahl == null || heizungSwMitAnzahl.length == 0) {
	            heizungView.zeigeInfo("Export", "Keine Sonderwünsche zu Heizungen vorhanden.");
	            return;
	        }

	        if (kundeModel.getKunde() == null) {
	            heizungView.zeigeInfo("Export fehlgeschlagen", "Kein Kunde ausgewählt.");
	            return;
	        }

	        int kundennummer = kundeModel.getKunde().getIdKunde();
	        String nachname = kundeModel.getKunde().getNachname();
	        String dateiname = kundennummer + "_" + nachname + "_Heizungen.csv";
	        File file = new File(dateiname);

	        try (FileWriter writer = new FileWriter(file)) {
	            writer.write("Sonderwunsch;Anzahl;Einzelpreis;Gesamtpreis\n");

	            for (int[] sw : heizungSwMitAnzahl) {
	                Sw sonderwunsch = Sw.findeMitId(sw[0]);
	                int anzahl = sw[1];
	                double einzelpreis = sonderwunsch.preis;
	                double gesamtpreis = anzahl * einzelpreis;

	                writer.write(
	                    sonderwunsch.bes + ";" +
	                    anzahl + ";" +
	                    einzelpreis + ";" +
	                    gesamtpreis + "\n"
	                );
	            }
	        }

	        heizungView.zeigeInfo(
	            "Export erfolgreich",
	            "CSV-Datei wurde erstellt:\n" + file.getAbsolutePath()
	        );

	    } catch (Exception e) {
	        e.printStackTrace();
	        heizungView.zeigeInfo(
	            "Export fehlgeschlagen",
	            "Die CSV-Datei konnte nicht erstellt werden."
	        );
	    }
	}

}
