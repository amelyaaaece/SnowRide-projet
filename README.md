# SnowRide — gestion d'un domaine skiable

Projet Théorie des graphes & POO Java — ING2 ECE Paris 2026-2027, groupe de TD 3
Roxane CARCOPINO, Rose AMALADASSE, Amélya SANOGO

Programme console qui modélise un domaine skiable par un graphe orienté valué (lieux = sommets, pistes et remontées = arcs) :
itinéraires (Dijkstra), parcours de glisse (retour arrière), accessibilité après une fermeture (parcours en largeur),
saturation des remontées et simulation d'améliorations (Ford-Fulkerson / Edmonds-Karp).

## Prérequis

Java 17 ou plus récent (JDK). Maven seulement si vous voulez lancer les tests en ligne de commande.

## Compiler et lancer

Depuis ce dossier (SnowRide/) :

| Système | Compiler | Lancer |
|---|---|---|
| Linux / macOS | `./compiler.sh` | `./lancer.sh` |
| Windows | `compiler.bat` | `lancer.bat` |

Équivalent à la main :

```
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin snowride.Main donnees
```

L'argument `donnees` est le dossier où le programme cherche les domaines (*.txt) et le fichier `comptes.txt`.

Sous Windows, si les accents s'affichent mal dans la console : `chcp 65001` avant de lancer.

## Utilisation

1. Menu principal → 1 « Choisir un domaine » (mini.txt, val_neige.txt ou trois_combes.txt).
2. Menu 2 « Espace usager » : consulter le domaine, voir ce qui est ouvert, itinéraire, parcours de glisse, service le plus proche, modifier ses critères (niveau maximum, critère, types de piste à éviter, multicritère).
3. Menu 3 « Espace gestionnaire » (connexion, 3 essais) : ouvrir / fermer une piste, une remontée ou un service, analyser l'accessibilité, **F15** analyser la saturation, **F16** simuler une amélioration, sauvegarder.

Comptes de test (fichier `donnees/comptes.txt`) :

| Identifiant | Mot de passe |
|---|---|
| admin | neige2026 |
| pisteur | secours74 |

## Tests (JUnit 5)

79 tests dans `test/snowride/` (U, C, A, I, F, E, L — voir le rapport, partie 6).

- Avec Maven : `mvn test` (télécharge JUnit 5.10.2 ; les tests doivent être lancés depuis la racine du projet car ils lisent `donnees/`).
- Avec IntelliJ : marquer `src` comme Sources Root et `test` comme Test Sources Root, ajouter la bibliothèque JUnit 5 (Alt+Entrée sur un `@Test`), puis clic droit sur `test` → Run 'All Tests'. Répertoire de travail = racine du projet.

Résultat attendu : 76 réussis, 3 échecs connus et expliqués dans le rapport (U06, F06, L05).
Les tests fonctionnels écrivent la sortie console complète dans `sorties_tests/`.

## Structure

```
src/snowride/
  Main.java
  modele/              DomaineSkiable, Lieu, Troncon, Piste, Remontee, Service, CriteresRecherche,
                       Utilisateur, Usager, Gestionnaire, énumérations
  modele/resultats/    Itineraire, ParcoursGlisse, BilanAccessibilite, BilanSaturation
  algorithmes/         Dijkstra, Valuation (+ 4 implémentations), ParcoursLargeur,
                       RechercheParcoursGlisse, FlotMaximum, SimulationAmelioration
  donnees/             ChargeurDomaine, SauvegardeDomaine, GestionComptes, FormatFichierException
  controleur/          Controleur
  vue/                 Vue, VueConsole, FinDesSaisiesException
test/snowride/         classes de tests JUnit 5
donnees/               mini.txt (D1), val_neige.txt (D2), trois_combes.txt (D4, fictif),
                       comptes.txt, erreurs/e01..e10 (D3)
docs/javadoc/          documentation (ouvrir index.html)
sorties_tests/         sorties console enregistrées par les tests
```

## Format d'un fichier de domaine

Sections `[DOMAINE]`, `[LIEUX]`, `[PISTES]`, `[REMONTEES]`, `[SERVICES]` ; séparateur `;` ; lignes `#` = commentaires.
Voir `donnees/mini.txt` pour un exemple commenté. Toute erreur est signalée avec son numéro de ligne et le domaine est refusé.
