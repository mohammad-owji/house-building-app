package test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import business.kunde.DatabaseConnection;
import business.kunde.Kunde;
import business.kunde.KundeDaoImplementation;
import business.kunde.KundeModel;
import business.kunde.SonderwuenscheDAOImplementation;

class KundeDaoImplementationTest {
	
	static Connection con = business.kunde.DatabaseConnection.getInstance().getConnection();
	
	private KundeDaoImplementation kundeDAO;
	
	// Fuer den Test benoetigten Variablen
	private final int HAUS_NUMMER = 22;
	private final String VORNAME = "Max";
	private final String NACHNAME = "Mustermann";
	private final String TELEFONNUMMER = "0123456789";
	private final String EMAIL = "max@mustermann.com";
	
	@BeforeEach
	public void setUp() throws Exception {
		kundeDAO = new KundeDaoImplementation();

		// AutoCommit aktivieren
		con.setAutoCommit(true);
		
		if (kundeDAO.istHausnummerBesetzt(HAUS_NUMMER)){
			int kundeID = kundeDAO.findByHausnummer(HAUS_NUMMER).getIdKunde();
			// Test Daten löschen
			try {
				System.out.println("Loesche Kunde mit der KundeID " + kundeID);
				kundeDAO.deleteKunde(kundeID);
			} catch (SQLException ignored) {
			}
		}
	}
	
	// Verbindung zur Datenbank trennen
	@AfterAll
	static void tearDown() throws SQLException {
		con.close();
	}

	// Ueberpruefen ob tatsächlich der uebergebene Kunde hinzugefuegt wurde
	// Es wird unter der Hausnummer geschaut
	// ob Vornamen, Nachnamen etc. übereinstimmen
	@Test
	void testAddKundeErfolgreich() throws SQLException {

		Kunde kunde = new Kunde(HAUS_NUMMER, VORNAME, NACHNAME, TELEFONNUMMER, EMAIL);

		KundeDaoImplementation kundeDAO = new KundeDaoImplementation();
		kundeDAO.add(kunde);

		// Kunden mit der Hausnummer aus der Datenbank Kunden Tabelle aufgreifen
		// Platzhalter ? mit Hausnummer ersetzen
		PreparedStatement ps = con.prepareStatement("SELECT * FROM Kunde WHERE Haus_Hausnr = ?");
		ps.setInt(1, HAUS_NUMMER);
		ResultSet rs = ps.executeQuery();

		// Es existiert ein Kunde mit der uebergebenden Hausnummer
		// Nun die Daten vergleichen
		assertTrue(rs.next(), "Kunde sollte in der DB existieren.");
		assertEquals(VORNAME, rs.getString("Vorname"));
		assertEquals(NACHNAME, rs.getString("Nachname"));
		assertEquals(TELEFONNUMMER, rs.getString("Telefon"));
		assertEquals(EMAIL, rs.getString("email"));
		rs.close();
		ps.close();

	}

	// Testen ob die KundenDaten
	// Leer sind und es dann dementprechend einen SQLException "wirft"
	@Test
	void testAddKundeLeereDaten() throws SQLException {

		KundeModel kundeModel = KundeModel.getInstance();

		Kunde kunde = new Kunde(0, VORNAME, NACHNAME, TELEFONNUMMER, EMAIL);
		Kunde kunde2 = new Kunde(HAUS_NUMMER, "", NACHNAME, TELEFONNUMMER, EMAIL);

		assertFalse(kundeModel.isValidCustomer(kunde, false), "Kunde sollte ungültig sein");
		assertFalse(kundeModel.isValidCustomer(kunde2, false), "Kunde sollte ungültig sein");

		// Weitere Leere Dateneingabe Tests
		/*
		 * Kunde kunde3 = new Kunde(HAUS_NUMMER, VORNAME, "", TELEFONNUMMER, EMAIL);
		 * Kunde kunde4 = new Kunde(HAUS_NUMMER, VORNAME, NACHNAME, "", EMAIL);
		 * kunde5 = new Kunde(0, vorname, nachname, TELEFONNUMMER, "");
		 * 
		 * assertFalse(kundeModel.isValidCustomer(kunde3),
		 * "Kunde sollte ungültig sein");
		 * assertFalse(kundeModel.isValidCustomer(kunde4),
		 * "Kunde sollte ungültig sein");
		 * assertFalse(kundeModel.isValidCustomer(kunde5),
		 * "Kunde sollte ungültig sein");
		 */
	}

	// Testen ob es eine Dopplung gibt.
	// quasi ob die Hausnummer schon besetzt ist.
	@Test
	void testAddKundeHausnummerDopplung() throws SQLException {

		Kunde kunde1 = new Kunde(HAUS_NUMMER, VORNAME, NACHNAME, TELEFONNUMMER, EMAIL);

		KundeDaoImplementation kundeDAO = new KundeDaoImplementation();
		kundeDAO.add(kunde1);

		// Kunde2
		// TestVariablen
		int hausNummer2 = HAUS_NUMMER;
		String vorname2 = "Erika";
		String nachname2 = "Mustermann";
		String telefonNummer2 = "0123456789";
		String eMail2 = "Erika@mustermann.com";

		Kunde kunde2 = new Kunde(hausNummer2, vorname2, nachname2, telefonNummer2, eMail2);

		KundeModel kundeModel = KundeModel.getInstance();

		assertFalse(kundeModel.isValidCustomer(kunde2, false), "Hausnummer ist besetzt");
	}

}
