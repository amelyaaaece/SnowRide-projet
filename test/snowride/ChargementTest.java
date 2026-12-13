package snowride;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.OutilsTest.*;

import org.junit.jupiter.api.Test;
import snowride.controleur.Controleur;
import snowride.donnees.ChargeurDomaine;
import snowride.donnees.FormatFichierException;
import snowride.donnees.SauvegardeDomaine;
import snowride.modele.*;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Chargement et validation des données (C01 à C16). */
public class ChargementTest {

    private void verifierTailles(String id, String fichier, int lieux, int pistes, int remontees, int services) {
        DomaineSkiable d = charger(fichier);
        Journal.obtenu(id, d.nbLieux() + " lieux, " + d.getPistes().size() + " pistes, " + d.getRemontees().size()
                + " remontées, " + d.getServices().size() + " services");
        assertEquals(lieux, d.nbLieux());
        assertEquals(pistes, d.getPistes().size());
        assertEquals(remontees, d.getRemontees().size());
        assertEquals(services, d.getServices().size());
    }

    @Test
    void C01_chargementD1() { verifierTailles("C01", D1, 5, 6, 3, 3); }

    @Test
    void C02_chargementD2() { verifierTailles("C02", D2, 10, 14, 8, 7); }

    @Test
    void C03_chargementD4() { verifierTailles("C03", D4, 22, 36, 17, 12); }

    @Test
    void C04_descenteAutoriseeDeuxArcs() {
        DomaineSkiable d = charger(D2);
        Troncon montee = d.getTroncon("R01");
        Troncon descente = d.getTroncon("R01-D");
        Journal.obtenu("C04", montee.getDepart().getId() + " -> " + montee.getArrivee().getId() + " et "
                + descente.getDepart().getId() + " -> " + descente.getArrivee().getId());
        assertEquals("FRONT", montee.getDepart().getId());
        assertEquals("PLATEAU", montee.getArrivee().getId());
        assertEquals("PLATEAU", descente.getDepart().getId());
        assertEquals("FRONT", descente.getArrivee().getId());
    }

    private void verifierErreur(String id, String fichier, String messageAttendu) {
        FormatFichierException e = assertThrows(FormatFichierException.class,
                () -> new ChargeurDomaine().charger("donnees/erreurs/" + fichier));
        Journal.obtenu(id, "refusé : « " + e.getMessage() + " »");
        assertTrue(e.getMessage().contains(messageAttendu), "message obtenu : " + e.getMessage());
    }

    @Test
    void C05_pisteQuiMonte() { verifierErreur("C05", "e01_piste_qui_monte.txt", "Ligne 31 : la piste P06 monte (H15)"); }

    @Test
    void C06_lieuInconnu() { verifierErreur("C06", "e02_lieu_inconnu.txt", "Ligne 48 : lieu inconnu : CRETES"); }

    @Test
    void C07_nombreIllisible() { verifierErreur("C07", "e03_nombre_illisible.txt", "Ligne 45 : nombre attendu au lieu de « neuf-cents »"); }

    @Test
    void C08_champManquant() { verifierErreur("C08", "e04_champ_manquant.txt", "Ligne 34 : 8 champs attendus, 7 trouvés"); }

    @Test
    void C09_lieuEnDouble() { verifierErreur("C09", "e05_lieu_en_double.txt", "Ligne 18 : lieu en double : LAC"); }

    @Test
    void C10_etatInvalide() { verifierErreur("C10", "e06_etat_invalide.txt", "Ligne 36 : état OUVERT ou FERME attendu"); }

    @Test
    void C11_capaciteNulle() { verifierErreur("C11", "e07_capacite_nulle.txt", "Ligne 50 : capacité de R08 doit être > 0"); }

    @Test
    void C12_sansSectionDomaine() { verifierErreur("C12", "e08_sans_section_domaine.txt", "Ligne 10 : [DOMAINE] doit être la première section"); }

    @Test
    void C13_niveauInvalide() { verifierErreur("C13", "e09_niveau_invalide.txt", "Ligne 38 : niveau inconnu : VIOLETTE"); }

    @Test
    void C14_fichierVide() { verifierErreur("C14", "e10_fichier_vide.txt", "section [DOMAINE] absente"); }

    @Test
    void C15_fichierIntrouvable() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        Controleur c = controleur("", sortie);
        boolean ok = c.chargerDomaine("donnees/inexistant.txt");
        Journal.obtenu("C15", "chargé = " + ok + " ; message : " + sortie.toString().trim());
        assertFalse(ok);
        assertTrue(sortie.toString().contains("Impossible de lire le fichier"));
    }

    @Test
    void C16_sauvegardeConserveEtat() throws Exception {
        Path tmp = Files.createTempFile("val_neige_copie", ".txt");
        Files.copy(Path.of(D2), tmp, StandardCopyOption.REPLACE_EXISTING);
        DomaineSkiable d = charger(tmp.toString());
        d.changerEtat("P01", false);
        d.changerEtat("R08", false);
        new SauvegardeDomaine().sauvegarder(d, tmp.toString());
        DomaineSkiable relu = charger(tmp.toString());
        int differences = 0;
        for (Troncon t : d.getTroncons()) {
            Troncon u = relu.getTroncon(t.getId());
            if (u == null || u.estOuvert() != t.estOuvert() || u.getCapaciteHoraire() != t.getCapaciteHoraire()) {
                differences++;
            }
        }
        Journal.obtenu("C16", "après rechargement : Le Mur ouvert = " + relu.getTroncon("P01").estOuvert()
                + ", Téléski de la Combe ouvert = " + relu.getTroncon("R08").estOuvert() + ", autres différences : " + differences);
        assertFalse(relu.getTroncon("P01").estOuvert());
        assertFalse(relu.getTroncon("R08").estOuvert());
        assertEquals(0, differences);
        Files.delete(tmp);
    }
}
