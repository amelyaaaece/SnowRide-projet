package snowride.algorithmes;

import snowride.modele.NiveauPiste;
import snowride.modele.Troncon;

/** Le plus rapide : poids = durée. À durée égale, le moins de remontées (H14). */
public class ValuationDuree implements Valuation {
    public double poids(Troncon t, NiveauPiste n) { return t.duree(n); }
    public double poidsSecondaire(Troncon t, NiveauPiste n) { return t.estRemontee() ? 1 : 0; }
}
