package snowride.algorithmes;

import snowride.modele.*;
import snowride.modele.resultats.BilanSaturation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;

/**
 * Flot maximum par l'algorithme de Ford-Fulkerson (cours, chapitre 7 « Problèmes de flots »),
 * avec le marquage direct / indirect du cours. Les chemins augmentants sont cherchés par un
 * parcours en largeur : c'est la variante d'Edmonds-Karp, en O(n·m²).
 *
 * Réseau : capacité d'une remontée = sa capacité horaire, capacité d'une piste = illimitée (H16),
 * tronçon fermé = capacité 0.
 */
public class FlotMaximum {

    private int[] flot;          // flot[i] = skieurs/h sur le tronçon numéro i
    private boolean[] marque;    // lieux marqués au dernier marquage
    private int valeur;

    /**
     * @return la valeur du flot maximum (skieurs par heure) de la source au puits
     */
    public int calculer(DomaineSkiable g, Lieu source, Lieu puits) {
        if (source == puits) {
            throw new IllegalArgumentException("La source et la destination doivent être différentes");
        }
        flot = new int[g.nbTroncons()];
        valeur = 0;
        boolean cheminTrouve = true;
        while (cheminTrouve) {
            int n = g.nbLieux();
            marque = new boolean[n];
            Troncon[] arcUtilise = new Troncon[n];
            boolean[] direct = new boolean[n];
            int[] quantite = new int[n];
            LinkedList<Lieu> file = new LinkedList<Lieu>();
            marque[source.getIndice()] = true;
            quantite[source.getIndice()] = Integer.MAX_VALUE;
            file.add(source);

            while (!file.isEmpty() && !marque[puits.getIndice()]) {
                Lieu u = file.removeFirst();
                // marquage direct : tronçon u -> v pas saturé
                for (Troncon a : g.getSortants(u)) {
                    Lieu v = a.getArrivee();
                    int reste = capacite(a) - flot[a.getIndice()];
                    if (!marque[v.getIndice()] && reste > 0) {
                        marque[v.getIndice()] = true;
                        arcUtilise[v.getIndice()] = a;
                        direct[v.getIndice()] = true;
                        quantite[v.getIndice()] = Math.min(quantite[u.getIndice()], reste);
                        file.add(v);
                    }
                }
                // marquage indirect : tronçon v -> u qui porte déjà du flot (on peut le refouler)
                for (Troncon a : g.getEntrants(u)) {
                    Lieu v = a.getDepart();
                    if (!marque[v.getIndice()] && flot[a.getIndice()] > 0) {
                        marque[v.getIndice()] = true;
                        arcUtilise[v.getIndice()] = a;
                        direct[v.getIndice()] = false;
                        quantite[v.getIndice()] = Math.min(quantite[u.getIndice()], flot[a.getIndice()]);
                        file.add(v);
                    }
                }
            }

            if (!marque[puits.getIndice()]) {
                cheminTrouve = false;               // plus de chemin augmentant : flot maximal
            } else {
                int sigma = quantite[puits.getIndice()];
                Lieu v = puits;
                while (v != source) {
                    Troncon a = arcUtilise[v.getIndice()];
                    if (direct[v.getIndice()]) {
                        flot[a.getIndice()] += sigma;
                        v = a.getDepart();
                    } else {
                        flot[a.getIndice()] -= sigma;
                        v = a.getArrivee();
                    }
                }
                valeur += sigma;
            }
        }
        return valeur;
    }

    /**
     * F15 : calcule le flot maximum et renvoie le bilan (débit, goulots, flot par remontée).
     */
    public BilanSaturation analyser(DomaineSkiable g, Lieu source, Lieu puits) {
        int debit = calculer(g, source, puits);
        HashMap<String, Integer> flots = new HashMap<String, Integer>();
        for (Remontee r : g.getRemontees()) {
            flots.put(r.getId(), flot[r.getIndice()]);
        }
        return new BilanSaturation(source, puits, debit, getGoulots(g), flots);
    }

    /**
     * Goulots : tronçons qui vont d'un lieu marqué vers un lieu non marqué au dernier marquage.
     * Ils sont tous saturés et forment une coupe minimale. À appeler après calculer().
     */
    public ArrayList<Troncon> getGoulots(DomaineSkiable g) {
        ArrayList<Troncon> goulots = new ArrayList<Troncon>();
        for (Troncon a : g.getTroncons()) {
            if (marque[a.getDepart().getIndice()] && !marque[a.getArrivee().getIndice()] && capacite(a) > 0) {
                goulots.add(a);
            }
        }
        return goulots;
    }

    /** @return le flot (skieurs/h) sur ce tronçon, après calculer() */
    public int getFlot(Troncon t) {
        return flot[t.getIndice()];
    }

    private int capacite(Troncon t) {
        return t.estOuvert() ? t.getCapaciteHoraire() : 0;
    }
}
