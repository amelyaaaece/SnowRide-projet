package snowride;

import snowride.controleur.Controleur;
import snowride.vue.VueConsole;
import java.util.Scanner;

/**
 * Point d'entrée de SnowRide.
 * Usage : java -cp bin snowride.Main [dossier des données]
 */
public class Main {
    public static void main(String[] args) {
        String dossier = args.length > 0 ? args[0] : "donnees";
        VueConsole vue = new VueConsole(new Scanner(System.in, "UTF-8"), System.out);
        new Controleur(vue, dossier, dossier + "/comptes.txt").demarrer();
    }
}
