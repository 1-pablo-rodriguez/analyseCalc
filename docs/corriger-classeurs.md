# 4. Corriger les classeurs

[Sommaire](README.md) · [← Codes d'évaluation](codes-evaluation.md) · [Comprendre le feedback →](feedback-et-notation.md)

## Préparer le dossier des remises

AnalyseCalc accepte deux organisations de travail.

**Remises dans des dossiers nominatifs**, par exemple après un téléchargement groupé depuis Moodle.

```text
Remises/
├── Alice Exemple_12345_assignsubmission_file/
│   └── Alice_Exemple_TD.ods
└── Hugo Démonstration_12346_assignsubmission_file/
    └── Hugo_Demonstration_TD.ods
```

**Classeurs directement dans un dossier**, par exemple pour une correction locale.

```text
Remises/
├── alice_exemple.ods
└── hugo_demonstration.ods
```

Dans la fenêtre de correction, vérifier que le mode affiché correspond à l'organisation des fichiers. Les classeurs automatiques doivent être des fichiers ODS.

## Charger l'évaluation et la liste des étudiants

1. Depuis l'accueil, choisir **Évaluer les fichiers des étudiants**.
2. Charger l'évaluation depuis la base ou ouvrir le fichier d'analyse XML.
3. Sélectionner le **Dossier d'analyse** qui contient les remises.
4. Si nécessaire, ouvrir la base des listes d'étudiants et sélectionner la liste correspondante.

La base des listes permet notamment d'ajouter des étudiants à partir d'un fichier CSV, d'ajouter un étudiant individuellement et de choisir la liste chargée en mémoire.

Le rapprochement de la liste nominative utilise notamment les noms des étudiants. Vérifier les noms, prénoms, identifiants et courriels avant l'export.

## Configurer la correction

Les options de la fenêtre permettent de choisir la génération des feedbacks, l'affichage du coefficient de progression, la création du CSV des notes, l'archivage ZIP des feedbacks et la comparaison des fichiers remis.

Les libellés des cases changent selon leur état. Lire le texte affiché pour vérifier que la fonction souhaitée est activée.

La case **Vérifier les correspondances entre les fichiers remis** active la comparaison des historiques de modifications et le rapprochement de métadonnées lorsque les historiques manquent.

Cliquer sur **Évaluer les fichiers**. Le logiciel lit les classeurs, applique les critères et les groupes de points, effectue les contrôles, puis génère le bilan final et les fichiers de restitution.

## Notation manuelle avec POINTSPLUS

POINTSPLUS permet d'intégrer une notation décidée par l'enseignant sur des éléments complémentaires, par exemple l'interprétation d'un résultat, un graphique externe ou la qualité d'une analyse.

### Activer la notation manuelle dans le sujet

Dans l'éditeur de l'évaluation, sélectionner le nœud `classeur`, puis choisir **Ajouter POINTSPLUS…** dans le menu contextuel.

Indiquer le barème manuel, activer l'évaluation et sélectionner éventuellement une image PNG.

```xml
<POINTSPLUS evaluer="true" baremePointsPlus="5" image=""/>
```

Une seule configuration POINTSPLUS active est autorisée. Un double-clic sur ce nœud permet de modifier les paramètres.

### Créer les fichiers de notation

Dans le dossier des remises, créer un sous-dossier nommé `POINTSPLUS`.

```text
Remises/
├── Alice Exemple_12345_assignsubmission_file/
│   └── Alice_Exemple_TD.ods
├── Hugo Démonstration_12346_assignsubmission_file/
│   └── Hugo_Demonstration_TD.ods
└── POINTSPLUS/
    ├── alice_exemple_pointsplus.ods
    └── hugo_demonstration_pointsplus.ods
```

Le nom du classeur de notation suit la convention **`prenom_nom_POINTSPLUS.ods`**. La casse du nom est indifférente. Le logiciel tient également compte de la normalisation des accents et des séparateurs lors du rapprochement des noms.

Les classeurs de notation manuelle ne sont pas inclus parmi les remises automatiques.

### Structure du classeur de notation

Créer une feuille nommée exactement `Feuille1`. Renseigner les trois colonnes dès la première ligne, sans en-tête.

| Cellule A — Élément | Cellule B — Note | Cellule C — Barème |
|---|---:|---:|
| Pertinence de l'analyse | 2 | 3 |
| Justification des résultats | 1,5 | 2 |

Les intitulés commencent en A1. Les notes et barèmes correspondants sont renseignés en B1 et C1, puis à la ligne suivante. La lecture s'arrête à la première cellule vide de la colonne A.

Dans cet exemple, la somme des notes est 3,5 et la somme des barèmes est 5. Chaque note doit être comprise entre zéro et le barème de son élément. Le total de la colonne C doit être exactement égal à `baremePointsPlus`.

### Effet sur la note

Si la note automatique est de 12 sur 15 et la note manuelle de 3,5 sur 5, l'étudiant obtient **15,5 sur 20**.

Les pénalités automatiques s'appliquent à la partie automatique. Le calcul du coefficient de progression et les statistiques de vitesse concernent également cette partie. Le feedback contient une section **Notation manuelle · POINTSPLUS**, accessible par le menu des titres, ainsi qu'une ligne de synthèse dans la section Résultat.

Un fichier manuel absent, ambigu ou invalide entraîne un avertissement et une note manuelle provisoire de zéro sur le barème prévu. Le bilan final permet de retrouver les remises concernées.

Lorsque POINTSPLUS est absent de l'analyse ou désactivé avec `evaluer="false"`, la note repose uniquement sur la partie automatique.

## Retrouver les résultats

| Fichier ou affichage | Contenu |
|---|---|
| Feedbacks HTML | Résultat et critères détaillés de chaque remise |
| `Feedbacks.zip` | Archive groupée si l'option ZIP est activée |
| `DateLong…-Notes.csv` | Export des notes |
| `Verif.xml` | Rapport des correspondances d'historiques lorsque le contrôle est effectué |
| Panneau de messages | Bilan des notes, repères, vitesses de gain, erreurs communes et avertissements |

L'archive ZIP est enregistrée dans le dossier des remises. Si `Feedbacks.zip` existe déjà, un nom disponible, par exemple `Feedbacks(1).zip`, est utilisé. Lorsque ce mode est actif, les feedbacks générés sont écrits directement dans l'archive.

Avec une liste d'étudiants chargée, les étudiants sans remise sont ajoutés au CSV avec une note de zéro. Vérifier le rapprochement des noms et les notes avant l'import dans une plateforme pédagogique.

Enregistrer le CSV et les feedbacks correspondant à une même correction afin de conserver une restitution cohérente.

[Suivant — Comprendre la note et le feedback →](feedback-et-notation.md)
