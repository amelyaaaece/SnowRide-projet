package snowride.vue;

import snowride.modele.*;
import snowride.modele.resultats.*;
import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;

/** Affichage et saisies en console. */
public class VueConsole implements Vue {
    private Scanner clavier;
    private PrintStream sortie;

    public VueConsole(Scanner clavier, PrintStream sortie) {
        this.clavier = clavier;
        this.sortie = sortie;
    }

    public void afficherTitre(String titre) {
        sortie.println();
        sortie.println("=== " + titre + " ===");
    }

    public void afficherMessage(String message) { sortie.println(message); }

    public void afficherErreur(String message) { sortie.println("[!] " + message); }

    public void afficherMenu(String titre, String[] options) {
        afficherTitre(titre);
        for (int i = 0; i < options.length; i++) {
            sortie.println("  " + (i + 1) + "  " + options[i]);
        }
        sortie.println("  0  Retour / Quitter");
    }

    public int lireEntier(String question, int min, int max) {
        while (true) {
            String s = lireTexte(question);
            try {
                int v = Integer.parseInt(s.trim());
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException e) {
                // on redemande
            }
            afficherErreur("Saisie invalide : entrez un nombre entre " + min + " et " + max + ".");
        }
    }

    public String lireTexte(String question) {
        sortie.print(question + " > ");
        if (!clavier.hasNextLine()) {
            sortie.println();
            throw new FinDesSaisiesException();
        }
        String s = clavier.nextLine();
        sortie.println(s);                     // écho : rend les captures lisibles quand les saisies viennent d'un fichier
        return s;
    }

    public void afficherDomaine(DomaineSkiable d, boolean seulementOuvert) {
        afficherTitre((seulementOuvert ? "Ce qui est ouvert - " : "Domaine ") + d.getNom());
        sortie.println("Lieux :");
        for (Lieu l : d.getLieux()) {
            sortie.printf(Locale.FRANCE, "  %-10s %-26s %5d m  (%s)%n", l.getId(), l.getNom(), l.getAltitude(), l.getZone());
        }
        sortie.println("Pistes :");
        for (Piste p : d.getPistes()) {
            if (!seulementOuvert || p.estOuvert()) {
                sortie.printf(Locale.FRANCE, "  %-4s %-24s %-6s %-9s %-10s -> %-10s %5d m  %s%n", p.getId(), p.getNom(), p.getNiveau(),
                        p.getType(), p.getDepart().getId(), p.getArrivee().getId(), p.getLongueur(), etat(p.estOuvert()));
            }
        }
        sortie.println("Remontées :");
        for (Remontee r : d.getRemontees()) {
            if (!seulementOuvert || r.estOuvert()) {
                sortie.printf(Locale.FRANCE, "  %-4s %-28s %-12s %-10s -> %-10s %4d sk/h  %s%n", r.getId(), r.getNom(), r.getType(),
                        r.getDepart().getId(), r.getArrivee().getId(), r.getCapaciteHoraire(), etat(r.estOuvert()));
            }
        }
        sortie.println("Services :");
        for (Service s : d.getServices()) {
            if (!seulementOuvert || s.estOuvert()) {
                sortie.printf(Locale.FRANCE, "  %-4s %-30s %-15s %-10s %s%n", s.getId(), s.getNom(), s.getType(), s.getLieu().getId(),
                        etat(s.estOuvert()));
            }
        }
    }

    public void afficherItineraire(Itineraire it) {
        afficherEtapes(it, "Itinéraire " + it.getDepart().getNom() + " -> " + it.getArrivee().getNom()
                + " (niveau " + it.getNiveauSkieur() + ") :");
    }

