package snowride.modele.resultats;

import snowride.modele.*;
import java.util.ArrayList;
import java.util.HashMap;

/** Résultat de l'analyse de saturation (F15) : débit maximal, goulots et flot sur chaque remontée. */
public class BilanSaturation {
    private Lieu source;
    private Lieu destination;
    private int debitMaximal;
    private ArrayList<Troncon> goulots;
    private HashMap<String, Integer> flotParRemontee;

    public BilanSaturation(Lieu source, Lieu destination, int debitMaximal, ArrayList<Troncon> goulots,
                           HashMap<String, Integer> flotParRemontee) {
        this.source = source;
        this.destination = destination;
        this.debitMaximal = debitMaximal;
        this.goulots = goulots;
        this.flotParRemontee = flotParRemontee;
    }

    /** @return le pourcentage d'utilisation de la remontée (flot / capacité) */
    public int tauxUtilisation(Remontee r) {
        Integer f = flotParRemontee.get(r.getId());
        if (f == null) {
            return 0;
        }
        return 100 * f / r.getCapaciteHoraire();
    }

    public int getFlot(Remontee r) {
        Integer f = flotParRemontee.get(r.getId());
        return f == null ? 0 : f;
    }

    public Lieu getSource() { return source; }
    public Lieu getDestination() { return destination; }
    public int getDebitMaximal() { return debitMaximal; }
    public ArrayList<Troncon> getGoulots() { return goulots; }
}
