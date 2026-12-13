package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;
import snowride.algorithmes.*;
import snowride.modele.*;
import snowride.modele.resultats.*;
import java.util.ArrayList;

/** Tests des algorithmes (A01 à A21). */
public class AlgorithmesTest {

    private Itineraire chemin(DomaineSkiable d, String dep, String arr, CriteresRecherche c) {
        return new Dijkstra().plusCourtChemin(d, d.getLieu(dep), d.getLieu(arr), c);
    }

    private String decrire(Itineraire it) {
        if (it == null) {
            return "aucun itinéraire";
        }
        return it.etapesEnTexte() + " ; " + min(it.dureeTotale()) + " min ; " + it.nbRemontees() + " remontée(s)";
    }

    // ---------------------------------------------------------------- Dijkstra

    @Test
    void A01_itinerairePlusRapide() {
        Itineraire it = chemin(charger(D1), "FRONT", "LAC", new CriteresRecherche());
        Journal.obtenu("A01", decrire(it));
        assertEquals("Télécabine du Sommet -> Le Mur", it.etapesEnTexte());
        assertEquals(17.1, it.dureeTotale(), 0.05);
        assertEquals(1, it.nbRemontees());
    }

    @Test
    void A02_niveauMaximum() {
        Itineraire it = chemin(charger(D1), "FRONT", "LAC", new CriteresRecherche(NiveauPiste.ROUGE));
        Journal.obtenu("A02", decrire(it));
        assertEquals("Télécabine du Sommet -> Le Lac", it.etapesEnTexte());
        assertEquals(19.4, it.dureeTotale(), 0.05);
    }

    @Test
    void A03_plusieursRemontees() {
        Itineraire it = chemin(charger(D2), "FRONT", "SOMMET", new CriteresRecherche());
        Journal.obtenu("A03", decrire(it));
        assertEquals("Télécabine du Plateau -> Télésiège des Crêtes -> Télésiège du Sommet", it.etapesEnTexte());
        assertEquals(37.0, it.dureeTotale(), 0.05);
    }

    @Test
    void A04_uniquementPistes() {
        Itineraire it = chemin(charger(D2), "SOMMET", "FRONT", new CriteresRecherche());
        Journal.obtenu("A04", decrire(it));
        assertEquals("Le Mur -> La Combe Rouge -> Le Vallon -> Les Sapins -> Retour Station", it.etapesEnTexte());
        assertEquals(18.1, it.dureeTotale(), 0.05);
        assertEquals(0, it.nbRemontees());
    }

    @Test
    void A05_exclureTypePiste() {
        DomaineSkiable d = charger(D2);
        Itineraire avec = chemin(d, "PLATEAU", "CROIX", new CriteresRecherche());
        CriteresRecherche c = new CriteresRecherche();
        c.exclure(TypePiste.SNOWPARK);
        Itineraire sans = chemin(d, "PLATEAU", "CROIX", c);
        Journal.obtenu("A05", "avec snowpark : " + decrire(avec) + " || snowpark exclu : " + decrire(sans));
        assertEquals("Le Snowpark", avec.etapesEnTexte());
        assertEquals(3.5, avec.dureeTotale(), 0.05);
        assertEquals("Le Belvédère -> Les Sapins", sans.etapesEnTexte());
        assertEquals(6.2, sans.dureeTotale(), 0.05);
    }

    @Test
    void A06_moinsDeRemontees() {
        DomaineSkiable d = charger(D4);
        Itineraire rapide = chemin(d, "POINTE_EST", "BOIS", new CriteresRecherche());
        CriteresRecherche c = new CriteresRecherche();
        c.setObjectif(Objectif.NB_REMONTEES);
        Itineraire moins = chemin(d, "POINTE_EST", "BOIS", c);
        Journal.obtenu("A06", "plus rapide : " + decrire(rapide) + " || moins de remontées : " + decrire(moins));
        assertEquals(19.7, rapide.dureeTotale(), 0.05);
        assertEquals(1, rapide.nbRemontees());
        assertEquals(0, moins.nbRemontees());
        assertEquals(19.8, moins.dureeTotale(), 0.05);
        assertEquals("La Liaison Est -> Le Balcon -> La Cabane -> Les Marmottes -> Le Lac Bleu -> Le Chemin du Nord",
                moins.etapesEnTexte());
    }

