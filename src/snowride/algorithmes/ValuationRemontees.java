package snowride.algorithmes;

import snowride.modele.NiveauPiste;
import snowride.modele.Troncon;

/** Le moins de remontées : poids = 1 pour une remontée, 0 pour une piste. À égalité, le plus rapide. */
public class ValuationRemontees implements Valuation {
    public double poids(Troncon t, NiveauPiste n) { return t.estRemontee() ? 1 : 0; }
    public double poidsSecondaire(Troncon t, NiveauPiste n) { return t.duree(n); }
}
