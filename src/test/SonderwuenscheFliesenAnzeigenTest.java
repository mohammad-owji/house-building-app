package test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Vector;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import gui.fliesen.FliesenView;
import javafx.stage.Stage;
import business.kunde.Sw;

/*
 * Hinweis: Fürs Holen der Ausgewhälten Sonderwünsche zu Fliesen ist die Klasse
 * SonderwuenscheDAOImplementation zuständig, welche hier NICHT getestet wird.
 * FliesenControl ruft zum Anzeigen der ausgewählten Optionen
 * SonderwuenscheDAOImplementation.gibAusgewaehlteSwAusDb(...) für die Daten auf
 * und aktualisiert Checkboxen mit FliesenView.updateFliesenCheckboxen(...).
 * 
 * Nur FliesenView.updateFliesenCheckboxen(...) wird hier getestet.
 *  
 */

class SonderwuenscheFliesenAnzeigenTest {

	private Stage stage;
	private FliesenView fliesenView;

	@BeforeEach
	void setUp() throws Exception {
		stage = new Stage();
		fliesenView = new FliesenView(null, stage); // Control nicht benötigt
	}

	@AfterEach
	void tearDown() throws Exception {
		stage = null;
		fliesenView = null;
	}

	@Test
	void anfangsAlleFalse() {
		// Keine Checkbox sollte ausgewählt sein
		int[][] result = fliesenView.checkboxenZuAnzahlSonderwuensche();
		assertTrue(result.length == 0);
	}

	@Test
	void zweiNachAuswahlTrue() {
		// 701 und 702 sind ausgewählt
		fliesenView.updateSwInView(new int[][] {
			{Sw.F_KUECHE_EG_OHNE.id, 1},
			{Sw.F_BAD_OG_OHNE.id, 1}
		});
		
		int[][] result = fliesenView.checkboxenZuAnzahlSonderwuensche();
		Vector<Integer> v = new Vector<>();
		for (int[] sw: result)
			v.add(sw[0]);
		
		assertTrue(v.contains(Sw.F_KUECHE_EG_OHNE.id));
		assertTrue(v.contains(Sw.F_BAD_OG_OHNE.id));
	}

	@Test
	void nachNullAlleFalse() {
		// 701 und 702 sind ausgewählt (aus Test zweiNachAuswahlTrue)
		fliesenView.updateSwInView(new int[][] {
			{Sw.F_KUECHE_EG_OHNE.id, 1},
			{Sw.F_BAD_OG_OHNE.id, 1}
		});

		// null sollte Auwahl aufheben
		fliesenView.updateSwInView(null);
		
		int[][] result = fliesenView.checkboxenZuAnzahlSonderwuensche();
		assertTrue(result.length == 0);
	}

	@Test
	void alleTrue() {
		// Alle Checkboxen auswählen
		fliesenView.updateSwInView(new int[][] {
			{Sw.F_KUECHE_EG_OHNE.id, 1},
			{Sw.F_BAD_OG_OHNE.id, 1},
			{Sw.F_KUECHE_EG_GROSS.id, 1},
			{Sw.F_BAD_OG_GROSS.id, 1},
			{Sw.F_BAD_DG.id, 1},
			{Sw.F_BAD_DG_GROSS.id, 1},
		});
		
		int[][] result = fliesenView.checkboxenZuAnzahlSonderwuensche();
		Vector<Integer> v = new Vector<>();
		for (int[] sw: result)
			v.add(sw[0]);
		
		assertTrue(v.contains(Sw.F_KUECHE_EG_OHNE.id));
		assertTrue(v.contains(Sw.F_BAD_OG_OHNE.id));
		assertTrue(v.contains(Sw.F_KUECHE_EG_GROSS.id));
		assertTrue(v.contains(Sw.F_BAD_OG_GROSS.id));
		assertTrue(v.contains(Sw.F_BAD_DG.id));
		assertTrue(v.contains(Sw.F_BAD_DG_GROSS.id));
	}

	@Test
	void nurNochZweiTrue() {
		// Alle Checkboxen auswählen (aus Test alleTrue)
		fliesenView.updateSwInView(new int[][] {
			{Sw.F_KUECHE_EG_OHNE.id, 1},
			{Sw.F_BAD_OG_OHNE.id, 1},
			{Sw.F_KUECHE_EG_GROSS.id, 1},
			{Sw.F_BAD_OG_GROSS.id, 1},
			{Sw.F_BAD_DG.id, 1},
			{Sw.F_BAD_DG_GROSS.id, 1},
		});

		// Nur 703 und 705 auswählen
		fliesenView.updateSwInView(new int[][] {
			{Sw.F_KUECHE_EG_GROSS.id, 1},
			{Sw.F_BAD_DG.id, 1},
		});
		
		int[][] result = fliesenView.checkboxenZuAnzahlSonderwuensche();
		Vector<Integer> v = new Vector<>();
		for (int[] sw: result)
			v.add(sw[0]);
		
		
		assertTrue(v.contains(Sw.F_KUECHE_EG_GROSS.id));
		assertTrue(v.contains(Sw.F_BAD_DG.id));
	}

}
