package snowride.modele.resultats;

import snowride.modele.*;
import java.util.ArrayList;

/** Un itinéraire choisi pour skier : il peut repasser par les mêmes pistes et revenir au départ. */
public class ParcoursGlisse extends Itineraire {

    public ParcoursGlisse(Lieu depart, Lieu arrivee, ArrayList<Troncon> etapes, NiveauPiste niveauSkieur) {
        super(depart, arrivee, etapes, niveauSkieur);
    }

    /** @return le nombre de descentes (pistes empruntées) */
    public int nbDescentes() {
        return getEtapes().size() - nbRemontees();
    }

    /** @return vrai si le parcours revient à son point de départ */
    public boolean estUneBoucle() {
        return getDepart() == getArrivee();
    }

    /** @return le nombre maximal de passages sur une même piste (doit rester ≤ 2, H17) */
    public int maxPassagesMemePiste() {
        int max = 0;
        for (Troncon t : getEtapes()) {
            if (t instanceof Piste) {
                int n = 0;
                for (Troncon u : getEtapes()) {
                    if (u == t) {
                        n++;
                    }
                }
                max = Math.max(max, n);
            }
        }
        return max;
    }
}
