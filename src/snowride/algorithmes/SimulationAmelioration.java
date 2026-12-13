package snowride.algorithmes;

import snowride.modele.*;
import snowride.modele.resultats.BilanSaturation;

/**
 * F16 : simule une amélioration sur une COPIE du domaine, puis recalcule le débit maximal.
 * Le domaine réel n'est jamais modifié.
 */
public class SimulationAmelioration {

    /** Scénario « augmenter la capacité » ou « remplacer l'installation » : nouvelle capacité. */
    public BilanSaturation changerCapacite(DomaineSkiable reel, String idRemontee, int nouvelleCapacite,
                                           String idSource, String idDestination) {
        DomaineSkiable copie = reel.copie();
        Troncon t = copie.getTroncon(idRemontee);
        if (!(t instanceof Remontee)) {
            throw new IllegalArgumentException("Remontée inconnue : " + idRemontee);
        }
        ((Remontee) t).setCapaciteHoraire(nouvelleCapacite);   // refuse une capacité <= 0
        return new FlotMaximum().analyser(copie, copie.getLieu(idSource), copie.getLieu(idDestination));
    }

    /** Scénario « doubler une remontée » : on ajoute une remontée identique entre les deux mêmes lieux. */
    public BilanSaturation doubler(DomaineSkiable reel, String idRemontee, String idSource, String idDestination) {
        DomaineSkiable copie = reel.copie();
        Troncon t = copie.getTroncon(idRemontee);
        if (!(t instanceof Remontee)) {
            throw new IllegalArgumentException("Remontée inconnue : " + idRemontee);
        }
        Remontee r = (Remontee) t;
        copie.ajouterTroncon(new Remontee(r.getId() + "B", r.getNom() + " bis", r.getDepart(), r.getArrivee(),
                r.getType(), r.getDureeTrajet(), r.getAttenteMoyenne(), r.getCapaciteHoraire(), false, false, true));
        return new FlotMaximum().analyser(copie, copie.getLieu(idSource), copie.getLieu(idDestination));
    }
}
