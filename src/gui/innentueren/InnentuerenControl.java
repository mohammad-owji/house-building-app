package gui.innentueren;

import java.io.File;
import java.io.FileWriter;
import java.util.Vector;

import business.kunde.KundeModel;
import business.kunde.Sw;
import business.kunde.SwKategorie;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Control für die Innentüren-GUI.
 * Task-Scope: Nur Öffnen/Schließen und Kundenvorprüfung.
 */
public class InnentuerenControl {

    private final InnentuerenView innentuerenView;
    private final KundeModel kundeModel;

    public InnentuerenControl() {
        Stage stageInnentueren = new Stage();
        stageInnentueren.initModality(Modality.APPLICATION_MODAL);
        this.kundeModel = KundeModel.getInstance();
        this.innentuerenView = new InnentuerenView(this, stageInnentueren);
    }
    
    public void oeffneInnenturenView() {
        leseInnentuerenSonderwuensche();
        innentuerenView.oeffneInnentuerenView();
    }

    public void leseInnentuerenSonderwuensche() {
        int[][] swInnentueren = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.INNENTUEREN.id);
        if (swInnentueren != null)
            innentuerenView.updateSwInView(swInnentueren);
    }
    
    // Entsprechende Task: Auswahl für die Kategorie „Innentüren“ persistieren
    @Deprecated
    public void speichereSonderwuensche(int[] innentuerenSw) {
        try {
            // Speichert ausschließlich für die Zielkategorie, ersetzt dort die Auswahl
            kundeModel.speichereSonderwuenscheFuerKategorie(
                innentuerenSw, 
                SwKategorie.INNENTUEREN.id
            );
            innentuerenView.zeigeInfo("Gespeichert", "Innentüren-Sonderwünsche wurden gespeichert.");
        } catch (Exception e) {
            e.printStackTrace();
            innentuerenView.zeigeFehler("Fehler", "Speichern der Innentüren-Sonderwünsche ist fehlgeschlagen.");
        }
    }
    @Deprecated
    public void speichereSonderwuensche(int[] innentuerenSw, int[][] innentuerenSwMitAnzahl) {
    	// Erst Konstellation prüfen
        if (!pruefeKonstellationSonderwuensche(innentuerenSwMitAnzahl))
        	return;
        
    	try {
            kundeModel.speichereSonderwuenscheFuerKategorie(
                innentuerenSw,
                innentuerenSwMitAnzahl,
                SwKategorie.INNENTUEREN.id
            );
            innentuerenView.zeigeInfo("Gespeichert", "Innentüren-Sonderwünsche wurden gespeichert.");
        } catch (Exception e) {
        	System.out.println("Sonderwünsche zu Innentüren konnten nicht gespeichert werden.");
            e.printStackTrace();
            innentuerenView.zeigeFehler("Fehler", "Speichern der Innentüren-Sonderwünsche ist fehlgeschlagen.");
        }
    }
    
    // Aktuellste Version
 	public void speichereSonderwuensche(int[][] innentuerenSwMitAnzahl) {
 		// Erst Konstellation prüfen
         if (!pruefeKonstellationSonderwuensche(innentuerenSwMitAnzahl)) {
             // Konflikt -> nicht speichern
             return;
         }
         
         try {
             kundeModel.speichereSonderwuenscheFuerKategorie_valide(
            		 innentuerenSwMitAnzahl,
                     SwKategorie.INNENTUEREN.id
             );
         } catch (Exception e) {
             System.out.println("Sonderwünsche zu Innentüren-Varianten konnten nicht gespeichert werden.");
             e.printStackTrace();
         }
 	} 

    
    // Aktuellste Version
 	public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl){
        boolean hausHatDG;
        try {
            hausHatDG = kundeModel.hatKundeDG();
        } catch (Exception e) {
            innentuerenView.zeigeKonfliktFenster("Fehler beim Prüfen des Haustyps",
                    "Es konnte nicht herausgefunden werden, ob das Haus ein Dachgeschoss hat");
            return false;
        }

        int[][] ausgewaehlteSwMitAnzahlAusDBGrundriss = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.GRUNDRISS.id);
        assert ausgewaehlteSwMitAnzahlAusDBGrundriss != null;
        boolean tuerKuecheVorhanden = false;
        boolean groszesZimmerOGVorhanden = false;
        boolean abgetrennterTreppenraum = false;
        boolean ausfuehrungBad = false;
        for (int[] swMitAnzahlGrundriss: ausgewaehlteSwMitAnzahlAusDBGrundriss) {
            if (swMitAnzahlGrundriss[0] == Sw.TUER_KUECHE.id) {
                tuerKuecheVorhanden = true;
            } else if(swMitAnzahlGrundriss[0] == Sw.GROSSES_ZIMMER_OG.id) {
                groszesZimmerOGVorhanden = true;
            } else if(swMitAnzahlGrundriss[0] == Sw.TREPPENRAUM_DG.id) {
                abgetrennterTreppenraum = true;
            } else if(swMitAnzahlGrundriss[0] == Sw.AUSFUEHRUNG_BAD_DG.id) {
                ausfuehrungBad = true;
            }
        }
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

        String text = "";

        int[] swKlarglasTuerInnen  = null;
        int[] swMilchglasTuerInnen = null;

        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl) {
            switch(Sw.findeMitId(swMitAnzahl[0])) {
                case KLARGLAS_TUER_INNEN -> {
                    swKlarglasTuerInnen = swMitAnzahl;
                    if (swMitAnzahl[1] > tuerenAnzahl) {
                        text += String.format("Die Anzahl der ausgewählten '%s' (%d) überschreitet die mögliche Anzahl (%d).\n",
                                "Klarglas Tueren", swMitAnzahl[1], tuerenAnzahl);
                    }
                }
                case MILCHGLAS_TUER_INNEN -> {
                    swMilchglasTuerInnen = swMitAnzahl;
                    if (swMitAnzahl[1] > tuerenAnzahl) {
                        text += String.format("Die Anzahl der ausgewählten '%s' (%d) überschreitet die mögliche Anzahl (%d).\n",
                                "Milchglas Tueren", swMitAnzahl[1], tuerenAnzahl);
                    }
                }
                case HOLZTUER_GARAGE -> {
                    if (!hausHatDG) {
                        text += String.format("Die Auswahl '%s' ist nur möglich, wenn das Haus ein Dachgeschoss hat.\n", Sw.idZuText(Sw.HOLZTUER_GARAGE.id));
                    }
                }
            }
        }

        if (swKlarglasTuerInnen != null && swMilchglasTuerInnen != null) {
            int gesamtAnzahl = swKlarglasTuerInnen[1] + swMilchglasTuerInnen[1];
            if (gesamtAnzahl > tuerenAnzahl) {
                text += String.format("Die kombinierte Anzahl der ausgewählten '%s' (%d) und '%s' (%d) überschreitet die mögliche Anzahl (%d).\n",
                        "Klarglas Tueren", swKlarglasTuerInnen[1],
                        "Milchglas Tueren", swMilchglasTuerInnen[1],
                        tuerenAnzahl);
            }
        }

        // Wenn mindestens ein Verstoß, zeige alle Verstöße und gebe false zurück
        if (!text.isEmpty()) {
            innentuerenView.zeigeKonfliktFenster("Konstellation nicht erlaubt", text);
            return false;
        }
        return true;
 	}
 	
 	public void exportiereSonderwuenscheAlsCsv(int[][] innentuerenSwMitAnzahl) {
 	    try { 
 	        if (innentuerenSwMitAnzahl == null || innentuerenSwMitAnzahl.length == 0) {
 	            innentuerenView.zeigeInfo("Export", "Keine Sonderwünsche zu Innentüren vorhanden.");
 	            return;
 	        }
 	       
 	        // Kundendaten
 	        if (kundeModel.getKunde() == null) {
 	            innentuerenView.zeigeFehler("Export fehlgeschlagen", "Kein Kunde ausgewählt.");
 	            return;
 	        }

 	        int kundennummer = kundeModel.getKunde().getIdKunde();
 	        String nachname = kundeModel.getKunde().getNachname();
 	        
 	        String dateiname = kundennummer + "_" + nachname + "_Innentueren.csv";
 	        File file = new File(dateiname);

 	        try (FileWriter writer = new FileWriter(file)) {
 	            writer.write("Sonderwunsch;Anzahl;Einzelpreis;Gesamtpreis\n");

 	            for (int[] sw : innentuerenSwMitAnzahl) {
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

 	        innentuerenView.zeigeInfo(
 	            "Export erfolgreich",
 	            "CSV-Datei wurde erstellt:\n" + file.getAbsolutePath()
 	        );

 	    } catch (Exception e) {
 	        e.printStackTrace();
 	        innentuerenView.zeigeFehler(
 	            "Export fehlgeschlagen",
 	            "Die CSV-Datei konnte nicht erstellt werden."
 	        );
 	    }
 	}


}
