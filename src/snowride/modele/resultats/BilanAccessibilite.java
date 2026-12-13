package snowride.modele.resultats;

import snowride.modele.*;
import java.util.ArrayList;

/** Résultat de l'analyse d'accessibilité depuis le front de neige (UC11). */
public class BilanAccessibilite {
    private ArrayList<Lieu> lieuxIsoles = new ArrayList<Lieu>();
    private ArrayList<Lieu> lieuxPieges = new ArrayList<Lieu>();
    private ArrayList<Troncon> fermeturesEnCause = new ArrayList<Troncon>();

    /** Lieux qu'on ne peut plus atteindre depuis le front de neige. */
    public ArrayList<Lieu> getLieuxIsoles() { return lieuxIsoles; }
    /** Lieux atteignables mais d'où l'on ne peut plus revenir au front de neige. */
    public ArrayList<Lieu> getLieuxPieges() { return lieuxPieges; }
    /** Tronçons fermés dont la réouverture améliorerait la situation. */
    public ArrayList<Troncon> getFermeturesEnCause() { return fermeturesEnCause; }

    /** @return vrai si tous les lieux restent atteignables et permettent de revenir */
    public boolean toutEstAccessible() { return lieuxIsoles.isEmpty() && lieuxPieges.isEmpty(); }
}
