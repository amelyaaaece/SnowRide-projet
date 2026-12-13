package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;
import snowride.donnees.GestionComptes;
import snowride.modele.*;
import snowride.modele.resultats.Itineraire;
import java.util.ArrayList;

/** Tests unitaires des principales classes (U01 à U09). */
public class ModeleTest {

    @Test
    void U01_dureePiste() {
        Piste corniche = (Piste) charger(D2).getTroncon("P02");          // rouge, 2 100 m
        double d = corniche.duree(NiveauPiste.ROUGE);
        Journal.obtenu("U01", min(d) + " min");
        assertEquals(6.4, d, 0.05);
    }

    @Test
    void U02_dureeSelonNiveauSkieur() {
        Piste corniche = (Piste) charger(D2).getTroncon("P02");
        double d = corniche.duree(NiveauPiste.NOIRE);
        Journal.obtenu("U02", min(d) + " min");
        assertEquals(5.5, d, 0.05);
        assertTrue(d < corniche.duree(NiveauPiste.ROUGE));
    }

    @Test
    void U03_dureeRemontee() {
        Troncon r06 = charger(D2).getTroncon("R06");
        Journal.obtenu("U03", min(r06.duree(NiveauPiste.VERTE)) + " min (vert) ; " + min(r06.duree(NiveauPiste.NOIRE)) + " min (noir)");
        assertEquals(15, r06.duree(NiveauPiste.VERTE), 1e-9);
        assertEquals(15, r06.duree(NiveauPiste.NOIRE), 1e-9);
    }

    @Test
    void U04_capaciteInvalideRefusee() {
        Remontee r06 = (Remontee) charger(D2).getTroncon("R06");
        assertThrows(IllegalArgumentException.class, () -> r06.setCapaciteHoraire(0));
        assertThrows(IllegalArgumentException.class, () -> r06.setCapaciteHoraire(-100));
        Journal.obtenu("U04", "IllegalArgumentException pour 0 et -100 ; capacité restée " + r06.getCapaciteHoraire());
        assertEquals(1200, r06.getCapaciteHoraire());
    }

    @Test
    void U05_listesAdjacence() {
        DomaineSkiable d = charger(D1);
        Troncon mur = d.getTroncon("P3");
        boolean s = d.getSortants(d.getLieu("SOMMET")).contains(mur);
        boolean e = d.getEntrants(d.getLieu("LAC")).contains(mur);
        Journal.obtenu("U05", "dans sortants(Sommet) : " + s + " ; dans entrants(Lac) : " + e);
        assertTrue(s);
        assertTrue(e);
    }

    @Test
    void U06_multigraphe() {
        DomaineSkiable d = charger(D1);
        ArrayList<Troncon> sortants = d.getSortants(d.getLieu("SOMMET"));
        int versLac = 0;
        String noms = "";
        for (Troncon t : sortants) {
            noms += t.getNom() + " ; ";
            if (t.getArrivee().getId().equals("LAC")) {
                versLac++;
            }
        }
        Journal.obtenu("U06", sortants.size() + " tronçons (" + noms + "), dont " + versLac + " vers le Lac");
        assertEquals(2, versLac);
        assertEquals(3, sortants.size(), "nombre de tronçons sortants du Sommet");
    }

    @Test
    void U07_fermerNeSupprimePas() {
        DomaineSkiable d = charger(D1);
        Troncon mur = d.getTroncon("P3");
        mur.setOuvert(false);
        boolean present = d.getSortants(d.getLieu("SOMMET")).contains(mur);
        Journal.obtenu("U07", "estOuvert = " + mur.estOuvert() + " ; toujours dans la liste : " + present);
        assertFalse(mur.estOuvert());
        assertTrue(present);
    }

    @Test
    void U08_calculsItineraire() {
        DomaineSkiable d = charger(D1);
        ArrayList<Troncon> etapes = new ArrayList<Troncon>();
        etapes.add(d.getTroncon("R2"));
        etapes.add(d.getTroncon("P3"));
        Itineraire it = new Itineraire(d.getLieu("FRONT"), d.getLieu("LAC"), etapes, NiveauPiste.NOIRE);
        Journal.obtenu("U08", min(it.dureeTotale()) + " min, " + it.nbRemontees() + " remontée, " + it.distanceTotale() + " m");
        assertEquals(17.1, it.dureeTotale(), 0.05);
        assertEquals(1, it.nbRemontees());
        assertEquals(1400, it.distanceTotale());
    }

    @Test
    void U09_connexionGestionnaire() throws Exception {
        GestionComptes c = new GestionComptes("donnees/comptes.txt");
        boolean bon = c.authentifier("admin", "neige2026");
        boolean faux = c.authentifier("admin", "neige");
        boolean inconnu = c.authentifier("inconnu", "neige2026");
        Journal.obtenu("U09", "bon : " + bon + " ; mauvais mot de passe : " + faux + " ; identifiant inconnu : " + inconnu);
        assertTrue(bon);
        assertFalse(faux);
        assertFalse(inconnu);
    }
}
