package snowride.donnees;

import snowride.modele.*;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Lit un fichier texte de domaine (sections [DOMAINE], [LIEUX], [PISTES], [REMONTEES], [SERVICES])
 * et construit le graphe. Chaque incohérence lève une FormatFichierException avec la ligne fautive.
 */
public class ChargeurDomaine {

    public DomaineSkiable charger(String chemin) throws IOException, FormatFichierException {
        BufferedReader lecteur = new BufferedReader(new InputStreamReader(new FileInputStream(chemin), "UTF-8"));
        try {
            return lire(lecteur);
        } finally {
            lecteur.close();
        }
    }

    private DomaineSkiable lire(BufferedReader lecteur) throws IOException, FormatFichierException {
        DomaineSkiable domaine = null;
        String section = "";
        String ligne;
        int num = 0;

        while ((ligne = lecteur.readLine()) != null) {
            num++;
            ligne = ligne.trim();
            if (ligne.isEmpty() || ligne.startsWith("#")) {
                continue;
            }
            if (ligne.startsWith("[")) {
                section = ligne;
                continue;
            }
            String[] c = ligne.split(";");

            if (section.equals("[DOMAINE]")) {
                domaine = new DomaineSkiable(c[0], c.length > 1 ? c[1] : "");
            } else if (section.equals("[LIEUX]")) {
                verifierNbChamps(c, 5, num);
                verifierDomaine(domaine, num);
                if (domaine.getLieu(c[0]) != null) {
                    throw new FormatFichierException(num, "lieu en double : " + c[0]);
                }
                TypeLieu type = lireTypeLieu(c[3], num);
                domaine.ajouterLieu(new Lieu(c[0], c[1], lireEntier(c[2], num), type, c[4], domaine.nbLieux()));
            } else if (section.equals("[PISTES]")) {
                verifierNbChamps(c, 8, num);
                Lieu dep = lireLieu(domaine, c[2], num);
                Lieu arr = lireLieu(domaine, c[3], num);
                verifierIdentifiantLibre(domaine, c[0], num);
                NiveauPiste niveau = lireNiveau(c[4], num);
                TypePiste type = lireTypePiste(c[5], num);
                if (dep.getAltitude() <= arr.getAltitude()) {
                    throw new FormatFichierException(num, "la piste " + c[0] + " monte (H15)");
                }
                domaine.ajouterTroncon(new Piste(c[0], c[1], dep, arr, niveau, type, lireEntier(c[6], num), lireEtat(c[7], num)));
            } else if (section.equals("[REMONTEES]")) {
                verifierNbChamps(c, 10, num);
                Lieu dep = lireLieu(domaine, c[2], num);
                Lieu arr = lireLieu(domaine, c[3], num);
                verifierIdentifiantLibre(domaine, c[0], num);
                TypeRemontee type = lireTypeRemontee(c[4], num);
                int trajet = lireEntier(c[5], num);
                int attente = lireEntier(c[6], num);
                int capacite = lireEntier(c[7], num);
                if (capacite <= 0) {
                    throw new FormatFichierException(num, "capacité de " + c[0] + " doit être > 0");
                }
                boolean descente = lireOuiNon(c[8], num);
                boolean ouvert = lireEtat(c[9], num);
                domaine.ajouterTroncon(new Remontee(c[0], c[1], dep, arr, type, trajet, attente, capacite, descente, false, ouvert));
                if (descente) {
                    // un arc par sens (choix du rendu 2)
                    domaine.ajouterTroncon(new Remontee(c[0] + "-D", c[1] + " (descente)", arr, dep, type, trajet, attente,
                            capacite, true, true, ouvert));
                }
            } else if (section.equals("[SERVICES]")) {
                verifierNbChamps(c, 5, num);
                Lieu lieu = lireLieu(domaine, c[3], num);
                TypeService type = lireTypeService(c[2], num);
                domaine.ajouterService(new Service(c[0], c[1], type, lieu, lireEtat(c[4], num)));
            } else {
                throw new FormatFichierException(num, "ligne en dehors d'une section connue");
            }
        }
        if (domaine == null) {
            throw new FormatFichierException(0, "section [DOMAINE] absente");
        }
        if (domaine.nbLieux() == 0) {
            throw new FormatFichierException(num, "le domaine ne contient aucun lieu");
        }
        return domaine;
    }

    private void verifierNbChamps(String[] c, int attendu, int num) throws FormatFichierException {
        if (c.length != attendu) {
            throw new FormatFichierException(num, attendu + " champs attendus, " + c.length + " trouvés");
        }
    }

    private void verifierDomaine(DomaineSkiable d, int num) throws FormatFichierException {
        if (d == null) {
            throw new FormatFichierException(num, "[DOMAINE] doit être la première section");
        }
    }

    private void verifierIdentifiantLibre(DomaineSkiable d, String id, int num) throws FormatFichierException {
        if (d.getTroncon(id) != null) {
            throw new FormatFichierException(num, "identifiant en double : " + id);
        }
    }

    private Lieu lireLieu(DomaineSkiable d, String id, int num) throws FormatFichierException {
        verifierDomaine(d, num);
        Lieu l = d.getLieu(id);
        if (l == null) {
            throw new FormatFichierException(num, "lieu inconnu : " + id);
        }
        return l;
    }

    private int lireEntier(String s, int num) throws FormatFichierException {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new FormatFichierException(num, "nombre attendu au lieu de « " + s + " »");
        }
    }

    private boolean lireEtat(String s, int num) throws FormatFichierException {
        if (s.trim().equals("OUVERT")) {
            return true;
        }
        if (s.trim().equals("FERME")) {
            return false;
        }
        throw new FormatFichierException(num, "état OUVERT ou FERME attendu");
    }

    private boolean lireOuiNon(String s, int num) throws FormatFichierException {
        if (s.trim().equals("OUI")) {
            return true;
        }
        if (s.trim().equals("NON")) {
            return false;
        }
        throw new FormatFichierException(num, "OUI ou NON attendu pour la descente");
    }

    private NiveauPiste lireNiveau(String s, int num) throws FormatFichierException {
        try {
            return NiveauPiste.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(num, "niveau inconnu : " + s);
        }
    }

    private TypePiste lireTypePiste(String s, int num) throws FormatFichierException {
        try {
            return TypePiste.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(num, "type de piste inconnu : " + s);
        }
    }

    private TypeRemontee lireTypeRemontee(String s, int num) throws FormatFichierException {
        try {
            return TypeRemontee.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(num, "type de remontée inconnu : " + s);
        }
    }

    private TypeService lireTypeService(String s, int num) throws FormatFichierException {
        try {
            return TypeService.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(num, "type de service inconnu : " + s);
        }
    }

    private TypeLieu lireTypeLieu(String s, int num) throws FormatFichierException {
        try {
            return TypeLieu.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new FormatFichierException(num, "type de lieu inconnu : " + s);
        }
    }
}
