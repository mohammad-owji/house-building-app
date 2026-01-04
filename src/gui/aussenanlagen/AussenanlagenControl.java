package gui.aussenanlagen;

import java.io.File;
import java.io.FileWriter;
import java.util.Vector;

import business.kunde.KundeModel;
import business.kunde.Sw;
import business.kunde.SwKategorie;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AussenanlagenControl {
	
	private final AussenanlagenView aussenanlagenView;
	private final KundeModel kundeModel;
	
	public AussenanlagenControl() {
		Stage stage = new Stage();
		stage.initModality(Modality.APPLICATION_MODAL);
		kundeModel = KundeModel.getInstance();
		aussenanlagenView = new AussenanlagenView(this, stage);
	}
	
	public void oeffneAussenanlagenView() {
		leseAussenanlagenSonderwuensche();
		aussenanlagenView.oeffneAussenanlagenView();
	}
	
	public void leseAussenanlagenSonderwuensche() {
        int[][] swAussenanlagen = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.AUSSENANLAGEN.id);
        if (swAussenanlagen != null)
            aussenanlagenView.updateSwInView(swAussenanlagen);
	}

	
	// Aktuellse Version
	public void speichereSonderwuensche(int[][] aussenanlagenSwMitAnzahl) {
		// Erst Konstellation prüfen
        if (!pruefeKonstellationSonderwuensche(aussenanlagenSwMitAnzahl)) {
            // Konflikt -> nicht speichern
            return;
        }
        
        try {
            kundeModel.speichereSonderwuenscheFuerKategorie_valide(
            		aussenanlagenSwMitAnzahl,
                    SwKategorie.AUSSENANLAGEN.id
            );
        } catch (Exception e) {
            System.out.println("Sonderwünsche zu Aussenanlagen-Varianten konnten nicht gespeichert werden.");
            e.printStackTrace();
        }
	}


	public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl){
        // Prüfe, ob DG vorhanden ist
        boolean hausHatDG;
        try {
            hausHatDG = kundeModel.hatKundeDG();
        } catch (Exception e) {
            aussenanlagenView.zeigeKonfliktFenster("Fehler beim Prüfen des Haustyps",
                    "Es konnte nicht herausgefunden werden, ob das Haus ein Dachgeschoss hat");
            return false;
        }

        String text = "";

        for(int[] swMitAnzahl: ausgewaehlteSwMitAnzahl) {
            System.out.println("Ausgewählter Sonderwunsch ID: " + swMitAnzahl[0] +
                    " mit Anzahl: " + swMitAnzahl[1]);
        }

        // Grundriss-Varianten haben alle Anzahl 0 oder 1
        Vector<Integer> swOhneAnzahl = new Vector<Integer>();
        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl)
            if (swMitAnzahl[1] == 1)
                swOhneAnzahl.add(swMitAnzahl[0]);

        // 9.3 falls DG
        // 9.4 falls 9.2
        // 9.5 falls DG und 9.3
        // 9.6 falls DG
        // 9.7 falls DG und 9.6
        // aus Trello > Backlog > "[Info] Konstellation an Sonderwünschen"

        // Durch ausgewaehlteSwMitAnzahl iterieren
        for (int swId: swOhneAnzahl) {
            System.out.println(Sw.findeMitId(swId));
            switch (Sw.findeMitId(swId)) { // Enum über id an Index 0 holen
                case VEA_MARKISE_DG: // 9.3 nur wenn DG
                    if (!hausHatDG)
                        text += "" + Sw.idZuText(Sw.VEA_MARKISE_DG) + " kann nicht ohne Dachgeschoss ausgewählt werden";
                    break;
                case E_MARKISE_EG: // 9.4 nur wenn 9.2
                    if (!swOhneAnzahl.contains(Sw.VEA_MARKISE_EG.id))
                        text += "" + Sw.idZuText(Sw.E_MARKISE_EG) + " kann nicht ohne " +
                                Sw.idZuText(Sw.VEA_MARKISE_EG) + " ausgewählt werden\n";
                    if (!hausHatDG)
                        text += "" + Sw.idZuText(Sw.TREPPENRAUM_DG) + " kann nicht ohne Dachgeschoss ausgewählt werden";
                    break;
                case E_MARKISE_DG: // 9.5 nur wenn DG und 9.3
                    if (!hausHatDG || !swOhneAnzahl.contains(Sw.VEA_MARKISE_DG.id))
                        text += "" + Sw.idZuText(Sw.E_MARKISE_DG) + " kann nur mit Dachgeschoss und " +
                                Sw.idZuText(Sw.VEA_MARKISE_DG) + " ausgewählt werden\n";
                    break;
                case EA_GARAGENTOR: // 9.6 nur wenn DG
                    if (!hausHatDG)
                        text += "" + Sw.idZuText(Sw.EA_GARAGENTOR) + " kann nicht ohne Dachgeschoss ausgewählt werden";
                    break;
                case ST_GARAGENTOR: // 9.7 nur wenn DG und 9.6
                    if (!hausHatDG || !swOhneAnzahl.contains(Sw.EA_GARAGENTOR.id))
                        text += "" + Sw.idZuText(Sw.ST_GARAGENTOR) + " kann nur mit Dachgeschoss und " +
                                Sw.idZuText(Sw.EA_GARAGENTOR) + " ausgewählt werden\n";
                    break;
                default:
                    System.out.println("Sonderwunsch mit ID " + swId
                            + " hat keinen Fall beim Prüfen der Konstellation (Aussenanlagen-Varianten)");
                    break;
            }
        }

        // Wenn mindestens ein Verstoß, zeige alle Verstöße und gebe false zurück
        if (!text.isEmpty()) {
            System.out.println("Konflikte bei Sonderwünschen zu Aussenanlagen-Varianten:\n" + text);
            aussenanlagenView.zeigeKonfliktFenster("Konstellation nicht erlaubt", text);
            return false;
        }
        System.out.println("Konstellation der Sonderwünsche zu Aussenanlagen-Varianten ist valide.");
        return true;
	}
	
	public void exportiereSonderwuenscheAlsCsv(int[][] aussenanlagenSwMitAnzahl) {
	    try {
	        if (aussenanlagenSwMitAnzahl == null || aussenanlagenSwMitAnzahl.length == 0) {
	            aussenanlagenView.zeigeInfo(
	                "Export",
	                "Keine Sonderwünsche zu Außenanlagen vorhanden."
	            );
	            return;
	        }

	        if (kundeModel.getKunde() == null) {
	            aussenanlagenView.zeigeInfo(
	                "Export fehlgeschlagen",
	                "Kein Kunde ausgewählt."
	            );
	            return;
	        }

	        int kundennummer = kundeModel.getKunde().getIdKunde();
	        String nachname = kundeModel.getKunde().getNachname();

	        String dateiname =
	            kundennummer + "_" + nachname + "_Aussenanlagen.csv";
	        File file = new File(dateiname);

	        try (FileWriter writer = new FileWriter(file)) {
	            writer.write("Sonderwunsch;Anzahl;Einzelpreis;Gesamtpreis\n");

	            for (int[] sw : aussenanlagenSwMitAnzahl) {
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

	        aussenanlagenView.zeigeInfo(
	            "Export erfolgreich",
	            "CSV-Datei wurde erstellt:\n" + file.getAbsolutePath()
	        );

	    } catch (Exception e) {
	        e.printStackTrace();
	        aussenanlagenView.zeigeInfo(
	            "Export fehlgeschlagen",
	            "Die CSV-Datei konnte nicht erstellt werden."
	        );
	    }
	}
}
