package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;
import snowride.algorithmes.*;
import snowride.modele.*;
import snowride.modele.resultats.*;

/** Résultats après une modification de l'état du domaine (E01 à E06). */
public class EtatTest {

    private Itineraire chemin(DomaineSkiable d, String dep, String arr) {
        return new Dijkstra().plusCourtChemin(d, d.getLieu(dep), d.getLieu(arr), new CriteresRecherche());
    }

    @Test
    void E01_fermetureChangeItineraire() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("R06", false);
        Itineraire it = chemin(d, "FRONT", "SOMMET");
        Journal.obtenu("E01", it.etapesEnTexte() + " ; " + min(it.dureeTotale()) + " min");
        assertEquals("Télésiège de la Forêt -> Téléski du Col -> Téléphérique du Glacier -> La Glacière", it.etapesEnTexte());
        assertEquals(43.6, it.dureeTotale(), 0.05);
    }

    @Test
    void E02_deuxFermeturesLieuInaccessible() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("R06", false);
        d.changerEtat("R07", false);
        Itineraire it = chemin(d, "FRONT", "SOMMET");
        BilanAccessibilite b = new ParcoursLargeur().analyser(d, d.getLieu("FRONT"));
        Journal.obtenu("E02", "itinéraire : " + (it == null ? "aucun" : it.etapesEnTexte()) + " ; isolés : " + b.getLieuxIsoles()
                + " ; fermetures en cause : " + b.getFermeturesEnCause());
        assertNull(it);
        assertEquals(2, b.getLieuxIsoles().size());
    }

    @Test
    void E03_reouverture() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("R06", false);
        d.changerEtat("R07", false);
        d.changerEtat("R06", true);
        Itineraire it = chemin(d, "FRONT", "SOMMET");
        Journal.obtenu("E03", min(it.dureeTotale()) + " min");
        assertEquals(37.0, it.dureeTotale(), 0.05);
    }

    @Test
    void E04_pisteParallele() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("P01", false);
        Itineraire it = chemin(d, "SOMMET", "FRONT");
        Journal.obtenu("E04", it.etapesEnTexte() + " ; " + min(it.dureeTotale()) + " min");
        assertEquals("La Corniche -> La Combe Rouge -> Le Vallon -> Les Sapins -> Retour Station", it.etapesEnTexte());
        assertEquals(19.6, it.dureeTotale(), 0.05);
    }

    @Test
    void E05_fermetureChangeDebit() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("R01", false);
        FlotMaximum f = new FlotMaximum();
        int v = f.calculer(d, d.getLieu("FRONT"), d.getLieu("SOMMET"));
        Journal.obtenu("E05", v + " sk/h ; goulots : " + f.getGoulots(d));
        assertEquals(900, v);
        assertEquals(d.getTroncon("R03"), f.getGoulots(d).get(0));
    }

    @Test
    void E06_fermetureDUnGoulot() {
        DomaineSkiable d = charger(D2);
        d.changerEtat("R06", false);
        FlotMaximum f = new FlotMaximum();
        int v = f.calculer(d, d.getLieu("FRONT"), d.getLieu("SOMMET"));
        Journal.obtenu("E06", v + " sk/h ; goulots : " + f.getGoulots(d));
        assertEquals(600, v);
        assertEquals(d.getTroncon("R07"), f.getGoulots(d).get(0));
    }
}
