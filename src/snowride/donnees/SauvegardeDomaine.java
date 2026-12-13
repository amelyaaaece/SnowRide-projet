package snowride.donnees;

import snowride.modele.*;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;

/** Réécrit un domaine dans le format texte du chargeur (F13), avec l'état actuel de chaque élément. */
public class SauvegardeDomaine {

    public void sauvegarder(DomaineSkiable d, String chemin) throws IOException {
        PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(chemin), "UTF-8"));
        out.println("# Domaine sauvegardé par SnowRide");
        out.println();
        out.println("[DOMAINE]");
        out.println("# nom;station");
        out.println(d.getNom() + ";" + d.getStation());
        out.println();
        out.println("[LIEUX]");
        out.println("# id;nom;altitude_m;type;zone");
        for (Lieu l : d.getLieux()) {
            out.println(l.getId() + ";" + l.getNom() + ";" + l.getAltitude() + ";" + l.getType() + ";" + l.getZone());
        }
        out.println();
        out.println("[PISTES]");
        out.println("# id;nom;depart;arrivee;niveau;type;longueur_m;etat");
        for (Piste p : d.getPistes()) {
            out.println(p.getId() + ";" + p.getNom() + ";" + p.getDepart().getId() + ";" + p.getArrivee().getId() + ";"
                    + p.getNiveau() + ";" + p.getType() + ";" + p.getLongueur() + ";" + etat(p.estOuvert()));
        }
        out.println();
        out.println("[REMONTEES]");
        out.println("# id;nom;depart;arrivee;type;duree_trajet_min;attente_moy_min;capacite_skieurs_par_h;descente_autorisee;etat");
        for (Remontee r : d.getRemontees()) {
            out.println(r.getId() + ";" + r.getNom() + ";" + r.getDepart().getId() + ";" + r.getArrivee().getId() + ";"
                    + r.getType() + ";" + r.getDureeTrajet() + ";" + r.getAttenteMoyenne() + ";" + r.getCapaciteHoraire()
                    + ";" + (r.isDescenteAutorisee() ? "OUI" : "NON") + ";" + etat(r.estOuvert()));
        }
        out.println();
        out.println("[SERVICES]");
        out.println("# id;nom;type;lieu;etat");
        for (Service s : d.getServices()) {
            out.println(s.getId() + ";" + s.getNom() + ";" + s.getType() + ";" + s.getLieu().getId() + ";" + etat(s.estOuvert()));
        }
        out.close();
    }

    private String etat(boolean ouvert) {
        return ouvert ? "OUVERT" : "FERME";
    }
}
