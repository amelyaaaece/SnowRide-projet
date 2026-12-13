package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;
import snowride.algorithmes.*;
import snowride.controleur.Controleur;
import snowride.modele.*;
import snowride.modele.resultats.*;
import java.io.ByteArrayOutputStream;

/** Cas limites, données erronées et situations sans solution (L01 à L10). */
public class LimitesTest {

    private Controleur ctrl(String fichier, ByteArrayOutputStream sortie) {
        Controleur c = controleur("", sortie);
        c.chargerDomaine(fichier);
        return c;
    }

    @Test
    void L01_departEgalArrivee() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = ctrl(D2, sortie);
        Itineraire it = c.rechercherItineraire(c.getDomaine().getLieu("FRONT"), c.getDomaine().getLieu("FRONT"));
        Journal.obtenu("L01", ligne(sortie.toString(), "destination"));
        assertNull(it);
        assertTrue(sortie.toString().contains("Vous êtes déjà à destination."));
    }

    @Test
    void L02_lieuInconnu() {
        String s = session("L02", "1\n3\n2\n3\nSomet\nFRONT\nSOMMET\n0\n0\n");
        Journal.obtenu("L02", ligne(s, "Lieu inconnu") + " ; puis " + ligne(s, "Total"));
        assertTrue(s.contains("Lieu inconnu : « Somet »"));
        assertTrue(s.contains("Total"), "la recherche doit continuer après la nouvelle saisie");
    }

    @Test
    void L03_mauvaiseSaisieMenu() {
        String s = session("L03", "9\nabc\n0\n");
        Journal.obtenu("L03", ligne(s, "Saisie invalide") + " (2 fois) ; fin : " + ligne(s, "Au revoir"));
        assertTrue(s.contains("Saisie invalide : entrez un nombre entre 0 et 3."));
        assertTrue(s.contains("Au revoir"));
    }

    @Test
    void L04_toutesRemonteesFermees() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = ctrl(D2, sortie);
        for (Remontee r : c.getDomaine().getRemontees()) {
            c.getDomaine().changerEtat(r.getId(), false);
        }
        Itineraire it = c.rechercherItineraire(c.getDomaine().getLieu("FRONT"), c.getDomaine().getLieu("CRETE"));
        Journal.obtenu("L04", ligne(sortie.toString(), "Aucun itinéraire"));
        assertNull(it);
        assertTrue(sortie.toString().contains("aucune remontée n'est ouverte"));
    }

    @Test
    void L05_skieurBloqueParSonNiveau() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = ctrl(D2, sortie);
        c.getCriteres().setNiveauMax(NiveauPiste.BLEUE);
        Itineraire it = c.rechercherItineraire(c.getDomaine().getLieu("SOMMET"), c.getDomaine().getLieu("FRONT"));
        Journal.obtenu("L05", ligne(sortie.toString(), "Aucun itinéraire"));
        assertNull(it);
        String message = ligne(sortie.toString(), "Aucun itinéraire");
        assertTrue(message.contains("noire") && message.contains("rouge"),
                "le message devait dire que seules une noire et une rouge partent du Sommet");
    }

    @Test
    void L06_dureeTropCourte() {
        DomaineSkiable d = charger(D1);
        ParcoursGlisse p = new RechercheParcoursGlisse().rechercher(d, d.getLieu("FRONT"), 12, true, new CriteresRecherche());
        ParcoursGlisse p20 = new RechercheParcoursGlisse().rechercher(d, d.getLieu("FRONT"), 20, true, new CriteresRecherche());
        Journal.obtenu("L06", "12 min : " + (p == null ? "aucun parcours" : p.etapesEnTexte())
                + " ; 20 min : " + p20.etapesEnTexte() + " (" + min(p20.dureeTotale()) + " min)");
        assertNull(p);
        assertEquals(19.4, p20.dureeTotale(), 0.05);
    }

    @Test
    void L07_dureeInvalide() {
        String s = session("L07", "1\n1\n2\n4\nFRONT\n0\n-5\n30\n1\n0\n0\n");
        DomaineSkiable d = charger(D1);
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheParcoursGlisse().rechercher(d, d.getLieu("FRONT"), 0, true, new CriteresRecherche()));
        Journal.obtenu("L07", ligne(s, "Saisie invalide") + " (pour 0 et -5) ; IllegalArgumentException si appel direct avec 0");
        assertTrue(s.contains("Saisie invalide : entrez un nombre entre 1 et 600."));
    }

    @Test
    void L08_saturationMemeLieu() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = ctrl(D2, sortie);
        BilanSaturation b = c.analyserSaturation(c.getDomaine().getLieu("FRONT"));
        Journal.obtenu("L08", ligne(sortie.toString(), "impossible"));
        assertNull(b);
        assertTrue(sortie.toString().contains("Analyse impossible"));
    }

    @Test
    void L09_simulationCapaciteInvalide() {
        DomaineSkiable d = charger(D2);
        assertThrows(IllegalArgumentException.class,
                () -> new SimulationAmelioration().changerCapacite(d, "R06", 0, "FRONT", "SOMMET"));
        Journal.obtenu("L09", "IllegalArgumentException ; capacité réelle du Télésiège du Sommet : "
                + d.getTroncon("R06").getCapaciteHoraire());
        assertEquals(1200, d.getTroncon("R06").getCapaciteHoraire());
    }

    @Test
    void L10_aucunServiceOuvert() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = ctrl(D1, sortie);
        Itineraire it = c.serviceLePlusProche(c.getDomaine().getLieu("COL"), TypeService.RESTAURANT);
        Journal.obtenu("L10", ligne(sortie.toString(), "RESTAURANT"));
        assertNull(it);
        assertTrue(sortie.toString().contains("Aucun service RESTAURANT ouvert sur le domaine."));
    }
}