    @Test
    void A07_serviceLePlusProche() {
        DomaineSkiable d = charger(D2);
        Itineraire it = new Dijkstra().plusProche(d, d.getLieu("LAC"), TypeService.SANITAIRES, new CriteresRecherche());
        Journal.obtenu("A07", "service trouvé à " + it.getArrivee().getNom() + " ; " + decrire(it));
        assertEquals("FRONT", it.getArrivee().getId());
        assertEquals(6.9, it.dureeTotale(), 0.05);
        assertEquals("Les Sapins -> Retour Station", it.etapesEnTexte());
    }

    // ---------------------------------------------------------------- accessibilité

    private String noms(ArrayList<Lieu> l) {
        String s = "";
        for (Lieu x : l) {
            s += (s.isEmpty() ? "" : ", ") + x.getNom();
        }
        return s.isEmpty() ? "aucun" : s;
    }

    private BilanAccessibilite analyser(DomaineSkiable d) {
        return new ParcoursLargeur().analyser(d, ParcoursLargeur.frontDeNeige(d));
    }

    @Test
    void A08_zoneIsoleeD1() {
        DomaineSkiable d = charger(D1);
        d.changerEtat("R2", false);
        BilanAccessibilite b = analyser(d);
        Journal.obtenu("A08", "isolés : " + noms(b.getLieuxIsoles()) + " ; fermetures en cause : " + b.getFermeturesEnCause());
        assertEquals("Lac, Sommet", noms(b.getLieuxIsoles()));
    }

