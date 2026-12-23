# 2. Créer une évaluation

[Sommaire](README.md) · [← Prise en main](prise-en-main.md) · [Codes d'évaluation →](codes-evaluation.md)

## Générer l'analyse

1. Réaliser et enregistrer le classeur de correction au format ODS.
2. Depuis l'accueil d'AnalyseCalc, ouvrir **Créer ou modifier un fichier d'analyse**.
3. Utiliser **Générer un nouveau fichier d'analyse** (Ctrl+N) et choisir le classeur de correction.
4. Attendre la lecture du classeur. Son contenu et ses propriétés apparaissent dans une arborescence.

Si un fichier XML a déjà été préparé, utiliser **Ouvrir un fichier d'analyse** (Ctrl+O) ou charger une évaluation depuis la base.

## Comprendre l'arborescence

L'arborescence permet de parcourir les éléments du classeur et leurs propriétés.

| Nœud XML | Contenu |
|---|---|
| `classeur` | Propriétés de l'exercice et ensemble des feuilles |
| `feuille` | Une feuille du classeur et ses éléments |
| `colonne` | Informations liées à une colonne, dont la largeur |
| `ligne` / `propertiesRow` | Référence et propriétés d'une ligne |
| `cellule` / `propertiesCell` | Référence, contenu, formule et mise en forme d'une cellule |
| `validation` | Propriétés de validation des données |
| `graphic` | Diagramme et ses propriétés |
| `formatsConditionnels` | Format conditionnel |
| `communication`, `commentaire` | Texte et éventuellement illustration du feedback |
| `groupePoints` | Groupe de critères évalués ensemble |
| `POINTSPLUS` | Notation manuelle complémentaire |

### Sélectionner les critères

Sélectionner un nœud de l'arbre et ouvrir la fenêtre des attributs par le menu contextuel ou le bouton correspondant dans la barre d'outils.

Pour chaque attribut, la fenêtre propose la valeur attendue, l'activation du critère, le nombre de points et un éventuel repère statistique.

**Exemple pour la cellule B2**

| Attribut | Valeur | Évaluer | Points | Repère |
|---|---|---|---:|---|
| `contenuCell` | Produit | Oui | 1 | Libellés |
| `Bordures` | 0.5pt solid #000000 | Oui | 2 | MiseEnForme |
| `Police` | Arial | Selon les consignes | 0 | |

Le nombre de points peut être plus important pour une compétence prioritaire. Il faut également activer les nœuds concernés, notamment les feuilles, lignes et cellules évaluées.

Utiliser **Vérifier les codes d'évaluation**, puis **Valider les modifications** dans la fenêtre des attributs. Les informations sont enregistrées dans le XML en utilisant le symbole `‽` décrit dans le [chapitre des codes d'évaluation](codes-evaluation.md).

Les commandes de l'arbre permettent de régler l'activation d'un nœud ou d'une branche et d'ajouter ou supprimer des attributs. Le bouton **Points par feuille et par cellule** permet de vérifier les points prévus.

## Propriétés du fichier d'analyse

Ouvrir les propriétés de l'analyse pour renseigner les paramètres pédagogiques.

| Propriété | Utilisation |
|---|---|
| Titre de l'exercice | Titre diffusé dans le feedback HTML |
| Auteur | Auteur déclaré de l'exercice |
| Lien URL de l'aide et du sujet | Informations associées à l'exercice |
| Commentaire sur l'exercice | Consignes ou informations complémentaires |
| Barème | Note maximale de la partie automatique, 20 par défaut |
| Coefficient de progression | Exposant du calcul de la note, 1 par défaut |
| Durée minimale d'édition (en secondes) | Paramètre de calcul de la borne haute des vitesses de gain |
| Durée minimale prioritaire | Utiliser exclusivement la borne liée à la durée minimale lorsque celle-ci est positive |
| Durée de l'évaluation (min) | Durée prévue pour la réalisation du travail |
| Prendre en compte la durée de l'évaluation | Activer l'ajustement du coefficient lorsque la durée enregistrée dépasse la durée prévue |
| Date et heure du début du contrôle | Limite inférieure des dates présentes dans l'historique |
| Contrôle des dates de modifications | Activer ou désactiver la vérification des dates |

La fenêtre propose également des paramètres de contrôle relatifs au classeur transmis et au suivi des modifications. Les règles effectivement appliquées lors de la notation sont détaillées dans [Contrôles et statistiques](controles-et-statistiques.md).

Valider les propriétés afin qu'elles soient enregistrées dans l'analyse.

## Personnaliser les feedbacks

### Titres

Sélectionner un nœud de l'arborescence et utiliser les commandes Titre 1, Titre 2 ou Titre 3. Les titres sont repris dans le menu fixe du feedback.

- Un **Titre 1** délimite une section principale repliable.
- Un **Titre 2** structure une sous-partie.
- Un **Titre 3** introduit un élément de détail.

Par exemple, utiliser un Titre 1 pour chaque feuille, un Titre 2 pour les formules et un Titre 3 pour une plage précise.

### Commentaires et communications

Un double-clic sur un nœud commentaire ouvre une fenêtre de saisie. Le texte peut être modifié ou effacé. Un texte non vide apparaît dans le feedback.

Le nœud `communication` permet également de choisir une image PNG et de régler les attributs `evaluer` et `affichageimage`. L'image est intégrée directement dans le fichier HTML si son affichage est activé et que le fichier est lisible. Le texte apparaît sous l'image.

L'attribut `saut="true"` permet d'insérer une séparation dans la présentation du feedback et de reprendre le tableau après celle-ci.

## Recherche des feuilles et des diagrammes

Pour retrouver une feuille, le logiciel normalise son nom en supprimant les accents et les espaces aux extrémités, puis en ignorant la casse. Une recherche complémentaire tolère l'ajout ou le retrait d'un `s` final lorsque cela ne crée pas de conflit avec une autre feuille attendue.

Les diagrammes sont recherchés en priorité par leur titre. La normalisation du titre retire les caractères non alphanumériques, les accents et les différences de casse. Si nécessaire, le logiciel poursuit la recherche par nom d'objet ou type de diagramme.

## Raccourcis clavier

Dans l'éditeur, les raccourcis suivants facilitent le travail sur l'arborescence.

| Raccourci | Action |
|---|---|
| Ctrl+N | Générer un nouveau fichier d'analyse |
| Ctrl+O | Ouvrir un fichier d'analyse |
| Ctrl+S | Enregistrer selon la fenêtre active |
| Ctrl+1 | Saisir ou modifier le Titre 1 |
| Ctrl+2 | Saisir ou modifier le Titre 2 |
| Ctrl+3 | Saisir ou modifier le Titre 3 |
| Alt+↑ / Alt+↓ | Monter ou descendre le nœud sélectionné |
| Suppr | Supprimer le nœud sélectionné lorsque l'arbre a le focus |
| Ctrl+C / Ctrl+V | Copier / coller les éléments pris en charge |
| Maj+F10 | Ouvrir le menu contextuel |

## Enregistrer

Enregistrer le fichier XML ou l'évaluation dans la base. Lorsqu'une évaluation a été chargée depuis la base, l'enregistrement de l'évaluation met à jour son fichier associé. La duplication est utile avant d'adapter la correction à un nouvel exercice.

[Suivant — Codes d'évaluation et groupes de points →](codes-evaluation.md)
