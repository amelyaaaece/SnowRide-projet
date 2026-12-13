package snowride.vue;

import snowride.modele.DomaineSkiable;
import snowride.modele.resultats.*;

/**
 * Ce que le contrôleur demande à l'affichage (patron MVC).
 * Le modèle et les algorithmes ne connaissent pas cette interface :
 * on pourrait la remplacer par une interface graphique sans les modifier.
 */
public interface Vue {
    void afficherTitre(String titre);
    void afficherMessage(String message);
    void afficherErreur(String message);
    void afficherMenu(String titre, String[] options);
    /** Lit un entier entre min et max ; redemande tant que la saisie est invalide. */
    int lireEntier(String question, int min, int max);
    String lireTexte(String question);
    void afficherDomaine(DomaineSkiable d, boolean seulementOuvert);
    void afficherItineraire(Itineraire it);
    void afficherParcours(ParcoursGlisse p);
    void afficherAccessibilite(BilanAccessibilite b);
    void afficherSaturation(DomaineSkiable d, BilanSaturation b);
    void afficherComparaison(BilanSaturation avant, BilanSaturation apres, String scenario);
}
