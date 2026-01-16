package gui.fenster;

import java.io.File;
import java.io.FileWriter;
import java.util.Arrays;
import java.util.Vector;

import business.kunde.KundeModel;
import business.kunde.Sw;
import business.kunde.SwKategorie;
import javafx.stage.Modality;
import javafx.stage.Stage;

/*
 * Klasse, welche das Fenster mit den Sonderwuenschen zu Fenstern und
 * Außentueren kontrolliert.
 */
public final class FensterControl {

	private FensterView fensterView;
	private KundeModel kundeModel;

	public FensterControl() {
		Stage stageFenster = new Stage();
		stageFenster.initModality(Modality.APPLICATION_MODAL);
		this.kundeModel = KundeModel.getInstance();
		this.fensterView = new FensterView(this, stageFenster);
	}

	public void oeffneFensterView() {
		this.leseFensterSonderwuensche();
		this.fensterView.oeffneFensterView();
	}

	public void leseFensterSonderwuensche() {
		int[][] ausgewaehlteSw = kundeModel.gibAusgewaehlteSwMitAnzahlAusDb(SwKategorie.FENSTER_AUSSENTUEREN.id);
		if (ausgewaehlteSw != null) {
			this.fensterView.updateSwInView(ausgewaehlteSw);
		}
	}

	// Aktuellste Version
	public void speichereSonderwuensche(int[][] fensterSwMitAnzahl) {
		// Erst Konstellation prüfen
		if (!pruefeKonstellationSonderwuensche(fensterSwMitAnzahl)) {
			// Konflikt -> nicht speichern
			return;
		}

		try {
			kundeModel.speichereSonderwuenscheFuerKategorie_valide(fensterSwMitAnzahl, SwKategorie.FENSTER_AUSSENTUEREN.id);
		} catch (Exception e) {
			System.out.println("Sonderwünsche zu Fenster und Aussentueren-Varianten konnten nicht gespeichert werden.");
			e.printStackTrace();
		}
	}

    public boolean pruefeKonstellationSonderwuensche(int[][] ausgewaehlteSwMitAnzahl){
        // Prüfe, ob DG vorhanden ist
        boolean hausHatDG;
        try {
            hausHatDG = kundeModel.hatKundeDG();
        } catch (Exception e) {
            fensterView.zeigeKonfliktFenster("Fehler beim Prüfen des Haustyps",
                    "Es konnte nicht herausgefunden werden, ob das Haus ein Dachgeschoss hat");
            return false;
        }

        String text = "";

        // Aussenanlagen-Varianten haben alle Anzahl 0 oder 1
        Vector<Integer> swOhneAnzahl = new Vector<Integer>();
        for (int[] swMitAnzahl: ausgewaehlteSwMitAnzahl)
            if (swMitAnzahl[1] == 1)
                swOhneAnzahl.add(swMitAnzahl[0]);

        // 3.2 falls DG
        // 3.7 falls 3.4
        // 3.8 falls 3.5
        // 3.9 falls 3.6
        // aus Trello > Backlog > "[Info] Konstellation an Sonderwünschen"

        // Durch ausgewaehlteSwMitAnzahl iterieren
        for (int swId: swOhneAnzahl) {
            switch (Sw.findeMitId(swId)) { // Enum über id an Index 0 holen
                case STUEREN_DACHTERRASSE: // 3.2 nur wenn DG
                    if (!hausHatDG)
                        text += "" + Sw.idZuText(Sw.STUEREN_DACHTERRASSE) + " kann nicht ohne Dachgeschoss ausgewählt werden";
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
            fensterView.zeigeKonfliktFenster("Konstellation nicht erlaubt", text);
            return false;
        }
        return true;
    }

    public static String erstelleCsvInhaltFenster(int[][] fensterSwMitAnzahl) {

		StringBuilder sb = new StringBuilder();
		sb.append("Sonderwunsch;Anzahl;Einzelpreis;Gesamtpreis\n");

		if (fensterSwMitAnzahl == null) {
			return sb.toString();
		}

		for (int[] sw : fensterSwMitAnzahl) {
			if (sw == null || sw.length != 2)
				continue;

			Sw sonderwunsch = Sw.findeMitId(sw[0]);
			int anzahl = sw[1];

			double einzelpreis = sonderwunsch.preis;
			double gesamtpreis = anzahl * einzelpreis;

			sb.append(sonderwunsch.bes).append(";").append(anzahl).append(";").append(einzelpreis).append(";")
					.append(gesamtpreis).append("\n");
		}

		return sb.toString();
	}

	public void exportiereSonderwuenscheAlsCsv(int[][] fensterSwMitAnzahl) {

		try {
			if (fensterSwMitAnzahl == null || fensterSwMitAnzahl.length == 0) {
				System.out.println("Export: Keine Sonderwünsche zu Fenstern/Außentüren vorhanden.");
				return;
			}

			if (kundeModel.getKunde() == null) {
				System.out.println("Export fehlgeschlagen: Kein Kunde ausgewählt.");
				return;
			}

			int kundennummer = kundeModel.getKunde().getIdKunde();
			String nachname = kundeModel.getKunde().getNachname();

			String dateiname = kundennummer + "_" + nachname + "_Fenster_Aussentueren.csv";
			File file = new File(dateiname);

			String csv = erstelleCsvInhaltFenster(fensterSwMitAnzahl);

			try (FileWriter writer = new FileWriter(file)) {
				writer.write(csv);
			}

			System.out.println("Export erfolgreich: " + file.getAbsolutePath());

		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Export fehlgeschlagen: Die CSV-Datei konnte nicht erstellt werden.");
		}
	}
}
