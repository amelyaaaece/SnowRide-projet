package snowride.modele;

/** Un service (salle hors-sac, sanitaires, poste de secours, restaurant) situé sur un lieu. */
public class Service {
    private String id;
    private String nom;
    private TypeService type;
    private Lieu lieu;
    private boolean ouvert;

    public Service(String id, String nom, TypeService type, Lieu lieu, boolean ouvert) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.lieu = lieu;
        this.ouvert = ouvert;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public TypeService getType() { return type; }
    public Lieu getLieu() { return lieu; }
    public boolean estOuvert() { return ouvert; }
    public void setOuvert(boolean ouvert) { this.ouvert = ouvert; }

    @Override
    public String toString() { return nom; }
}
