package snowride.modele.resultats;

import snowride.modele.*;
import java.util.ArrayList;

/** Résultat d'une recherche : une suite ordonnée de tronçons, du départ à l'arrivée. */
public class Itineraire {
    private Lieu depart;
    private Lieu arrivee;
    private ArrayList<Troncon> etapes;
    private NiveauPiste niveauSkieur;

    public Itineraire(Lieu depart, Lieu arrivee, ArrayList<Troncon> etapes, NiveauPiste niveauSkieur) {
        this.depart = depart;
        this.arrivee = arrivee;
        this.etapes = etapes;
        this.niveauSkieur = niveauSkieur;
    }

    /** @return la durée totale en minutes */
    public double dureeTotale() {
        double total = 0;
        for (Troncon t : etapes) {
            total += t.duree(niveauSkieur);
        }
        return total;
    }

    /** @return la distance skiée en mètres (somme des longueurs des pistes) */
    public int distanceTotale() {
        int total = 0;
        for (Troncon t : etapes) {
            if (t instanceof Piste) {
                total += ((Piste) t).getLongueur();
            }
        }
        return total;
    }

    /** @return le nombre de remontées empruntées */
    public int nbRemontees() {
        int n = 0;
        for (Troncon t : etapes) {
            if (t.estRemontee()) {
                n++;
            }
        }
        return n;
    }

    /** @return les noms des étapes séparés par des flèches */
    public String etapesEnTexte() {
        String texte = "";
        for (int i = 0; i < etapes.size(); i++) {
            if (i > 0) {
                texte += " -> ";
            }
            texte += etapes.get(i).getNom();
        }
        return texte;
    }

    public Lieu getDepart() { return depart; }
    public Lieu getArrivee() { return arrivee; }
    public ArrayList<Troncon> getEtapes() { return etapes; }
    public NiveauPiste getNiveauSkieur() { return niveauSkieur; }
}
