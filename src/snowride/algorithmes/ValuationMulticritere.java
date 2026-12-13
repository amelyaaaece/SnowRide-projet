package snowride.algorithmes;

import snowride.modele.NiveauPiste;
import snowride.modele.Troncon;

/**
 * Extension E1 (itinéraire multicritère) : somme pondérée
 * score = a x durée + b x (1 si c'est une remontée).
 * Ce n'est pas une recherche de toutes les solutions de Pareto : l'usager choisit les poids a et b.
 */
public class ValuationMulticritere implements Valuation {
    private double a;
    private double b;

    public ValuationMulticritere(double a, double b) {
        if (a < 0 || b < 0) {
            throw new IllegalArgumentException("Les poids doivent être positifs");
        }
        this.a = a;
        this.b = b;
    }

    public double poids(Troncon t, NiveauPiste n) { return a * t.duree(n) + b * (t.estRemontee() ? 1 : 0); }
    public double poidsSecondaire(Troncon t, NiveauPiste n) { return t.duree(n); }
}
