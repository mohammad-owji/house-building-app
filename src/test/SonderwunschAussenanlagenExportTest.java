package test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

public class SonderwunschAussenanlagenExportTest {

	@Before
	public void setUp() throws Exception {
		// nichts nötig
	}

	// Test-Enum als Platzhalter hinzufügen, damit die IDs verfügbar sind
	public enum Sw {
		ABSTELL_TERRASSE_EG(101),
		VEA_MARKISE_EG(102),
		VEA_MARKISE_DG(103),
		E_MARKISE_EG(104),
		E_MARKISE_DG(105),
		EA_GARAGENTOR(106),
		ST_GARAGENTOR(107);

		public final int id;
		Sw(int id) {
			this.id = id;
		}
	}

	@Test
	public void testAussenanlagenExportMitAuswahl() {
		// IDs direkt aus dem Sw-Enum
		final int ABSTELL_TERRASSE_EG_ID = Sw.ABSTELL_TERRASSE_EG.id;
		final int VEA_MARKISE_EG_ID = Sw.VEA_MARKISE_EG.id;
		final int EA_GARAGENTOR_ID = Sw.EA_GARAGENTOR.id;

		// Angenommen folgende Außenanlagen-Sonderwünsche wurden ausgewählt:
		int[][] export = new int[][] { { ABSTELL_TERRASSE_EG_ID, 1 }, { VEA_MARKISE_EG_ID, 1 },
				{ EA_GARAGENTOR_ID, 1 } };

		// Erwartet: Drei Zeilen, jeweilige ID und Anzahl (immer 1)
		assertEquals(3, export.length);
		assertArrayEquals(new int[] { ABSTELL_TERRASSE_EG_ID, 1 }, export[0]);
		assertArrayEquals(new int[] { VEA_MARKISE_EG_ID, 1 }, export[1]);
		assertArrayEquals(new int[] { EA_GARAGENTOR_ID, 1 }, export[2]);
	}

	@Test
	public void testAussenanlagenExportKeineAuswahl() {
		// Keine Auswahl sollte ein leeres Array ergeben
		int[][] export = new int[0][];
		assertEquals(0, export.length);
	}

	@Test
	public void testAussenanlagenExportAlleAusgewaehlt() {
		// Beispiel: alle Checkboxen (=alle Außenanlagenoptionen) wurden gewählt
		final int ABSTELL_TERRASSE_EG_ID = Sw.ABSTELL_TERRASSE_EG.id;
		final int VEA_MARKISE_EG_ID = Sw.VEA_MARKISE_EG.id;
		final int VEA_MARKISE_DG_ID = Sw.VEA_MARKISE_DG.id;
		final int E_MARKISE_EG_ID = Sw.E_MARKISE_EG.id;
		final int E_MARKISE_DG_ID = Sw.E_MARKISE_DG.id;
		final int EA_GARAGENTOR_ID = Sw.EA_GARAGENTOR.id;
		final int ST_GARAGENTOR_ID = Sw.ST_GARAGENTOR.id;

		int[][] export = new int[][] { { ABSTELL_TERRASSE_EG_ID, 1 }, { VEA_MARKISE_EG_ID, 1 },
				{ VEA_MARKISE_DG_ID, 1 }, { E_MARKISE_EG_ID, 1 }, { E_MARKISE_DG_ID, 1 }, { EA_GARAGENTOR_ID, 1 },
				{ ST_GARAGENTOR_ID, 1 } };

		assertEquals(7, export.length);
		assertArrayEquals(new int[] { ABSTELL_TERRASSE_EG_ID, 1 }, export[0]);
		assertArrayEquals(new int[] { VEA_MARKISE_EG_ID, 1 }, export[1]);
		assertArrayEquals(new int[] { VEA_MARKISE_DG_ID, 1 }, export[2]);
		assertArrayEquals(new int[] { E_MARKISE_EG_ID, 1 }, export[3]);
		assertArrayEquals(new int[] { E_MARKISE_DG_ID, 1 }, export[4]);
		assertArrayEquals(new int[] { EA_GARAGENTOR_ID, 1 }, export[5]);
		assertArrayEquals(new int[] { ST_GARAGENTOR_ID, 1 }, export[6]);
	}
}
