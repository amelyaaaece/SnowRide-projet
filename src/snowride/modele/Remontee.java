package snowride.modele;

/**
 * Une remontée mécanique : arc montant.
 * Si la descente est autorisée (H4), le domaine contient un deuxième objet Remontee
 * pour le sens descendant (identifiant terminé par « -D »).
 */
public class Remontee extends Troncon {
    private TypeRemontee type;
    private int dureeTrajet;
    private int attenteMoyenne;
    private int capaciteHoraire;
    private boolean descenteAutorisee;
    private boolean sensDescendant;

    public Remontee(String id, String nom, Lieu depart, Lieu arrivee, TypeRemontee type, int dureeTrajet,
                    int attenteMoyenne, int capaciteHoraire, boolean descenteAutorisee, boolean sensDescendant,
                    boolean ouvert) {
        super(id, nom, depart, arrivee, ouvert);
        if (capaciteHoraire <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive");
        }
        this.type = type;
        this.dureeTrajet = dureeTrajet;
        this.attenteMoyenne = attenteMoyenne;
        this.capaciteHoraire = capaciteHoraire;
        this.descenteAutorisee = descenteAutorisee;
        this.sensDescendant = sensDescendant;
    }

    /** Durée = trajet + attente moyenne, quel que soit le niveau du skieur. */
    @Override
    public double duree(NiveauPiste niveauSkieur) {
        return dureeTrajet + attenteMoyenne;
    }

    @Override
    public int getCapaciteHoraire() { return capaciteHoraire; }

    /** Change la capacité (scénarios « augmenter » ou « remplacer » une remontée). */
    public void setCapaciteHoraire(int capaciteHoraire) {
        if (capaciteHoraire <= 0) {
            throw new IllegalArgumentException("La capacité doit être positive");
        }
        this.capaciteHoraire = capaciteHoraire;
    }

    @Override
    public boolean estRemontee() { return true; }

    public TypeRemontee getType() { return type; }
    public int getDureeTrajet() { return dureeTrajet; }
    public int getAttenteMoyenne() { return attenteMoyenne; }
    public boolean isDescenteAutorisee() { return descenteAutorisee; }
    /** @return vrai si cet objet représente le sens descendant d'une télécabine ou d'un téléphérique */
    public boolean isSensDescendant() { return sensDescendant; }
}
