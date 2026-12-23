# 1. Prise en main

[Sommaire de la documentation](README.md) · [Créer une évaluation →](creer-evaluation.md)

AnalyseCalc permet de corriger les classeurs OpenDocument Spreadsheet (`.ods`) à partir de critères préparés par l'enseignant.

## Installer le logiciel

1. Télécharger l'installateur dans les [Releases GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/releases/latest).
2. Ouvrir le fichier `Installation_analyseCalc_<version>_x64.exe` téléchargé.
3. Suivre l'assistant d'installation en français.
4. Lancer AnalyseCalc depuis le menu Démarrer. Un raccourci Bureau peut être créé lors de l'installation.

L'installateur contient le runtime Java 21 et les bibliothèques nécessaires. L'installation est effectuée par défaut pour l'utilisateur courant dans le répertoire `%LOCALAPPDATA%\Programs\analyseCalc`.

Lors d'une nouvelle installation, la base de données des évaluations est vide. La base des listes d'étudiants est également créée au besoin par le logiciel.

## Préparer les documents

Pour une première utilisation, réunir les fichiers suivants.

| Document | Rôle |
|---|---|
| Classeur de correction `.ods` | Contient les résultats, formules et mises en forme attendus |
| Fichier d'analyse `.xml` | Décrit les critères, les points et les paramètres de l'évaluation |
| Classeurs remis `.ods` | Contiennent le travail des étudiants |
| Liste des étudiants `.csv` | Facultative, permet le rapprochement des notes avec une liste nominative |
| Classeurs `POINTSPLUS` | Facultatifs, contiennent la notation manuelle complémentaire |

Un fichier XLSX peut être converti au format ODS dans un tableur compatible. Vérifier les formules, les mises en forme, les diagrammes et les métadonnées après conversion. Une conversion peut modifier les informations utilisées pour l'évaluation.

## Les deux modes de travail

La fenêtre d'accueil propose principalement deux fonctions.

 ![Fenêtre d'accueil permettant soit d'évaluer des fichier, soit de créer ou de modifier des fichier d'analyse](fenêtre_acceuil.png).

- **Créer ou modifier un fichier d'analyse** ouvre l'éditeur de critères et de barème.

  ![Fenêtre de création et de modification d'un fichier d'analyse](fenetre-create.png)

  *Fenêtre de préparation d'une évaluation, avec l'arborescence du classeur et les informations du fichier d'analyse.*

- **Évaluer les fichiers des étudiants** ouvre la fenêtre de correction collective.

  ![Fenêtre de correction collective des classeurs des étudiants](fenetre-evaluate.png)

  *Fenêtre d'évaluation des étudiants, avec les options de correction et les informations de l'évaluation chargée.*

**Lors de la première utilisation, le bouton « Évaluer les fichiers des étudiants » est désactivé**, car la base de données des évaluations est vide. La première étape consiste donc à créer une évaluation et à l'enregistrer dans la base.

## Créer une évaluation

1. Préparer un classeur de correction au format `.ods`.
2. Depuis la fenêtre d'accueil, cliquer sur **Générer un nouveau fichier d'analyse** (`Ctrl+N`) et sélectionner le classeur de correction.

   ![Bouton Générer un nouveau fichier d'analyse](Générer_un_fichier_analyse.png)

3. Dans l'arborescence, sélectionner les critères à évaluer, leur attribuer des points et, facultativement, des repères statistiques.

   ![Bouton et fenêtre des attributs pour sélectionner les critères à évaluer](Modifier_un_fichier_analyse.png)

4. Définir les propriétés de l'évaluation, notamment son titre, son barème et son coefficient de progression.

   ![Bouton et fenêtre des propriétés du fichier d'analyse](Propriétés_fichier_analyse.png)

5. Cliquer sur **Enregistrer l'évaluation dans la base des évaluations**, puis saisir le nom de la nouvelle évaluation.

Lorsque cette première évaluation est enregistrée dans la base, revenir à l'accueil d'AnalyseCalc. Le bouton **Évaluer les fichiers des étudiants** devient accessible. Il est alors possible de charger l'évaluation créée et de sélectionner le dossier contenant les classeurs remis.

Le [chapitre Créer une évaluation](creer-evaluation.md) détaille les différentes étapes de préparation et de paramétrage du fichier d'analyse.

Pour limiter les erreurs de préparation, effectuer un premier essai avec une copie fictive ou un classeur de test avant de traiter une promotion complète.

## Gérer la base des évaluations

La commande **Charger une évaluation** donne accès à la base. Elle peut contenir plusieurs années de travaux dirigés et de contrôles.

| Commande | Fonction |
|---|---|
| Base par défaut | Utiliser l'index d'évaluations du logiciel |
| Utiliser une autre base d'évaluation | Charger une autre base XML |
| Créer une évaluation à partir d'un fichier d'analyse | Importer un fichier XML d'évaluation |
| Enregistrer ou renommer l'évaluation chargée en mémoire | Conserver les changements de l'évaluation en cours |
| Renommer ou modifier l'évaluation sélectionnée | Modifier son nom, son niveau, le titre et le nom de fichier d'analyse |
| Dupliquer l'évaluation sélectionnée | Préparer une copie indépendante à partir de la sélection |
| Monter / Descendre | Modifier l'ordre d'affichage dans la base |
| Extraire le fichier d'analyse de l'évaluation sélectionnée | Obtenir un XML utilisable séparément |
| Importer des évaluations depuis une autre base | Récupérer des évaluations existantes |
| Copie de sauvegarde | Créer une sauvegarde de la base |
| Supprimer une évaluation | Retirer son enregistrement de la base |

### Organisation de la base XML

Le format indexé utilise un fichier `indexBaseEvaluation.xml` et un dossier `base` contenant un XML indépendant pour chaque évaluation.

```text
analyseCalc/
├── indexBaseEvaluation.xml
├── base/
│   ├── eval-exemple-1.xml
│   └── eval-exemple-2.xml
└── base_listes_etudiants.xml
```

L'index conserve la liste ordonnée des évaluations et permet de retrouver leurs fichiers. Les anciennes bases XML monolithiques peuvent également être ouvertes par le logiciel.

Dans une base indexée, la suppression d'une évaluation retire l'entrée de l'index et renomme son fichier XML avec un suffixe `DEL` suivi de la date et de l'heure. Il reste possible de récupérer ce fichier manuellement.

Pour conserver une base indexée, sauvegarder ensemble `indexBaseEvaluation.xml` et le dossier `base`. La liste des étudiants est stockée séparément.

## Protection des données de travail

Les fichiers XML de la base, les listes nominatives, les CSV de notes et les feedbacks réels contiennent des informations sur les étudiants. Conserver ces fichiers dans des dossiers de travail appropriés.

Les exemples figurant dans la présente documentation utilisent des données fictives.

[Suivant — Créer une évaluation →](creer-evaluation.md)
