package snowride;

import snowride.controleur.Controleur;
import snowride.donnees.ChargeurDomaine;
import snowride.modele.DomaineSkiable;
import snowride.vue.VueConsole;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Scanner;

/** Outils communs aux tests : chargement des jeux de données et sessions console simulées. */
public class OutilsTest {
    public static final String D1 = "donnees/mini.txt";
    public static final String D2 = "donnees/val_neige.txt";
    public static final String D4 = "donnees/trois_combes.txt";

    public static DomaineSkiable charger(String chemin) {
        try {
            return new ChargeurDomaine().charger(chemin);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Arrondi au dixième, écrit à la française (ex : 17,1). */
    public static String min(double v) {
        return String.format(Locale.FRANCE, "%.1f", v);
    }

    /** Contrôleur relié à une console simulée ; la sortie est récupérée dans le flux donné. */
    public static Controleur controleur(String saisies, ByteArrayOutputStream sortie) {
        VueConsole vue = new VueConsole(new Scanner(new ByteArrayInputStream(saisies.getBytes())),
                new PrintStream(sortie, true));
        return new Controleur(vue, "donnees", "donnees/comptes.txt");
    }

    /**
     * Lance le programme complet avec des saisies au clavier simulées.
     * La sortie est aussi enregistrée dans sorties_tests/ID.txt (pour les captures d'écran).
     */
    public static String session(String id, String saisies) {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        controleur(saisies, sortie).demarrer();
        String texte = sortie.toString();
        try {
            new File("sorties_tests").mkdirs();
            PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream("sorties_tests/" + id + ".txt"), "UTF-8"));
            pw.print(texte);
            pw.close();
        } catch (Exception e) {
            // l'enregistrement n'est qu'une aide pour les captures
        }
        return texte;
    }

    /** @return la ligne de la sortie qui contient le motif (pour la noter comme résultat obtenu) */
    public static String ligne(String texte, String motif) {
        for (String l : texte.split("\n")) {
            if (l.contains(motif)) {
                return l.trim();
            }
        }
        return "(introuvable : " + motif + ")";
    }
}
