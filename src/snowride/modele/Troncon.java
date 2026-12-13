package snowride.modele;

/**
 * Un arc du graphe : tout ce qui relie un lieu de départ à un lieu d'arrivée.
 * Classe abstraite : un tronçon est soit une piste, soit une remontée.
 */
public abstract class Troncon {
    /** Capacité donnée aux pistes : une piste ne limite jamais le nombre de skieurs (H16). */
    public static final int CAPACITE_ILLIMITEE = 1000000;

    private String id;
    private String nom;
    private Lieu depart;
    private Lieu arrivee;
    private boolean ouvert;
    /** Numéro de l'arc (0..m-1), utilisé par les algorithmes de flot. */
    private int indice;

    public Troncon(String id, String nom, Lieu depart, Lieu arrivee, boolean ouvert) {
        this.id = id;
        this.nom = nom;
        this.depart = depart;
        this.arrivee = arrivee;
        this.ouvert = ouvert;
    }

    /**
     * Durée pour parcourir ce tronçon.
     * @param niveauSkieur niveau maximum du skieur (sert pour les pistes)
     * @return la durée en minutes
     */
    public abstract double duree(NiveauPiste niveauSkieur);

    /** @return le nombre maximal de skieurs par heure que ce tronçon peut faire passer */
    public abstract int getCapaciteHoraire();

    /** @return vrai pour une remontée (sert à compter les remontées d'un itinéraire) */
    public abstract boolean estRemontee();

    public String getId() { return id; }
    public String getNom() { return nom; }
    public Lieu getDepart() { return depart; }
    public Lieu getArrivee() { return arrivee; }
    public boolean estOuvert() { return ouvert; }
    public void setOuvert(boolean ouvert) { this.ouvert = ouvert; }
    public int getIndice() { return indice; }
    public void setIndice(int indice) { this.indice = indice; }

    @Override
    public String toString() { return nom; }
}
