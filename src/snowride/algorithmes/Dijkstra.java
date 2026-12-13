package snowride.algorithmes;

import snowride.modele.*;
import snowride.modele.resultats.Itineraire;
import java.util.ArrayList;
import java.util.PriorityQueue;

/**
 * Plus courts chemins par l'algorithme de Dijkstra (cours de théorie des graphes ;
 * T. Cormen et al., Algorithmique). Utilisé pour P1, P2, P3 et P6.
 * Complexité avec nos listes d'adjacence et une PriorityQueue : O((n + m) log n).
 */
public class Dijkstra {
    private static final double EPSILON = 1e-9;

    /** Un lieu dans la file de priorité, avec ses deux poids (principal puis secondaire). */
    private static class Etiquette implements Comparable<Etiquette> {
        Lieu lieu;
        double p1;
        double p2;

        Etiquette(Lieu lieu, double p1, double p2) {
            this.lieu = lieu;
            this.p1 = p1;
            this.p2 = p2;
        }

        public int compareTo(Etiquette o) {
            if (Math.abs(p1 - o.p1) > EPSILON) {
                return p1 < o.p1 ? -1 : 1;
            }
            if (Math.abs(p2 - o.p2) > EPSILON) {
                return p2 < o.p2 ? -1 : 1;
            }
            return 0;
        }
    }

    /** @return la valuation qui correspond à l'objectif choisi par l'usager */
    public static Valuation valuationPour(CriteresRecherche c) {
        switch (c.getObjectif()) {
            case DISTANCE:
                return new ValuationDistance();
            case NB_REMONTEES:
                return new ValuationRemontees();
            case MULTICRITERE:
                return new ValuationMulticritere(c.getPoidsDuree(), c.getPoidsRemontee());
            default:
                return new ValuationDuree();
        }
    }

    /**
     * P1, P2, P3 : meilleur itinéraire de depart à arrivee selon les critères.
     * @return l'itinéraire, ou null s'il n'en existe aucun
     */
    public Itineraire plusCourtChemin(DomaineSkiable g, Lieu depart, Lieu arrivee, CriteresRecherche c) {
        boolean[] cibles = new boolean[g.nbLieux()];
        cibles[arrivee.getIndice()] = true;
        return executer(g, depart, cibles, c);
    }

    /**
     * P6 : itinéraire vers le lieu le plus proche qui possède un service ouvert du type demandé.
     * On s'arrête au premier lieu cible sorti de la file : c'est forcément le plus proche.
     * @return l'itinéraire (vide si le service est sur place), ou null si aucun service n'est atteignable
     */
    public Itineraire plusProche(DomaineSkiable g, Lieu depart, TypeService type, CriteresRecherche c) {
        boolean[] cibles = new boolean[g.nbLieux()];
        boolean auMoinsUne = false;
        for (Lieu l : g.getLieux()) {
            if (l.aServiceOuvert(type)) {
                cibles[l.getIndice()] = true;
                auMoinsUne = true;
            }
        }
        if (!auMoinsUne) {
            return null;
        }
        return executer(g, depart, cibles, c);
    }

    /**
     * Durée minimale pour aller de chaque lieu jusqu'à la cible (Dijkstra sur le graphe à l'envers).
     * Sert au parcours de glisse pour savoir si l'on a encore le temps de revenir au départ.
     * @return un tableau indexé par le numéro des lieux (infini si la cible est inatteignable)
     */
    public double[] dureesVers(DomaineSkiable g, Lieu cible, CriteresRecherche c) {
        int n = g.nbLieux();
        double[] dist = new double[n];
        boolean[] traite = new boolean[n];
        for (int i = 0; i < n; i++) {
            dist[i] = Double.POSITIVE_INFINITY;
        }
        dist[cible.getIndice()] = 0;
        PriorityQueue<Etiquette> file = new PriorityQueue<Etiquette>();
        file.add(new Etiquette(cible, 0, 0));
        while (!file.isEmpty()) {
            Etiquette e = file.poll();
            Lieu u = e.lieu;
            if (traite[u.getIndice()]) {
                continue;
            }
            traite[u.getIndice()] = true;
            for (Troncon a : g.getEntrants(u)) {          // on suit les arcs à l'envers
                if (!c.autorise(a)) {
                    continue;
                }
                Lieu v = a.getDepart();
                double nd = dist[u.getIndice()] + a.duree(c.getNiveauMax());
                if (nd < dist[v.getIndice()] - EPSILON) {
                    dist[v.getIndice()] = nd;
                    file.add(new Etiquette(v, nd, 0));
                }
            }
        }
        return dist;
    }

    /** Le cœur de l'algorithme : Dijkstra depuis depart, arrêt au premier lieu cible traité. */
    private Itineraire executer(DomaineSkiable g, Lieu depart, boolean[] cibles, CriteresRecherche c) {
        int n = g.nbLieux();
        Valuation val = valuationPour(c);
        NiveauPiste niveau = c.getNiveauMax();
        double[] d1 = new double[n];
        double[] d2 = new double[n];
        Troncon[] precedent = new Troncon[n];
        boolean[] traite = new boolean[n];
        for (int i = 0; i < n; i++) {
            d1[i] = Double.POSITIVE_INFINITY;
            d2[i] = Double.POSITIVE_INFINITY;
        }
        d1[depart.getIndice()] = 0;
        d2[depart.getIndice()] = 0;
        PriorityQueue<Etiquette> file = new PriorityQueue<Etiquette>();
        file.add(new Etiquette(depart, 0, 0));

        while (!file.isEmpty()) {
            Etiquette e = file.poll();
            Lieu u = e.lieu;
            if (traite[u.getIndice()]) {
                continue;                                  // déjà traité avec une meilleure distance
            }
            traite[u.getIndice()] = true;
            if (cibles[u.getIndice()]) {
                return reconstruire(depart, u, precedent, niveau);
            }
            for (Troncon a : g.getSortants(u)) {
                if (!c.autorise(a)) {
                    continue;                              // tronçon fermé ou exclu par les critères
                }
                Lieu v = a.getArrivee();
                Etiquette nouvelle = new Etiquette(v, d1[u.getIndice()] + val.poids(a, niveau),
                        d2[u.getIndice()] + val.poidsSecondaire(a, niveau));
                Etiquette actuelle = new Etiquette(v, d1[v.getIndice()], d2[v.getIndice()]);
                if (!traite[v.getIndice()] && nouvelle.compareTo(actuelle) < 0) {
                    d1[v.getIndice()] = nouvelle.p1;
                    d2[v.getIndice()] = nouvelle.p2;
                    precedent[v.getIndice()] = a;
                    file.add(nouvelle);
                }
            }
        }
        return null;                                       // aucune cible atteignable
    }

    /** Remonte les « d'où l'on vient » depuis l'arrivée pour obtenir les étapes dans l'ordre. */
    private Itineraire reconstruire(Lieu depart, Lieu arrivee, Troncon[] precedent, NiveauPiste niveau) {
        ArrayList<Troncon> etapes = new ArrayList<Troncon>();
        Lieu v = arrivee;
        while (v != depart) {
            Troncon a = precedent[v.getIndice()];
            etapes.add(0, a);
            v = a.getDepart();
        }
        return new Itineraire(depart, arrivee, etapes, niveau);
    }
}