    private void afficherEtapes(Itineraire it, String entete) {
        sortie.println(entete);
        int i = 1;
        for (Troncon t : it.getEtapes()) {
            String detail;
            if (t instanceof Piste) {
                Piste p = (Piste) t;
                detail = "piste " + p.getNiveau() + ", " + p.getLongueur() + " m";
            } else {
                detail = "remontée " + ((Remontee) t).getType();
            }
            sortie.printf(Locale.FRANCE, "  %2d. %-30s %-28s %5.1f min%n", i, t.getNom(), "(" + detail + ")", t.duree(it.getNiveauSkieur()));
            i++;
        }
        sortie.printf(Locale.FRANCE, "Total : %.1f min, %d remontée(s), %.1f km skiés%n", it.dureeTotale(), it.nbRemontees(),
                it.distanceTotale() / 1000.0);
    }

    public void afficherParcours(ParcoursGlisse p) {
        afficherEtapes(p, "Parcours de glisse depuis " + p.getDepart().getNom() + " (niveau " + p.getNiveauSkieur() + ") :");
        sortie.println("Descentes : " + p.nbDescentes() + (p.estUneBoucle() ? " (retour au point de départ)" : ""));
    }

    public void afficherAccessibilite(BilanAccessibilite b) {
        if (b.toutEstAccessible()) {
            sortie.println("Tous les lieux sont accessibles depuis le front de neige, avec retour possible.");
            return;
        }
        sortie.println("Lieux isolés (inaccessibles) : " + noms(b.getLieuxIsoles().toArray()));
        sortie.println("Lieux pièges (sans retour)   : " + noms(b.getLieuxPieges().toArray()));
        sortie.println("Fermetures en cause          : " + noms(b.getFermeturesEnCause().toArray()));
    }

    public void afficherSaturation(DomaineSkiable d, BilanSaturation b) {
        sortie.println("Débit maximal " + b.getSource().getNom() + " -> " + b.getDestination().getNom()
                + " : " + b.getDebitMaximal() + " skieurs/h");
        sortie.printf(Locale.FRANCE, "  %-30s %9s %6s %6s%n", "Remontée", "Capacité", "Flot", "Taux");
        for (Remontee r : d.getRemontees()) {
            if (!r.estOuvert()) {
                sortie.printf(Locale.FRANCE, "  %-30s %9d %6s %6s%n", r.getNom(), r.getCapaciteHoraire(), "-", "fermée");
                continue;
            }
            int taux = b.tauxUtilisation(r);
            sortie.printf(Locale.FRANCE, "  %-30s %9d %6d %5d%%%s%n", r.getNom(), r.getCapaciteHoraire(), b.getFlot(r), taux,
                    taux == 100 ? "  <- saturée" : "");
        }
        sortie.println("Goulots d'étranglement : " + goulots(b));
    }

    public void afficherComparaison(BilanSaturation avant, BilanSaturation apres, String scenario) {
        sortie.println("Scénario : " + scenario);
        sortie.println("  Débit actuel   : " + avant.getDebitMaximal() + " skieurs/h, goulots : " + goulots(avant));
        sortie.println("  Débit simulé   : " + apres.getDebitMaximal() + " skieurs/h, goulots : " + goulots(apres));
        int gain = apres.getDebitMaximal() - avant.getDebitMaximal();
        sortie.println("  Gain           : " + (gain >= 0 ? "+" : "") + gain + " skieurs/h");
        sortie.println("  (simulation sur une copie : le domaine réel n'est pas modifié)");
    }

    private String goulots(BilanSaturation b) {
        String texte = "";
        for (Troncon t : b.getGoulots()) {
            if (!texte.isEmpty()) {
                texte += ", ";
            }
            texte += t.getNom() + " (" + t.getCapaciteHoraire() + ")";
        }
        return texte.isEmpty() ? "aucun" : texte;
    }

    private String noms(Object[] liste) {
        if (liste.length == 0) {
            return "aucun";
        }
        String texte = "";
        for (int i = 0; i < liste.length; i++) {
            texte += (i > 0 ? ", " : "") + liste[i];
        }
        return texte;
    }

    private String etat(boolean ouvert) { return ouvert ? "ouvert" : "FERMÉ"; }
}
