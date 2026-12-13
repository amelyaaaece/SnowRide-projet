package snowride;

import java.util.LinkedHashMap;

/** Garde le résultat obtenu par chaque test (repris dans le tableau des résultats du rendu final). */
public class Journal {
    private static LinkedHashMap<String, String> obtenus = new LinkedHashMap<String, String>();

    public static void obtenu(String id, String texte) {
        String avant = obtenus.get(id);
        obtenus.put(id, avant == null ? texte : avant + " | " + texte);
    }

    public static String lire(String id) {
        String s = obtenus.get(id);
        return s == null ? "" : s;
    }
}
