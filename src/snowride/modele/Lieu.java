package snowride.modele;

import java.util.ArrayList;

/**
 * Un lieu du domaine skiable : c'est un sommet du graphe
 * (gare de remontée, croisement, front de neige...).
 */
public class Lieu {
    private String id;
    private String nom;
    private int altitude;
    private TypeLieu type;
    private String zone;
    /** Numéro du sommet (0..n-1), utilisé par les algorithmes pour leurs tableaux. */
    private int indice;
    private ArrayList<Service> services = new ArrayList<Service>();

    public Lieu(String id, String nom, int altitude, TypeLieu type, String zone, int indice) {
        this.id = id;
        this.nom = nom;
        this.altitude = altitude;
        this.type = type;
        this.zone = zone;
        this.indice = indice;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public int getAltitude() { return altitude; }
    public TypeLieu getType() { return type; }
    public String getZone() { return zone; }
    public int getIndice() { return indice; }
    public ArrayList<Service> getServices() { return services; }
    public void ajouterService(Service s) { services.add(s); }

    /** @return vrai si un service ouvert de ce type se trouve sur ce lieu */
    public boolean aServiceOuvert(TypeService type) {
        for (Service s : services) {
            if (s.getType() == type && s.estOuvert()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() { return nom; }
}