    @Test
    void A09_zoneIsoleeD2() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("R06", false);
        d.changerEtat("R07", false);
        BilanAccessibilite b = analyser(d);
        Journal.obtenu("A09", "isolés : " + noms(b.getLieuxIsoles()) + " ; fermetures en cause : " + b.getFermeturesEnCause());
        assertEquals("Sommet, Glacier", noms(b.getLieuxIsoles()));
    }

    @Test
    void A10_lieuPiege() {
        DomaineSkiable d = charger(D1);
        d.changerEtat("P4", false);
        BilanAccessibilite b = analyser(d);
        Journal.obtenu("A10", "pièges : " + noms(b.getLieuxPieges()) + " ; isolés : " + noms(b.getLieuxIsoles()));
        assertEquals("Col", noms(b.getLieuxPieges()));
        assertTrue(b.getLieuxIsoles().isEmpty());
    }

    @Test
    void A11_remonteesDeSecours() {
        String resultat = "";
        for (String id : new String[]{"R01", "R02", "R05"}) {
            DomaineSkiable d = charger(D2);
            d.changerEtat(id, false);
            BilanAccessibilite b = analyser(d);
            resultat += id + " fermée : " + (b.toutEstAccessible() ? "aucun lieu isolé" : "problème") + " ; ";
            assertTrue(b.toutEstAccessible(), id);
        }
        Journal.obtenu("A11", resultat);
    }

    // ---------------------------------------------------------------- parcours de glisse

    private ParcoursGlisse glisse(String fichier, double duree, NiveauPiste niveau) {
        DomaineSkiable d = charger(fichier);
        return new RechercheParcoursGlisse().rechercher(d, ParcoursLargeur.frontDeNeige(d), duree, true,
                new CriteresRecherche(niveau));
    }

    @Test
    void A12_parcoursAvecRetour() {
        ParcoursGlisse p = glisse(D1, 40, NiveauPiste.NOIRE);
        Journal.obtenu("A12", p.nbDescentes() + " descentes en " + min(p.dureeTotale()) + " min : " + p.etapesEnTexte());
        assertEquals(4, p.nbDescentes());
        assertEquals(34.9, p.dureeTotale(), 0.05);
        assertTrue(p.estUneBoucle());
        assertEquals("Télécabine du Sommet -> Le Mur -> Téléski du Lac -> Le Mur -> Les Sapins -> Retour station",
                p.etapesEnTexte());
    }

    @Test
    void A13_unePisteAuPlusDeuxFois() {
        ParcoursGlisse p = glisse(D1, 40, NiveauPiste.NOIRE);
        Journal.obtenu("A13", "passages maximum sur une même piste : " + p.maxPassagesMemePiste());
        assertEquals(2, p.maxPassagesMemePiste());
    }

    @Test
    void A14_parcoursDomaineMoyen() {
        ParcoursGlisse p = glisse(D2, 60, NiveauPiste.NOIRE);
        Journal.obtenu("A14", p.nbDescentes() + " descentes en " + min(p.dureeTotale()) + " min ; passages max : "
                + p.maxPassagesMemePiste());
        assertEquals(7, p.nbDescentes());
        assertEquals(55.1, p.dureeTotale(), 0.05);
        assertTrue(p.maxPassagesMemePiste() <= 2);
    }

    @Test
    void A15_parcoursNiveauMaximum() {
        ParcoursGlisse p = glisse(D2, 60, NiveauPiste.BLEUE);
        boolean niveauxOk = true;
        for (Troncon t : p.getEtapes()) {
            if (t instanceof Piste && !((Piste) t).getNiveau().estAuPlus(NiveauPiste.BLEUE)) {
                niveauxOk = false;
            }
        }
        Journal.obtenu("A15", p.nbDescentes() + " descentes en " + min(p.dureeTotale()) + " min ; seulement vertes/bleues : " + niveauxOk);
        assertEquals(6, p.nbDescentes());
        assertEquals(49.3, p.dureeTotale(), 0.05);
        assertTrue(niveauxOk);
    }

    // ---------------------------------------------------------------- flot maximum

    private String flot(String id, String fichier, String dest, int attendu, String... goulotsAttendus) {
        DomaineSkiable d = charger(fichier);
        FlotMaximum f = new FlotMaximum();
        int v = f.calculer(d, d.getLieu("FRONT"), d.getLieu(dest));
        ArrayList<Troncon> g = f.getGoulots(d);
        int somme = 0;
        String noms = "";
        for (Troncon t : g) {
            somme += t.getCapaciteHoraire();
            noms += (noms.isEmpty() ? "" : ", ") + t.getNom();
        }
        assertEquals(attendu, v);
        assertEquals(goulotsAttendus.length, g.size());
        for (String idG : goulotsAttendus) {
            assertTrue(g.contains(d.getTroncon(idG)), idG);
        }
        return v + " sk/h ; goulots : " + noms + " ; somme des capacités des goulots : " + somme;
    }

    @Test
    void A16_flotD2() { Journal.obtenu("A16", flot("A16", D2, "SOMMET", 1800, "R06", "R07")); }

    @Test
    void A17_flotD1() { Journal.obtenu("A17", flot("A17", D1, "SOMMET", 2000, "R2")); }

    @Test
    void A18_flotD4() {
        Journal.obtenu("A18", "Dôme : " + flot("A18", D4, "DOME", 1600, "R13"));
        Journal.obtenu("A18", "Aiguille : " + flot("A18", D4, "AIGUILLE", 700, "R09"));
    }

    @Test
    void A19_sommeGoulotsEgaleDebit() {
        String[][] cas = {{D2, "SOMMET"}, {D1, "SOMMET"}, {D4, "DOME"}, {D4, "AIGUILLE"}};
        String res = "";
        for (String[] c : cas) {
            DomaineSkiable d = charger(c[0]);
            FlotMaximum f = new FlotMaximum();
            int v = f.calculer(d, d.getLieu("FRONT"), d.getLieu(c[1]));
            int somme = 0;
            for (Troncon t : f.getGoulots(d)) {
                somme += t.getCapaciteHoraire();
            }
            res += c[1] + " : " + v + " = " + somme + " ; ";
            assertEquals(v, somme);
        }
        Journal.obtenu("A19", res);
    }

    // ---------------------------------------------------------------- temps de calcul

    @Test
    void A20_tempsItinerairesD4() {
        DomaineSkiable d = charger(D4);
        Dijkstra dj = new Dijkstra();
        long t0 = System.nanoTime();
        int trouves = 0;
        for (Lieu a : d.getLieux()) {
            for (Lieu b : d.getLieux()) {
                if (a != b && dj.plusCourtChemin(d, a, b, new CriteresRecherche()) != null) {
                    trouves++;
                }
            }
        }
        double ms = (System.nanoTime() - t0) / 1e6;
        Journal.obtenu("A20", (22 * 21) + " recherches (" + trouves + " itinéraires trouvés) en " + Math.round(ms) + " ms");
        assertTrue(ms < 1000);
    }

    @Test
    void A21_tempsParcoursD4() {
        long t0 = System.nanoTime();
        ParcoursGlisse p = glisse(D4, 60, NiveauPiste.NOIRE);
        double ms = (System.nanoTime() - t0) / 1e6;
        Journal.obtenu("A21", "résultat en " + Math.round(ms) + " ms : " + p.nbDescentes() + " descentes, " + min(p.dureeTotale()) + " min");
        assertTrue(ms < 5000);
    }
}
