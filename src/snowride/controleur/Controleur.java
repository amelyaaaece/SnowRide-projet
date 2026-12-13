package snowride.controleur;

import snowride.algorithmes.*;
import snowride.donnees.*;
import snowride.modele.*;
import snowride.modele.resultats.*;
import snowride.vue.FinDesSaisiesException;
import snowride.vue.Vue;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Contrôleur (patron MVC) : reçoit les choix de l'utilisateur par la vue,
 * appelle le modèle et les algorithmes, puis demande l'affichage des résultats.
 */
public class Controleur {
    private Vue vue;
    private String dossierDonnees;
    private String fichierComptes;
    private DomaineSkiable domaine;
    private String cheminDomaine;
    private CriteresRecherche criteres = new CriteresRecherche();

    public Controleur(Vue vue, String dossierDonnees, String fichierComptes) {
        this.vue = vue;
        this.dossierDonnees = dossierDonnees;
        this.fichierComptes = fichierComptes;
    }

    /** Boucle principale du programme. */
    public void demarrer() {
        vue.afficherTitre("SnowRide - gestion d'un domaine skiable");
        try {
            boolean continuer = true;
            while (continuer) {
                String titre = "Menu principal" + (domaine == null ? " (aucun domaine chargé)" : " - " + domaine.getNom());
                vue.afficherMenu(titre, new String[]{"Choisir un domaine", "Espace usager (borne)", "Espace gestionnaire"});
                int choix = vue.lireEntier("Votre choix", 0, 3);
                if (choix == 0) {
                    continuer = false;
                } else if (choix == 1) {
                    choisirDomaine();
                } else if (domaine == null) {
                    vue.afficherErreur("Chargez d'abord un domaine (choix 1).");
                } else if (choix == 2) {
                    menuUsager();
                } else {
                    menuGestionnaire();
                }
            }
            vue.afficherMessage("Au revoir !");
        } catch (FinDesSaisiesException e) {
            vue.afficherMessage("(fin des saisies)");
        }
    }

    // ------------------------------------------------------------------ chargement (UC1)

    /** UC1 : affiche les fichiers du dossier de données et charge celui choisi. */
    public void choisirDomaine() {
        File[] fichiers = new File(dossierDonnees).listFiles();
        ArrayList<String> noms = new ArrayList<String>();
        if (fichiers != null) {
            for (File f : fichiers) {
                if (f.isFile() && f.getName().endsWith(".txt") && !f.getName().equals("comptes.txt")) {
                    noms.add(f.getName());
                }
            }
        }
        String[] options = new String[noms.size() + 1];
        String[] tri = noms.toArray(new String[0]);
        Arrays.sort(tri);
        for (int i = 0; i < tri.length; i++) {
            options[i] = tri[i];
        }
        options[tri.length] = "Autre fichier (saisir le chemin)";
        vue.afficherMenu("Choisir un domaine", options);
        int choix = vue.lireEntier("Votre choix", 0, options.length);
        if (choix == 0) {
            return;
        }
        String chemin = (choix <= tri.length) ? dossierDonnees + File.separator + tri[choix - 1] : vue.lireTexte("Chemin du fichier");
        chargerDomaine(chemin);
    }

    /** Charge un domaine ; en cas d'erreur, le domaine précédent est conservé. */
    public boolean chargerDomaine(String chemin) {
        try {
            DomaineSkiable d = new ChargeurDomaine().charger(chemin);
            domaine = d;
            cheminDomaine = chemin;
            vue.afficherMessage(d.getNom() + " chargé : " + d.nbLieux() + " lieux, " + d.getPistes().size() + " pistes, "
                    + d.getRemontees().size() + " remontées, " + d.getServices().size() + " services.");
            return true;
        } catch (FormatFichierException e) {
            vue.afficherErreur("Fichier refusé. " + e.getMessage());
        } catch (IOException e) {
            vue.afficherErreur("Impossible de lire le fichier : " + chemin);
        }
        return false;
    }

    // ------------------------------------------------------------------ espace usager

    private void menuUsager() {
        boolean continuer = true;
        while (continuer) {
            vue.afficherMenu("Espace usager - niveau max " + criteres.getNiveauMax() + ", critère " + criteres.getObjectif(),
                    new String[]{"Consulter le domaine", "Voir ce qui est ouvert", "Rechercher un itinéraire",
                            "Rechercher un parcours de glisse", "Service ouvert le plus proche", "Modifier mes critères"});
            int choix = vue.lireEntier("Votre choix", 0, 6);
            switch (choix) {
                case 0: continuer = false; break;
                case 1: vue.afficherDomaine(domaine, false); break;
                case 2: vue.afficherDomaine(domaine, true); break;
                case 3: demanderItineraire(); break;
                case 4: demanderParcours(); break;
                case 5: demanderService(); break;
                default: modifierCriteres(); break;
            }
        }
    }

