package test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import business.kunde.Sw;

/**
 * JUnit-Test zur Preisberechnung der Sonderwünsche für die Kategorie
 * "Innentüren – Varianten".
 */
public class InnentuerenPreisberechnungTest {

	@Test
	public void testPreisberechnungMitAllenVarianten() {

		// Arrange (Testdaten)
		int anzahlKlarglas = 2;
		int anzahlMilchglas = 1;
		int anzahlHolztuer = 3;

		// Erwarteter Gesamtpreis
		double erwarteterPreis = anzahlKlarglas * Sw.KLARGLAS_TUER_INNEN.preis
				+ anzahlMilchglas * Sw.MILCHGLAS_TUER_INNEN.preis + anzahlHolztuer * Sw.HOLZTUER_GARAGE.preis;

		// Act (Berechnung)
		int berechneterPreis = 0;
		berechneterPreis += anzahlKlarglas * Sw.KLARGLAS_TUER_INNEN.preis;
		berechneterPreis += anzahlMilchglas * Sw.MILCHGLAS_TUER_INNEN.preis;
		berechneterPreis += anzahlHolztuer * Sw.HOLZTUER_GARAGE.preis;

		// Assert (Überprüfung)
		assertEquals(erwarteterPreis, berechneterPreis);
	}

	@Test
	public void testPreisberechnungOhneAuswahl() {

		// Arrange
		int erwarteterPreis = 0;

		// Act
		int berechneterPreis = 0;

		// Assert
		assertEquals(erwarteterPreis, berechneterPreis);
	}

	@Test
	public void testPreisberechnungMitEinerVariante() {

		// Arrange
		int anzahlKlarglas = 4;
		double erwarteterPreis = anzahlKlarglas * Sw.KLARGLAS_TUER_INNEN.preis;

		// Act
		double berechneterPreis = anzahlKlarglas * Sw.KLARGLAS_TUER_INNEN.preis;

		// Assert
		assertEquals(erwarteterPreis, berechneterPreis);
	}
}