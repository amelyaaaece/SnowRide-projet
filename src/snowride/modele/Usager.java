package snowride.modele;

/** Utilisateur d'une borne : skieur, snowboardeur ou piéton. */
public class Usager extends Utilisateur {
    private NiveauPiste niveauMax;

    public Usager(NiveauPiste niveauMax) {
        super("usager");
        this.niveauMax = niveauMax;
    }

    public NiveauPiste getNiveauMax() { return niveauMax; }
    public void setNiveauMax(NiveauPiste niveauMax) { this.niveauMax = niveauMax; }

    @Override
    public boolean peutModifier() { return false; }
}
