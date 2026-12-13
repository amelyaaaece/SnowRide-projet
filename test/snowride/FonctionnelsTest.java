package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;

/**
 * Tests fonctionnels (F01 à F12) : le programme complet est lancé avec des saisies
 * au clavier simulées, en suivant les scénarios des cas d'utilisation.
 * Les sorties sont enregistrées dans sorties_tests/ pour les captures d'écran.
 */
public class FonctionnelsTest {
    /** Saisies pour charger Val Neige (menu 1, fichier 3). */
    private static final String VAL_NEIGE = "1\n3\n";
    private static final String MINI = "1\n1\n";
    private static final String GESTION = "3\nadmin\nneige2026\n";

    @Test
    void F01_chargerDomaine() {
        String s = session("F01", VAL_NEIGE + "0\n");
        Journal.obtenu("F01", ligne(s, "Val Neige chargé"));
        assertTrue(s.contains("Val Neige chargé : 10 lieux, 14 pistes, 8 remontées"));
    }

    @Test
    void F02_consulterDomaine() {
        String s = session("F02", VAL_NEIGE + "2\n1\n0\n0\n");
        Journal.obtenu("F02", "liste affichée : " + s.contains("Lieux :") + " / " + s.contains("Pistes :") + " / "
                + s.contains("Remontées :") + " ; " + ligne(s, "Le Mur"));
        assertTrue(s.contains("Lieux :") && s.contains("Pistes :") && s.contains("Remontées :"));
        assertTrue(s.contains("NOIRE"));
    }

    @Test
    void F03_voirCeQuiEstOuvert() {
        String s = session("F03", VAL_NEIGE + "2\n2\n0\n0\n");
        String partie = s.substring(s.indexOf("Ce qui est ouvert"));
        boolean s07 = partie.contains("Sanitaires du Lac");
        Journal.obtenu("F03", "sanitaires du Lac (fermés) affichés : " + s07 + " ; " + ligne(partie, "S06"));
        assertFalse(s07);
    }

    @Test
    void F04_itineraireParLesMenus() {
        String s = session("F04", VAL_NEIGE + "2\n3\nFront de neige\nSommet\n0\n0\n");
        Journal.obtenu("F04", ligne(s, "Total"));
        assertTrue(s.contains("Total : 37,0 min, 3 remontée(s)"));
    }

    @Test
    void F05_parcoursParLesMenus() {
        String s = session("F05", VAL_NEIGE + "2\n4\nFRONT\n60\n1\n0\n0\n");
        Journal.obtenu("F05", ligne(s, "Total") + " ; " + ligne(s, "Descentes"));
        assertTrue(s.contains("Descentes : 7"));
        assertTrue(s.contains("55,1 min"));
    }

    @Test
    void F06_criteresParLesMenus() {
        String s = session("F06", MINI + "2\n6\n2\n1\n\n3\nFRONT\nLAC\n0\n0\n");
        Journal.obtenu("F06", ligne(s, "Aucun itinéraire"));
        String message = ligne(s, "Aucun itinéraire");
        assertTrue(s.contains("Aucun itinéraire"));
        assertTrue(message.contains("rouge") && message.contains("noire"), "le message devait citer la piste rouge et la piste noire");
    }

    @Test
    void F07_connexion() {
        String bon = session("F07a", VAL_NEIGE + GESTION + "0\n0\n");
        String faux = session("F07b", VAL_NEIGE + "3\nadmin\na\nadmin\nb\nadmin\nc\n0\n");
        Journal.obtenu("F07", ligne(bon, "Bienvenue") + " || " + ligne(faux, "Trop d'essais"));
        assertTrue(bon.contains("Bienvenue admin"));
        assertTrue(faux.contains("Trop d'essais : retour au menu principal."));
    }

    @Test
    void F08_ouvrirFermer() {
        String s = session("F08", VAL_NEIGE + GESTION + "1\nP01\n2\n1\nP01\n2\n0\n0\n");
        Journal.obtenu("F08", ligne(s, "maintenant") + " || " + ligne(s, "déjà"));
        assertTrue(s.contains("Le Mur est maintenant fermé(e)."));
        assertTrue(s.contains("Avertissement : Le Mur est déjà fermé(e)."));
    }

    @Test
    void F09_mettreAJourService() {
        String s = session("F09", VAL_NEIGE + GESTION + "2\nS07\n1\n0\n2\n5\n2\nLAC\n0\n0\n");
        Journal.obtenu("F09", ligne(s, "Sanitaires du Lac est") + " || " + ligne(s, "sur place"));
        assertTrue(s.contains("sur place, à Lac Blanc (0 min)"));
    }

    @Test
    void F10_accessibiliteParLesMenus() {
        String s = session("F10", MINI + GESTION + "1\nR2\n2\n3\n0\n0\n");
        Journal.obtenu("F10", ligne(s, "Lieux isolés"));
        assertTrue(s.contains("Lieux isolés (inaccessibles) : Lac, Sommet"));
    }

    @Test
    void F11_analyserSaturation() {
        String s = session("F11", VAL_NEIGE + GESTION + "4\nSOMMET\n0\n0\n");
        Journal.obtenu("F11", ligne(s, "Débit maximal") + " ; " + ligne(s, "Goulots"));
        assertTrue(s.contains("1800 skieurs/h"));
        assertTrue(s.contains("Goulots d'étranglement : Télésiège du Sommet (1200), Téléphérique du Glacier (600)"));
    }

    @Test
    void F12_simulerAmelioration() {
        String s = session("F12", VAL_NEIGE + GESTION + "5\nR06\n1\n3000\nSOMMET\n4\nSOMMET\n0\n0\n");
        String apres = s.substring(s.lastIndexOf("Saturation des remontées"));
        Journal.obtenu("F12", ligne(s, "Débit simulé") + " ; analyse relancée ensuite : " + ligne(apres, "Débit maximal"));
        assertTrue(s.contains("Débit simulé   : 3600 skieurs/h"));
        assertTrue(apres.contains("1800 skieurs/h"), "le domaine réel ne doit pas être modifié");
    }
}
