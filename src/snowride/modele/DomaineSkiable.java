package snowride.modele;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Le domaine skiable = le graphe orienté valué (multigraphe).
 * Représentation mémoire : listes d'adjacence. Pour chaque lieu on garde
 * la liste des tronçons qui en partent (sortants) et celle des tronçons
 * qui y arrivent (entrants), pour pouvoir parcourir le graphe dans les deux sens.
 */
public class DomaineSkiable {
    private String nom;
    private String station;
    private ArrayList<Lieu> lieux = new ArrayList<Lieu>();
    private HashMap<String, Lieu> lieuxParId = new HashMap<String, Lieu>();
    private ArrayList<Troncon> troncons = new ArrayList<Troncon>();
    private ArrayList<ArrayList<Troncon>> sortants = new ArrayList<ArrayList<Troncon>>();
    private ArrayList<ArrayList<Troncon>> entrants = new ArrayList<ArrayList<Troncon>>();
    private ArrayList<Service> services = new ArrayList<Service>();

    public DomaineSkiable(String nom, String station) {
        this.nom = nom;
        this.station = station;
    }

    public void ajouterLieu(Lieu l) {
        lieux.add(l);
        lieuxParId.put(l.getId(), l);
        sortants.add(new ArrayList<Troncon>());
        entrants.add(new ArrayList<Troncon>());
    }

    /** Ajoute un arc : il est rangé dans la liste des sortants du départ et des entrants de l'arrivée. */
    public void ajouterTroncon(Troncon t) {
        t.setIndice(troncons.size());
        troncons.add(t);
        sortants.get(t.getDepart().getIndice()).add(t);
        entrants.get(t.getArrivee().getIndice()).add(t);
    }

    /** Retire un tronçon (utilisé pour annuler un scénario « doubler une remontée »). */
    public void retirerTroncon(Troncon t) {
        troncons.remove(t);
        sortants.get(t.getDepart().getIndice()).remove(t);
        entrants.get(t.getArrivee().getIndice()).remove(t);
        for (int i = 0; i < troncons.size(); i++) {
            troncons.get(i).setIndice(i);
        }
    }

    public void ajouterService(Service s) {
        services.add(s);
        s.getLieu().ajouterService(s);
    }

    /**
     * Ouvre ou ferme un tronçon. Pour une remontée avec descente autorisée,
     * les deux sens changent ensemble.
     * @return vrai si le tronçon existe
     */
    public boolean changerEtat(String id, boolean ouvert) {
        Troncon t = getTroncon(id);
        if (t == null) {
            return false;
        }
        t.setOuvert(ouvert);
        Troncon inverse = getTroncon(id + "-D");
        if (inverse != null) {
            inverse.setOuvert(ouvert);
        }
        return true;
    }

    /**
     * Fait une copie indépendante du domaine (mêmes lieux, mêmes tronçons, mêmes états).
     * Sert à la simulation F16 : on modifie la copie, jamais le domaine réel.
     */
    public DomaineSkiable copie() {
        DomaineSkiable c = new DomaineSkiable(nom, station);
        for (Lieu l : lieux) {
            c.ajouterLieu(new Lieu(l.getId(), l.getNom(), l.getAltitude(), l.getType(), l.getZone(), l.getIndice()));
        }
        for (Troncon t : troncons) {
            Lieu d = c.getLieu(t.getDepart().getId());
            Lieu a = c.getLieu(t.getArrivee().getId());
            if (t instanceof Piste) {
                Piste p = (Piste) t;
                c.ajouterTroncon(new Piste(p.getId(), p.getNom(), d, a, p.getNiveau(), p.getType(), p.getLongueur(), p.estOuvert()));
            } else {
                Remontee r = (Remontee) t;
                c.ajouterTroncon(new Remontee(r.getId(), r.getNom(), d, a, r.getType(), r.getDureeTrajet(),
                        r.getAttenteMoyenne(), r.getCapaciteHoraire(), r.isDescenteAutorisee(), r.isSensDescendant(), r.estOuvert()));
            }
        }
        for (Service s : services) {
            c.ajouterService(new Service(s.getId(), s.getNom(), s.getType(), c.getLieu(s.getLieu().getId()), s.estOuvert()));
        }
        return c;
    }

    /**
     * Cherche un lieu par son identifiant ou par son nom (sans tenir compte des majuscules).
     * @return le lieu, ou null s'il n'existe pas
     */
    public Lieu chercherLieu(String saisie) {
        String s = saisie.trim();
        Lieu l = lieuxParId.get(s.toUpperCase());
        if (l != null) {
            return l;
        }
        for (Lieu x : lieux) {
            if (x.getNom().equalsIgnoreCase(s)) {
                return x;
            }
        }
        return null;
    }

    public Lieu getLieu(String id) { return lieuxParId.get(id); }
    public ArrayList<Lieu> getLieux() { return lieux; }
    public ArrayList<Troncon> getTroncons() { return troncons; }
    public ArrayList<Troncon> getSortants(Lieu l) { return sortants.get(l.getIndice()); }
    public ArrayList<Troncon> getEntrants(Lieu l) { return entrants.get(l.getIndice()); }
    public ArrayList<Service> getServices() { return services; }
    public int nbLieux() { return lieux.size(); }
    public int nbTroncons() { return troncons.size(); }
    public String getNom() { return nom; }
    public String getStation() { return station; }

    /** @return les pistes du domaine */
    public ArrayList<Piste> getPistes() {
        ArrayList<Piste> res = new ArrayList<Piste>();
        for (Troncon t : troncons) {
            if (t instanceof Piste) {
                res.add((Piste) t);
            }
        }
        return res;
    }

    /** @return les remontées (sans les objets « sens descendant ») */
    public ArrayList<Remontee> getRemontees() {
        ArrayList<Remontee> res = new ArrayList<Remontee>();
        for (Troncon t : troncons) {
            if (t instanceof Remontee && !((Remontee) t).isSensDescendant()) {
                res.add((Remontee) t);
            }
        }
        return res;
    }

    public Troncon getTroncon(String id) {
        for (Troncon t : troncons) {
            if (t.getId().equalsIgnoreCase(id)) {
                return t;
            }
        }
        return null;
    }

    public Service getService(String id) {
        for (Service s : services) {
            if (s.getId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }
}
