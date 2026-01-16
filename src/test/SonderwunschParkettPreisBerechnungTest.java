package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import business.kunde.Sw;

public class SonderwunschParkettPreisBerechnungTest {
    boolean LHD_M_ESS_EG;
    boolean LHD_M_KUECHE_EG;
    boolean SP_ESS_EG;
    boolean SP_KUECHE_EG;
    boolean LHD_M_OG;
    boolean SP_OG;
    boolean LHD_M_KOMPLETT_DG;
    boolean LDH_M_OHNE_BAD_DG;
    boolean SP_KOMPLETT_DG;
    boolean SP_OHNE_BAD_DG;

    @BeforeEach
    void setUp() {
        LHD_M_ESS_EG = false;
        LHD_M_KUECHE_EG = false;
        SP_ESS_EG = false;
        SP_KUECHE_EG = false;
        LHD_M_OG = false;
        SP_OG = false;
        LHD_M_KOMPLETT_DG = false;
        LDH_M_OHNE_BAD_DG = false;
        SP_KOMPLETT_DG = false;
        SP_OHNE_BAD_DG = false;

    }

    @Test
    void testBerechnungSonderwuenschezuParkett() {
        // ------------------------------
        // Vorbereitung: Checkboxen setzen
        // ------------------------------
        LHD_M_ESS_EG = true;
        LHD_M_KUECHE_EG = true;
        SP_ESS_EG = true;
        SP_KUECHE_EG = true;
        LHD_M_OG = true;

        // Vordefinierter Preis
        double gesamtpreis = 8860.0;
        assertEquals(berechneUndZeigePreisSonderwuensche(), gesamtpreis);
    }

    @Test
    void testKeineCheckboxAusgewaehlt() {
        double gesamtpreis = 0.0;
        assertEquals(berechneUndZeigePreisSonderwuensche(), gesamtpreis);
    }

    public double berechneUndZeigePreisSonderwuensche() {
        double preis = 0.0;

        if (LHD_M_ESS_EG)
            preis += Sw.ABSTELL_TERRASSE_EG.preis;
        if (LHD_M_KUECHE_EG)
            preis += Sw.VEA_MARKISE_EG.preis;
        if (SP_ESS_EG)
            preis += Sw.VEA_MARKISE_DG.preis;
        if (SP_KUECHE_EG)
            preis += Sw.E_MARKISE_EG.preis;
        if (LHD_M_OG)
            preis += Sw.E_MARKISE_DG.preis;
        if (SP_OG)
            preis += Sw.EA_GARAGENTOR.preis;
        if (LHD_M_KOMPLETT_DG)
            preis += Sw.ST_GARAGENTOR.preis;
        if (LDH_M_OHNE_BAD_DG)
            preis += Sw.EA_GARAGENTOR.preis;
        if (SP_KOMPLETT_DG)
            preis += Sw.ST_GARAGENTOR.preis;
        if (SP_OHNE_BAD_DG)
            preis += Sw.EA_GARAGENTOR.preis;

        return preis;
    }
}
