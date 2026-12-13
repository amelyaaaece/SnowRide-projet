package snowride.donnees;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;

/** Comptes des gestionnaires, lus dans un fichier séparé (H8) : une ligne « identifiant;motdepasse ». */
public class GestionComptes {
    private HashMap<String, String> comptes = new HashMap<String, String>();

    public GestionComptes(String chemin) throws IOException {
        BufferedReader lecteur = new BufferedReader(new InputStreamReader(new FileInputStream(chemin), "UTF-8"));
        String ligne;
        while ((ligne = lecteur.readLine()) != null) {
            ligne = ligne.trim();
            if (ligne.isEmpty() || ligne.startsWith("#")) {
                continue;
            }
            String[] c = ligne.split(";");
            if (c.length == 2) {
                comptes.put(c[0].trim(), c[1].trim());
            }
        }
        lecteur.close();
    }

    /** @return vrai si l'identifiant existe et que le mot de passe est le bon */
    public boolean authentifier(String identifiant, String motDePasse) {
        String attendu = comptes.get(identifiant);
        return attendu != null && attendu.equals(motDePasse);
    }
}
