package snowride.modele;

/**
 * Niveau d'une piste, et aussi niveau maximum choisi par un skieur (H3).
 * Chaque niveau porte deux valeurs utilisées pour calculer les durées (rendu 4, partie 1.1) :
 * la vitesse moyenne sur une piste de ce niveau, et le coefficient appliqué
 * à la vitesse d'un skieur dont c'est le niveau maximum.
 */
public enum NiveauPiste {
    VERTE(250, 0.7),
    BLEUE(300, 0.85),
    ROUGE(330, 1.0),
    NOIRE(300, 1.15);

    private final double vitesse;      // mètres par minute
    private final double coefficient;  // appliqué au skieur

    NiveauPiste(double vitesse, double coefficient) {
        this.vitesse = vitesse;
        this.coefficient = coefficient;
    }

    /** @return vitesse moyenne sur une piste de ce niveau, en m/min */
    public double getVitesse() { return vitesse; }

    /** @return coefficient de vitesse d'un skieur dont c'est le niveau maximum */
    public double getCoefficient() { return coefficient; }

    /** @return vrai si ce niveau n'est pas plus difficile que le niveau donné */
    public boolean estAuPlus(NiveauPiste max) { return this.ordinal() <= max.ordinal(); }
}
