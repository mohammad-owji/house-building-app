package gui.sanitaerinstallation;

import business.kunde.KundeModel;
import business.kunde.Sw;
import business.kunde.SwKategorie;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.util.Vector;

public class SanitaerinstallationControl {
	
	private final SanitaerinstallationView sanitaerView;
	private final KundeModel kundeModel;
	
	public SanitaerinstallationControl() {
		Stage stage = new Stage();
		stage.initModality(Modality.APPLICATION_MODAL);
		kundeModel = KundeModel.getInstance();
		this.sanitaerView = new SanitaerinstallationView(this, stage);
	}
	
	public void oeffneSanitaerinstallationView() {
		leseSanitaerinstallationSonderwuensche();
		sanitaerView.oeffneSanitaerinstallationView();
	}
	
	public void leseSanitaerinstallationSonderwuensche() {
		int[][] swSanitaer = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.SANITAERINSTALLATION.id);
		if (swSanitaer != null)
			sanitaerView.updateSwInView(swSanitaer);
	}
	
	public void speichereSonderwuensche(int[][] sanitaerSwMitAnzahl) {
		// TODO
	}
	
	public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl){
        // Prüfe, ob DG vorhanden ist
        boolean hausHatDG;
        try {
            hausHatDG = kundeModel.hatKundeDG();
        } catch (Exception e) {
            sanitaerView.zeigeKonfliktFenster("Fehler beim Prüfen des Haustyps",
                    "Es konnte nicht herausgefunden werden, ob das Haus ein Dachgeschoss hat");
            return false;
        }

        String text = "";

        // Aussenanlagen-Varianten haben alle Anzahl 0 oder 1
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
                        text += "" + Sw.idZuText(Sw.WASCHBECKEN_DG_GROSS) + " kann nicht ohne Dachgeschoss ausgewählt werden";
                    break;
                case DUSCHE_OG_TIEF: // 6.3 nur wenn nicht 6.1
                    if (swOhneAnzahl.contains(Sw.WASCHBECKEN_OG_GROSS.id))
                        text += "" + Sw.idZuText(Sw.DUSCHE_OG_TIEF) + " kann nicht mit " +
                                Sw.idZuText(Sw.WASCHBECKEN_OG_GROSS) + " ausgewählt werden\n";
                    break;
                case DUSCHE_DG_TIEF: // 6.4 nur wenn nicht 6.2
                    if (swOhneAnzahl.contains(Sw.WASCHBECKEN_DG_GROSS.id))
                        text += "" + Sw.idZuText(Sw.DUSCHE_DG_TIEF) + " kann nicht mit " +
                                Sw.idZuText(Sw.WASCHBECKEN_DG_GROSS) + " ausgewählt werden\n";
                    break;
                default:
                    break;
            }
        }

        // Wenn mindestens ein Verstoß, zeige alle Verstöße und gebe false zurück
        if (!text.isEmpty()) {
            sanitaerView.zeigeKonfliktFenster("Konstellation nicht erlaubt", text);
            return false;
        }
        return true;
	}
	
	public void exportiereSonderwuenscheAlsCsv(int[][] sanitaerSwMitAnzahl) {
	    try {
	        if (sanitaerSwMitAnzahl == null || sanitaerSwMitAnzahl.length == 0) {
	            sanitaerView.zeigeInfo(
	                "Export",
	                "Keine Sonderwünsche zur Sanitärinstallation vorhanden."
	            );
	            return;
	        }

	        if (kundeModel.getKunde() == null) {
	            sanitaerView.zeigeInfo(
	                "Export fehlgeschlagen",
	                "Kein Kunde ausgewählt."
	            );
	            return;
	        }

	        int kundennummer = kundeModel.getKunde().getIdKunde();
	        String nachname = kundeModel.getKunde().getNachname();

	        String dateiname =
	            kundennummer + "_" + nachname + "_Sanitaerinstallation.csv";
	        File file = new File(dateiname);

	        try (FileWriter writer = new FileWriter(file)) {
	            writer.write("Sonderwunsch;Anzahl;Einzelpreis;Gesamtpreis\n");

	            for (int[] sw : sanitaerSwMitAnzahl) {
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

	        sanitaerView.zeigeInfo(
	            "Export erfolgreich",
	            "CSV-Datei wurde erstellt:\n" + file.getAbsolutePath()
	        );

	    } catch (Exception e) {
	        e.printStackTrace();
	        sanitaerView.zeigeInfo(
	            "Export fehlgeschlagen",
	            "Die CSV-Datei konnte nicht erstellt werden."
	        );
	    }
	}

}