    private void demanderItineraire() {
        Lieu dep = lireLieu("Lieu de départ");
        Lieu arr = lireLieu("Lieu d'arrivée");
        rechercherItineraire(dep, arr);
    }

    /** UC4 / UC6 : itinéraire avec les critères de la session ; explique l'absence de solution. */
    public Itineraire rechercherItineraire(Lieu dep, Lieu arr) {
        if (dep == arr) {
            vue.afficherMessage("Vous êtes déjà à destination.");
            return null;
        }
        Itineraire it = new Dijkstra().plusCourtChemin(domaine, dep, arr, criteres);
        if (it != null) {
            vue.afficherItineraire(it);
        } else {
            vue.afficherErreur(raisonAucunItineraire(dep, arr));
        }
        return it;
    }

    /** Cherche pourquoi il n'y a pas d'itinéraire : critères trop stricts, fermetures, ou domaine. */
    private String raisonAucunItineraire(Lieu dep, Lieu arr) {
        Dijkstra dj = new Dijkstra();
        if (criteres.aDesRestrictions() && dj.plusCourtChemin(domaine, dep, arr, new CriteresRecherche()) != null) {
            return "Aucun itinéraire avec vos critères (niveau maximum " + criteres.getNiveauMax()
                    + (criteres.getTypesPisteExclus().isEmpty() ? "" : ", types exclus " + criteres.getTypesPisteExclus())
                    + "). Un itinéraire existe si vous les assouplissez.";
        }
        boolean uneRemonteeOuverte = false;
        for (Remontee r : domaine.getRemontees()) {
            if (r.estOuvert()) {
                uneRemonteeOuverte = true;
            }
        }
        DomaineSkiable toutOuvert = domaine.copie();
        for (Troncon t : toutOuvert.getTroncons()) {
            t.setOuvert(true);
        }
        Lieu d2 = toutOuvert.getLieu(dep.getId());
        Lieu a2 = toutOuvert.getLieu(arr.getId());
        if (dj.plusCourtChemin(toutOuvert, d2, a2, criteres) != null) {
            return "Aucun itinéraire : des pistes ou remontées fermées bloquent le passage"
                    + (uneRemonteeOuverte ? "." : " (aucune remontée n'est ouverte).");
        }
        return "Aucun itinéraire entre ces deux lieux, même avec tout ouvert"
                + (criteres.aDesRestrictions() ? " (avec votre niveau maximum " + criteres.getNiveauMax() + ")." : ".");
    }

    private void demanderParcours() {
        Lieu dep = lireLieu("Lieu de départ");
        int duree = vue.lireEntier("Durée maximale en minutes (1 à 600)", 1, 600);
        boolean retour = vue.lireEntier("Revenir au point de départ ? (1 oui, 2 non)", 1, 2) == 1;
        ParcoursGlisse p = new RechercheParcoursGlisse().rechercher(domaine, dep, duree, retour, criteres);
        if (p == null) {
            vue.afficherErreur("Aucun parcours possible en " + duree + " min avec ces critères.");
        } else {
            vue.afficherParcours(p);
        }
    }

    private void demanderService() {
        TypeService[] types = TypeService.values();
        String[] options = new String[types.length];
        for (int i = 0; i < types.length; i++) {
            options[i] = types[i].toString();
        }
        vue.afficherMenu("Type de service", options);
        int choix = vue.lireEntier("Votre choix", 0, types.length);
        if (choix == 0) {
            return;
        }
        Lieu dep = lireLieu("Vous êtes à");
        serviceLePlusProche(dep, types[choix - 1]);
    }

    /** F7 : service ouvert le plus proche. */
    public Itineraire serviceLePlusProche(Lieu dep, TypeService type) {
        Itineraire it = new Dijkstra().plusProche(domaine, dep, type, criteres);
        if (it == null) {
            boolean existe = false;
            for (Service s : domaine.getServices()) {
                if (s.getType() == type && s.estOuvert()) {
                    existe = true;
                }
            }
            vue.afficherErreur(existe ? "Aucun service " + type + " ouvert n'est atteignable depuis " + dep.getNom() + "."
                    : "Aucun service " + type + " ouvert sur le domaine.");
        } else if (it.getEtapes().isEmpty()) {
            vue.afficherMessage("Le service " + type + " le plus proche est sur place, à " + dep.getNom() + " (0 min).");
        } else {
            vue.afficherMessage("Service " + type + " ouvert le plus proche : " + it.getArrivee().getNom());
            vue.afficherItineraire(it);
        }
        return it;
    }

