package snowride.algorithmes;

import snowride.modele.*;
import snowride.modele.resultats.ParcoursGlisse;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Parcours de glisse (P4) : parcours en profondeur avec retour arrière (backtracking) et élagage.
 * On garde le parcours qui a le plus de descentes, puis la durée la plus courte.
 * Une même piste est empruntée au plus 2 fois (H17).
 * Complexité : exponentielle au pire (de l'ordre de d^k, d = nombre d'arcs sortants,
 * k = nombre d'arcs d'un parcours), bornée en pratique par la durée maximale et la règle H17.
 */
public class RechercheParcoursGlisse {
    public static final int PASSAGES_MAX_PAR_PISTE = 2;
    private static final double EPSILON = 1e-9;

    private DomaineSkiable g;
    private CriteresRecherche criteres;
    private Lieu depart;
    private double dureeMax;
    private boolean retour;
    private double[] tempsRetour;
    private HashMap<Troncon, Integer> passages;
    private ArrayList<Troncon> chemin;
    private ArrayList<Troncon> meilleur;
    private int meilleurNbDescentes;
    private double meilleureDuree;

    /**
     * @param dureeMax durée maximale en minutes (doit être > 0)
     * @param retour vrai si le parcours doit revenir au lieu de départ
     * @return le meilleur parcours, ou null si aucun parcours ne contient de descente
     */
    public ParcoursGlisse rechercher(DomaineSkiable g, Lieu depart, double dureeMax, boolean retour, CriteresRecherche c) {
        if (dureeMax <= 0) {
            throw new IllegalArgumentException("La durée maximale doit être positive");
        }
        this.g = g;
        this.criteres = c;
        this.depart = depart;
        this.dureeMax = dureeMax;
        this.retour = retour;
        this.passages = new HashMap<Troncon, Integer>();
        this.chemin = new ArrayList<Troncon>();
        this.meilleur = null;
        this.meilleurNbDescentes = -1;
        this.meilleureDuree = 0;
        if (retour) {
            tempsRetour = new Dijkstra().dureesVers(g, depart, c);   // calculé une seule fois
        }
        explorer(depart, 0, 0);
        if (meilleur == null || meilleurNbDescentes == 0) {
            return null;
        }
        Lieu fin = meilleur.isEmpty() ? depart : meilleur.get(meilleur.size() - 1).getArrivee();
        return new ParcoursGlisse(depart, fin, meilleur, c.getNiveauMax());
    }

    private void explorer(Lieu u, double duree, int nbDescentes) {
        // le parcours actuel est-il une solution acceptable ? (si retour demandé : on doit être revenu)
        if (!retour || u == depart) {
            boolean mieux = nbDescentes > meilleurNbDescentes
                    || (nbDescentes == meilleurNbDescentes && duree < meilleureDuree - EPSILON);
            if (mieux) {
                meilleurNbDescentes = nbDescentes;
                meilleureDuree = duree;
                meilleur = new ArrayList<Troncon>(chemin);
            }
        }
        for (Troncon a : g.getSortants(u)) {
            if (!criteres.autorise(a)) {
                continue;
            }
            double nd = duree + a.duree(criteres.getNiveauMax());
            if (nd > dureeMax + EPSILON) {
                continue;                                     // élagage : durée dépassée
            }
            if (retour && nd + tempsRetour[a.getArrivee().getIndice()] > dureeMax + EPSILON) {
                continue;                                     // élagage : plus le temps de rentrer
            }
            int dejaPris = passages.containsKey(a) ? passages.get(a) : 0;
            if (!a.estRemontee() && dejaPris >= PASSAGES_MAX_PAR_PISTE) {
                continue;                                     // H17
            }
            passages.put(a, dejaPris + 1);
            chemin.add(a);
            explorer(a.getArrivee(), nd, nbDescentes + (a.estRemontee() ? 0 : 1));
            chemin.remove(chemin.size() - 1);                 // retour arrière
            passages.put(a, dejaPris);
        }
    }
}
