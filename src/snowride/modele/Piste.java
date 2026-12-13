package snowride.modele;

/** Une piste : arc descendant du graphe. */
public class Piste extends Troncon {
    private NiveauPiste niveau;
    private TypePiste type;
    private int longueur;

    public Piste(String id, String nom, Lieu depart, Lieu arrivee, NiveauPiste niveau, TypePiste type,
                 int longueur, boolean ouvert) {
        super(id, nom, depart, arrivee, ouvert);
        this.niveau = niveau;
        this.type = type;
        this.longueur = longueur;
    }

    /** Durée = longueur / (vitesse de la piste x coefficient du skieur), hypothèse H2. */
    @Override
    public double duree(NiveauPiste niveauSkieur) {
        return longueur / (niveau.getVitesse() * niveauSkieur.getCoefficient());
    }

    /** Une piste ne limite pas le nombre de skieurs (H16). */
    @Override
    public int getCapaciteHoraire() { return CAPACITE_ILLIMITEE; }

    @Override
    public boolean estRemontee() { return false; }

    public NiveauPiste getNiveau() { return niveau; }
    public TypePiste getType() { return type; }
    public int getLongueur() { return longueur; }
}
