package test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import business.kunde.Sw;

public class SanitaerinstallationAnzeigeTest {

	@Test
	public void testAusgewaehlteSonderwuenscheIds() {

		// Simulierte gespeicherte Sonderwünsche
		int[][] ausgewaehlteSw = { { Sw.WASCHBECKEN_OG_GROSS.id, 1 }, { Sw.DUSCHE_DG_TIEF.id, 1 } };

		boolean waschbeckenOG = false;
		boolean waschbeckenDG = false;
		boolean duscheOG = false;
		boolean duscheDG = false;

		for (int[] sw : ausgewaehlteSw) {
			switch (Sw.findeMitId(sw[0])) {
			case WASCHBECKEN_OG_GROSS:
				waschbeckenOG = true;
				break;
			case WASCHBECKEN_DG_GROSS:
				waschbeckenDG = true;
				break;
			case DUSCHE_OG_TIEF:
				duscheOG = true;
				break;
			case DUSCHE_DG_TIEF:
				duscheDG = true;
				break;
			default:
				break;
			}
		}

		assertTrue(waschbeckenOG);
		assertFalse(waschbeckenDG);
		assertFalse(duscheOG);
		assertTrue(duscheDG);
	}
}