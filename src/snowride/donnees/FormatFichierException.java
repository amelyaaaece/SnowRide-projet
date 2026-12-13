package snowride.donnees;

/** Erreur dans un fichier de domaine : le message indique toujours la ligne fautive. */
public class FormatFichierException extends Exception {
    private int numLigne;

    public FormatFichierException(int numLigne, String message) {
        super("Ligne " + numLigne + " : " + message);
        this.numLigne = numLigne;
    }

    public int getNumLigne() { return numLigne; }
}
