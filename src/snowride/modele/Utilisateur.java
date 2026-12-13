package snowride.modele;

/** Une personne qui utilise l'application (borne usager ou gestionnaire). */
public abstract class Utilisateur {
    private String nom;

    public Utilisateur(String nom) { this.nom = nom; }

    public String getNom() { return nom; }

    /** @return vrai si l'utilisateur peut modifier l'état du domaine */
    public abstract boolean peutModifier();
}
