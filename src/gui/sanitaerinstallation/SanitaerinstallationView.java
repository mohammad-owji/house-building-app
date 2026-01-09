package gui.sanitaerinstallation;

import java.util.Vector;

import business.kunde.Sw;
import gui.basis.BasisView;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class SanitaerinstallationView extends BasisView {

	private SanitaerinstallationControl sanitaerControl;

	// --- GUI-Elemente ---
	private Label lblWaschbeckenOGGross = new Label(Sw.WASCHBECKEN_OG_GROSS.bes);
	private TextField txtWaschbeckenOGGross = new TextField();
	private Label lblWaschbeckenOGGrossEuro = new Label("Euro");
	private CheckBox chckBxWaschbeckenOGGross = new CheckBox();

	private Label lblWaschbeckenDGGross = new Label(Sw.WASCHBECKEN_DG_GROSS.bes);
	private TextField txtWaschbeckenDGGross = new TextField();
	private Label lblWaschbeckenDGGrossEuro = new Label("Euro");
	private CheckBox chckBxWaschbeckenDGGross = new CheckBox();

	private Label lblDuscheOGTief = new Label(Sw.DUSCHE_OG_TIEF.bes);
	private TextField txtDuscheOGTief = new TextField();
	private Label lblDuscheOGTiefEuro = new Label("Euro");
	private CheckBox chckBxDuscheOGTief = new CheckBox();

	private Label lblDuscheDGTief = new Label(Sw.DUSCHE_DG_TIEF.bes);
	private TextField txtDuscheDGTief = new TextField();
	private Label lblDuscheDGTiefEuro = new Label("Euro");
	private CheckBox chckBxDuscheDGTief = new CheckBox();

	public SanitaerinstallationView(SanitaerinstallationControl sanitaerControl, Stage stage) {
		super(stage);
		this.sanitaerControl = sanitaerControl;
		stage.setTitle("Sonderwünsche zur Sanitärinstallation");
		initKomponenten();
	}

	protected void initKomponenten() {
		super.initKomponenten();
		super.getLblSonderwunsch().setText("Sanitärinstallation");

		int row = 1;
		int column = 0;
		// super.getGridPaneSonderwunsch().add(Element, Spalte, Zeile);
		// Zeile 1
		getGridPaneSonderwunsch().add(lblWaschbeckenOGGross, column++, row);
		getGridPaneSonderwunsch().add(txtWaschbeckenOGGross, column++, row);
		txtWaschbeckenOGGross.setEditable(false);
		txtWaschbeckenOGGross.setText("" + Sw.WASCHBECKEN_OG_GROSS.preis);
		getGridPaneSonderwunsch().add(lblWaschbeckenOGGrossEuro, column++, row);
		getGridPaneSonderwunsch().add(chckBxWaschbeckenOGGross, column++, row);
		row++;
		column = 0;

		// Zeile 2
		getGridPaneSonderwunsch().add(lblWaschbeckenDGGross, column++, row);
		getGridPaneSonderwunsch().add(txtWaschbeckenDGGross, column++, row);
		txtWaschbeckenDGGross.setEditable(false);
		txtWaschbeckenDGGross.setText("" + Sw.WASCHBECKEN_DG_GROSS.preis);
		getGridPaneSonderwunsch().add(lblWaschbeckenDGGrossEuro, column++, row);
		getGridPaneSonderwunsch().add(chckBxWaschbeckenDGGross, column++, row);
		row++;
		column = 0;

		// Zeile 3
		getGridPaneSonderwunsch().add(lblDuscheOGTief, column++, row);
		getGridPaneSonderwunsch().add(txtDuscheOGTief, column++, row);
		txtDuscheOGTief.setEditable(false);
		txtDuscheOGTief.setText("" + Sw.DUSCHE_OG_TIEF.preis);
		getGridPaneSonderwunsch().add(lblDuscheOGTiefEuro, column++, row);
		getGridPaneSonderwunsch().add(chckBxDuscheOGTief, column++, row);
		row++;
		column = 0;

		// Zeile 4
		getGridPaneSonderwunsch().add(lblDuscheDGTief, column++, row);
		getGridPaneSonderwunsch().add(txtDuscheDGTief, column++, row);
		txtDuscheDGTief.setEditable(false);
		txtDuscheDGTief.setText("" + Sw.DUSCHE_DG_TIEF.preis);
		getGridPaneSonderwunsch().add(lblDuscheDGTiefEuro, column++, row);
		getGridPaneSonderwunsch().add(chckBxDuscheDGTief, column++, row);
		row++;
		column = 0;
	}

	public void oeffneSanitaerinstallationView() {
		super.oeffneBasisView();
	}

	private void leseSanitaerinstallationSonderwuensche() {
		sanitaerControl.leseSanitaerinstallationSonderwuensche();
	}

	@Override
	protected void exportiereSonderwuenscheAlsCsv() {
	    int[][] daten = checkboxenZuAnzahlSonderwuensche();
	    sanitaerControl.exportiereSonderwuenscheAlsCsv(daten);
	}


	@Override
	protected void berechneUndZeigePreisSonderwuensche() {
	    if (!sanitaerControl.pruefeKonstellationSonderwuensche(
	            checkboxenZuAnzahlSonderwuensche()))
	        return;

	    double preis = 0.0;

	    if (chckBxWaschbeckenOGGross.isSelected())
	        preis += Sw.WASCHBECKEN_OG_GROSS.preis;
	    if (chckBxWaschbeckenDGGross.isSelected())
	        preis += Sw.WASCHBECKEN_DG_GROSS.preis;
	    if (chckBxDuscheOGTief.isSelected())
	        preis += Sw.DUSCHE_OG_TIEF.preis;
	    if (chckBxDuscheDGTief.isSelected())
	        preis += Sw.DUSCHE_DG_TIEF.preis;

	    txtGesamt.setText(String.format("%.2f", preis));
	}


	@Override
	protected void speichereSonderwuensche() {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean[] holeIsSelectedFuerCheckboxen() {
		// TODO Auto-generated method stub
		return null;
	}

	@Deprecated
	@Override
	public void updateSwCheckboxen(int[] ausgewaehlteSw) {
		// TODO Auto-generated method stub

	}

	@Override
	public void updateSwInView(int[][] ausgewaehlteSw) {

		// Alle Checkboxen zurücksetzen
		chckBxWaschbeckenOGGross.setSelected(false);
		chckBxWaschbeckenDGGross.setSelected(false);
		chckBxDuscheOGTief.setSelected(false);
		chckBxDuscheDGTief.setSelected(false);

		if (ausgewaehlteSw == null)
			return;

		for (int[] sw : ausgewaehlteSw) {
			if (sw == null || sw.length == 0)
				continue;

			switch (Sw.findeMitId(sw[0])) {

			case WASCHBECKEN_OG_GROSS:
				chckBxWaschbeckenOGGross.setSelected(true);
				break;

			case WASCHBECKEN_DG_GROSS:
				chckBxWaschbeckenDGGross.setSelected(true);
				break;

			case DUSCHE_OG_TIEF:
				chckBxDuscheOGTief.setSelected(true);
				break;

			case DUSCHE_DG_TIEF:
				chckBxDuscheDGTief.setSelected(true);
				break;

			default:
				System.out.println("Unbekannte Sonderwunsch-ID (Sanitärinstallation): " + sw[0]);
			}
		}
	}
	
	public void zeigeInfo(String titel, String nachricht) {
		Alert a = new Alert(Alert.AlertType.INFORMATION);
		a.setTitle(titel);
		a.setHeaderText(null);
		a.setContentText(nachricht);
		a.showAndWait();
	}

	@Deprecated
	@Override
	protected int[] checkboxenZuIntArray() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected int[][] checkboxenZuAnzahlSonderwuensche() {
	    Vector<int[]> v = new Vector<>();

	    if (chckBxWaschbeckenOGGross.isSelected())
	        v.add(new int[]{ Sw.WASCHBECKEN_OG_GROSS.id, 1 });

	    if (chckBxWaschbeckenDGGross.isSelected())
	        v.add(new int[]{ Sw.WASCHBECKEN_DG_GROSS.id, 1 });

	    if (chckBxDuscheOGTief.isSelected())
	        v.add(new int[]{ Sw.DUSCHE_OG_TIEF.id, 1 });

	    if (chckBxDuscheDGTief.isSelected())
	        v.add(new int[]{ Sw.DUSCHE_DG_TIEF.id, 1 });

	    return getAlleTupel(v);
	}


	@Override
	protected int[][] getAlleTupel(Vector<int[]> v) {
	    int[][] result = new int[v.size()][];
	    for (int i = 0; i < v.size(); i++) {
	        result[i] = v.get(i);
	    }
	    return result;
	}


}