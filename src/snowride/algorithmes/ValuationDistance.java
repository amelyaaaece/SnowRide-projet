package snowride.algorithmes;

import snowride.modele.NiveauPiste;
import snowride.modele.Piste;
import snowride.modele.Troncon;

/** Le plus court : poids = longueur skiée (0 pour une remontée). À égalité, le plus rapide. */
public class ValuationDistance implements Valuation {
    public double poids(Troncon t, NiveauPiste n) { return (t instanceof Piste) ? ((Piste) t).getLongueur() : 0; }
    public double poidsSecondaire(Troncon t, NiveauPiste n) { return t.duree(n); }
}
