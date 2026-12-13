package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;
import snowride.algorithmes.*;
import snowride.controleur.Controleur;
import snowride.modele.*;
import snowride.modele.resultats.Itineraire;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Tests d'intégration (I01 à I05) : plusieurs classes qui travaillent ensemble. */
public class IntegrationTest {

    @Test
    void I01_chaineComplete() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = controleur("", sortie);
        c.chargerDomaine(D2);
        DomaineSkiable d = c.getDomaine();
        Itineraire it = c.rechercherItineraire(d.getLieu("FRONT"), d.getLieu("SOMMET"));
        String texte = sortie.toString();
        Journal.obtenu("I01", ligne(texte, "Total"));
        assertEquals(37.0, it.dureeTotale(), 0.05);
        assertTrue(texte.contains("Télésiège du Sommet"));
        assertTrue(texte.contains("Total : 37,0 min, 3 remontée(s)"));
    }

    @Test
    void I02_fermetureVueParUsager() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = controleur("", sortie);
        c.chargerDomaine(D2);
        c.changerEtat("R06", false);
        DomaineSkiable d = c.getDomaine();
        Itineraire it = c.rechercherItineraire(d.getLieu("FRONT"), d.getLieu("SOMMET"));
        Journal.obtenu("I02", it.etapesEnTexte() + " ; " + min(it.dureeTotale()) + " min");
        assertEquals(43.6, it.dureeTotale(), 0.05);
        assertTrue(it.etapesEnTexte().contains("Téléphérique du Glacier"));
    }

    @Test
    void I03_sauvegardePuisRedemarrage() throws Exception {
        Path tmp = Files.createTempFile("val_neige_i03", ".txt");
        Files.copy(Path.of(D2), tmp, StandardCopyOption.REPLACE_EXISTING);
        Controleur c1 = controleur("", new ByteArrayOutputStream());
        c1.chargerDomaine(tmp.toString());
        c1.changerEtat("R06", false);
        c1.sauvegarder();
        Controleur c2 = controleur("", new ByteArrayOutputStream());      // « on relance le programme »
        c2.chargerDomaine(tmp.toString());
        DomaineSkiable d = c2.getDomaine();
        Itineraire it = c2.rechercherItineraire(d.getLieu("FRONT"), d.getLieu("SOMMET"));
        Journal.obtenu("I03", "Télésiège du Sommet ouvert après rechargement : " + d.getTroncon("R06").estOuvert()
                + " ; itinéraire : " + min(it.dureeTotale()) + " min");
        assertFalse(d.getTroncon("R06").estOuvert());
        assertEquals(43.6, it.dureeTotale(), 0.05);
        Files.delete(tmp);
    }

    @Test
    void I04_modeleIndependantDeLaVue() {
        // aucun objet de snowride.vue n'est créé : modèle et algorithmes fonctionnent seuls
        DomaineSkiable d = charger(D2);
        Lieu front = d.getLieu("FRONT");
        int debit = new FlotMaximum().calculer(d, front, d.getLieu("SOMMET"));
        Itineraire it = new Dijkstra().plusCourtChemin(d, front, d.getLieu("SOMMET"), new CriteresRecherche());
        boolean acces = new ParcoursLargeur().analyser(d, front).toutEstAccessible();
        Journal.obtenu("I04", "sans vue : itinéraire " + min(it.dureeTotale()) + " min, débit " + debit + " sk/h, tout accessible : " + acces);
        assertEquals(1800, debit);
        assertTrue(acces);
    }

    @Test
    void I05_changerDeDomaine() {
        Controleur c = controleur("", new ByteArrayOutputStream());
        c.chargerDomaine(D1);
        String avant = c.getDomaine().getNom();
        c.chargerDomaine(D2);
        Journal.obtenu("I05", "avant : " + avant + " ; après : " + c.getDomaine().getNom() + " (" + c.getDomaine().nbLieux()
                + " lieux) ; lieu « Forêt » trouvé : " + (c.getDomaine().getLieu("FORET") != null));
        assertEquals("Val Neige", c.getDomaine().getNom());
        assertEquals(10, c.getDomaine().nbLieux());
    }
}