    private void modifierCriteres() {
        NiveauPiste[] niveaux = NiveauPiste.values();
        int n = vue.lireEntier("Niveau maximum (1 verte, 2 bleue, 3 rouge, 4 noire)", 1, 4);
        criteres.setNiveauMax(niveaux[n - 1]);
        int o = vue.lireEntier("Critère (1 plus rapide, 2 plus court, 3 moins de remontées, 4 multicritère)", 1, 4);
        criteres.setObjectif(Objectif.values()[o - 1]);
        if (o == 4) {
            int a = vue.lireEntier("Poids de la durée a (0 à 10)", 0, 10);
            int b = vue.lireEntier("Poids d'une remontée b (0 à 60)", 0, 60);
            criteres.setPoidsMulticritere(a, b);
        }
        String ex = vue.lireTexte("Types de piste à éviter (ex : SNOWPARK,BOSSES ; vide = aucun)");
        criteres.getTypesPisteExclus().clear();
        for (String s : ex.split(",")) {
            if (s.trim().isEmpty()) {
                continue;
            }
            try {
                criteres.exclure(TypePiste.valueOf(s.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                vue.afficherErreur("Type ignoré : " + s.trim());
            }
        }
        vue.afficherMessage("Critères enregistrés.");
    }

    // ------------------------------------------------------------------ espace gestionnaire

    /** UC7 : connexion, 3 essais au maximum. */
    private boolean connecter() {
        GestionComptes comptes;
        try {
            comptes = new GestionComptes(fichierComptes);
        } catch (IOException e) {
            vue.afficherErreur("Fichier des comptes introuvable : " + fichierComptes);
            return false;
        }
        for (int essai = 1; essai <= 3; essai++) {
            String id = vue.lireTexte("Identifiant");
            String mdp = vue.lireTexte("Mot de passe");
            if (comptes.authentifier(id, mdp)) {
                vue.afficherMessage("Bienvenue " + id + ".");
                return true;
            }
            vue.afficherErreur("Identifiant ou mot de passe incorrect (essai " + essai + "/3).");
        }
        vue.afficherErreur("Trop d'essais : retour au menu principal.");
        return false;
    }

    private void menuGestionnaire() {
        if (!connecter()) {
            return;
        }
        boolean continuer = true;
        while (continuer) {
            vue.afficherMenu("Espace gestionnaire - " + domaine.getNom(),
                    new String[]{"Ouvrir / fermer une piste ou une remontée", "Ouvrir / fermer un service",
                            "Analyser l'accessibilité", "Analyser la saturation (F15)",
                            "Simuler une amélioration (F16)", "Sauvegarder l'état du domaine"});
            int choix = vue.lireEntier("Votre choix", 0, 6);
            switch (choix) {
                case 0: continuer = false; break;
                case 1: demanderChangementEtat(); break;
                case 2: demanderEtatService(); break;
                case 3: analyserAccessibilite(); break;
                case 4: demanderSaturation(); break;
                case 5: demanderSimulation(); break;
                default: sauvegarder(); break;
            }
        }
    }

    private void demanderChangementEtat() {
        String id = vue.lireTexte("Identifiant de la piste ou de la remontée (ex : P01, R06)");
        boolean ouvrir = vue.lireEntier("1 ouvrir, 2 fermer", 1, 2) == 1;
        changerEtat(id, ouvrir);
    }

    /** UC8 / UC9 : ouvre ou ferme un tronçon (avertit s'il est déjà dans cet état). */
    public boolean changerEtat(String id, boolean ouvrir) {
        Troncon t = domaine.getTroncon(id.trim());
        if (t == null || t.getId().endsWith("-D")) {
            vue.afficherErreur("Tronçon inconnu : " + id);
            return false;
        }
        if (t.estOuvert() == ouvrir) {
            vue.afficherErreur("Avertissement : " + t.getNom() + " est déjà " + (ouvrir ? "ouvert(e)." : "fermé(e)."));
            return false;
        }
        domaine.changerEtat(t.getId(), ouvrir);
        vue.afficherMessage(t.getNom() + " est maintenant " + (ouvrir ? "ouvert(e)." : "fermé(e)."));
        if (!ouvrir) {
            vue.afficherMessage("Conseil : lancez l'analyse d'accessibilité (choix 3) pour voir l'effet de cette fermeture.");
        }
        return true;
    }

    private void demanderEtatService() {
        String id = vue.lireTexte("Identifiant du service (ex : S07)");
        boolean ouvrir = vue.lireEntier("1 ouvrir, 2 fermer", 1, 2) == 1;
        changerEtatService(id, ouvrir);
    }

    /** UC10 : met à jour l'état d'un service. */
    public boolean changerEtatService(String id, boolean ouvrir) {
        Service s = domaine.getService(id.trim());
        if (s == null) {
            vue.afficherErreur("Service inconnu : " + id);
            return false;
        }
        s.setOuvert(ouvrir);
        vue.afficherMessage(s.getNom() + " est maintenant " + (ouvrir ? "ouvert." : "fermé."));
        return true;
    }

    /** UC11 : analyse d'accessibilité depuis le front de neige. */
    public BilanAccessibilite analyserAccessibilite() {
        Lieu front = ParcoursLargeur.frontDeNeige(domaine);
        BilanAccessibilite b = new ParcoursLargeur().analyser(domaine, front);
        vue.afficherTitre("Accessibilité depuis " + front.getNom());
        vue.afficherAccessibilite(b);
        return b;
    }

    private void demanderSaturation() {
        Lieu dest = lireLieu("Destination étudiée");
        analyserSaturation(dest);
    }

    /** F15 : débit maximal du front de neige vers la destination, goulots et taux d'utilisation. */
    public BilanSaturation analyserSaturation(Lieu destination) {
        Lieu front = ParcoursLargeur.frontDeNeige(domaine);
        if (destination == front) {
            vue.afficherErreur("Analyse impossible : la destination doit être différente du front de neige.");
            return null;
        }
        BilanSaturation b = new FlotMaximum().analyser(domaine, front, destination);
        vue.afficherTitre("Saturation des remontées");
        vue.afficherSaturation(domaine, b);
        return b;
    }

    private void demanderSimulation() {
        String id = vue.lireTexte("Remontée à améliorer (ex : R06)");
        Troncon t = domaine.getTroncon(id.trim());
        if (!(t instanceof Remontee) || t.getId().endsWith("-D")) {
            vue.afficherErreur("Remontée inconnue : " + id);
            return;
        }
        int type = vue.lireEntier("1 changer la capacité (augmenter / remplacer), 2 doubler la remontée", 1, 2);
        int capacite = 0;
        if (type == 1) {
            capacite = vue.lireEntier("Nouvelle capacité en skieurs/h", 1, 20000);
        }
        Lieu dest = lireLieu("Destination étudiée");
        simulerAmelioration(t.getId(), type == 2, capacite, dest);
    }

    /** F16 : compare le débit actuel et le débit simulé ; le domaine réel n'est pas modifié. */
    public BilanSaturation simulerAmelioration(String idRemontee, boolean doubler, int capacite, Lieu destination) {
        Lieu front = ParcoursLargeur.frontDeNeige(domaine);
        if (destination == front) {
            vue.afficherErreur("Analyse impossible : la destination doit être différente du front de neige.");
            return null;
        }
        BilanSaturation avant = new FlotMaximum().analyser(domaine, front, destination);
        BilanSaturation apres;
        String scenario;
        SimulationAmelioration sim = new SimulationAmelioration();
        try {
            if (doubler) {
                apres = sim.doubler(domaine, idRemontee, front.getId(), destination.getId());
                scenario = "doubler " + domaine.getTroncon(idRemontee).getNom();
            } else {
                apres = sim.changerCapacite(domaine, idRemontee, capacite, front.getId(), destination.getId());
                scenario = domaine.getTroncon(idRemontee).getNom() + " à " + capacite + " skieurs/h";
            }
        } catch (IllegalArgumentException e) {
            vue.afficherErreur("Simulation refusée : " + e.getMessage());
            return null;
        }
        vue.afficherTitre("Simulation d'une amélioration");
        vue.afficherComparaison(avant, apres, scenario);
        return apres;
    }

    /** F13 : réécrit le fichier du domaine avec l'état actuel. */
    public void sauvegarder() {
        try {
            new SauvegardeDomaine().sauvegarder(domaine, cheminDomaine);
            vue.afficherMessage("État sauvegardé dans " + cheminDomaine);
        } catch (IOException e) {
            vue.afficherErreur("Sauvegarde impossible : " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ outils

    /** Demande un lieu (identifiant ou nom) jusqu'à ce qu'il existe. */
    private Lieu lireLieu(String question) {
        while (true) {
            String s = vue.lireTexte(question + " (identifiant ou nom)");
            Lieu l = domaine.chercherLieu(s);
            if (l != null) {
                return l;
            }
            vue.afficherErreur("Lieu inconnu : « " + s + " ». Réessayez.");
        }
    }

    public DomaineSkiable getDomaine() { return domaine; }
    public CriteresRecherche getCriteres() { return criteres; }
}
