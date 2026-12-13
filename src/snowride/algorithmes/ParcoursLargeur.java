package snowride.algorithmes;

import snowride.modele.*;
import snowride.modele.resultats.BilanAccessibilite;
import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Accessibilité (P5) par parcours en largeur (cours de théorie des graphes, activité 8).
 * Complexité avec nos listes d'adjacence : O(n + m) par parcours.
 */
public class ParcoursLargeur {

    /**
     * Marque les lieux atteignables depuis depart par des tronçons ouverts.
     * @param inverse si vrai, on suit les tronçons à l'envers : on obtient les lieux d'où l'on peut aller à depart
     * @return marque[i] = vrai si le lieu numéro i est atteint
     */
    public boolean[] atteignables(DomaineSkiable g, Lieu depart, boolean inverse) {
        boolean[] marque = new boolean[g.nbLieux()];
        LinkedList<Lieu> file = new LinkedList<Lieu>();
        marque[depart.getIndice()] = true;
        file.add(depart);
        while (!file.isEmpty()) {
            Lieu u = file.removeFirst();
            ArrayList<Troncon> voisins = inverse ? g.getEntrants(u) : g.getSortants(u);
            for (Troncon a : voisins) {
                if (!a.estOuvert()) {
                    continue;
                }
                Lieu v = inverse ? a.getDepart() : a.getArrivee();
                if (!marque[v.getIndice()]) {
                    marque[v.getIndice()] = true;
                    file.add(v);
                }
            }
        }
        return marque;
    }

    /**
     * UC11 : lieux isolés, lieux « pièges » et fermetures en cause, vus depuis le front de neige.
     */
    public BilanAccessibilite analyser(DomaineSkiable g, Lieu front) {
        BilanAccessibilite bilan = new BilanAccessibilite();
        boolean[] aller = atteignables(g, front, false);
        boolean[] retour = atteignables(g, front, true);
        for (Lieu l : g.getLieux()) {
            if (!aller[l.getIndice()]) {
                bilan.getLieuxIsoles().add(l);
            } else if (!retour[l.getIndice()]) {
                bilan.getLieuxPieges().add(l);
            }
        }
        if (!bilan.toutEstAccessible()) {
            int problemes = bilan.getLieuxIsoles().size() + bilan.getLieuxPieges().size();
            // une fermeture est « en cause » si sa réouverture réduit le nombre de lieux à problème
            for (Troncon t : new ArrayList<Troncon>(g.getTroncons())) {
                if (t.estOuvert() || t.getId().endsWith("-D")) {
                    continue;
                }
                g.changerEtat(t.getId(), true);
                boolean[] a2 = atteignables(g, front, false);
                boolean[] r2 = atteignables(g, front, true);
                g.changerEtat(t.getId(), false);
                int p2 = 0;
                for (Lieu l : g.getLieux()) {
                    if (!a2[l.getIndice()] || !r2[l.getIndice()]) {
                        p2++;
                    }
                }
                if (p2 < problemes) {
                    bilan.getFermeturesEnCause().add(t);
                }
            }
        }
        return bilan;
    }

    /** @return le premier lieu de type FRONT_DE_NEIGE (null s'il n'y en a pas) */
    public static Lieu frontDeNeige(DomaineSkiable g) {
        for (Lieu l : g.getLieux()) {
            if (l.getType() == TypeLieu.FRONT_DE_NEIGE) {
                return l;
            }
        }
        return null;
    }
}
