package snowride.modele;

/** Personnel de la station connecté avec un identifiant : il peut modifier l'état du domaine. */
public class Gestionnaire extends Utilisateur {

    public Gestionnaire(String identifiant) { super(identifiant); }

    @Override
    public boolean peutModifier() { return true; }
}
