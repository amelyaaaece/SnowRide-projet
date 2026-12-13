package snowride.algorithmes;

import snowride.modele.NiveauPiste;
import snowride.modele.Troncon;

/**
 * Donne le poids d'un arc selon le critère choisi par l'usager.
 * Le même algorithme de Dijkstra sert pour tous les critères : on change seulement la valuation.
 * Tous les poids sont positifs ou nuls (condition pour utiliser Dijkstra).
 */
public interface Valuation {
    /** @return le poids principal de l'arc (celui qu'on minimise) */
    double poids(Troncon t, NiveauPiste niveauSkieur);

    /** @return le poids secondaire, utilisé pour départager deux chemins de même poids principal */
    double poidsSecondaire(Troncon t, NiveauPiste niveauSkieur);
}
