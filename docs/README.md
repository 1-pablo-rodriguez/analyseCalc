<div align="center">
  <img src="../src/resources/accueilanalysecalc.png" alt="AnalyseCalc" width="360">
</div>

# Documentation d'AnalyseCalc

Guide utilisateur pour la version 3.1.0, destiné aux enseignants qui préparent et corrigent des travaux sur tableur ainsi qu'aux étudiants qui consultent leurs résultats.

[Télécharger AnalyseCalc pour Windows 64 bits](https://github.com/1-pablo-rodriguez/analyseCalc/releases/latest) · [Accueil du projet](../README.md)

## Sommaire

| Chapitre | Contenu |
|---|---|
| [1. Prise en main](prise-en-main.md) | Installation, organisation des fichiers, première évaluation et base de données |
| [2. Créer une évaluation](creer-evaluation.md) | Importer la correction, utiliser l'arborescence, définir les critères et personnaliser le feedback |
| [3. Codes d'évaluation et groupes de points](codes-evaluation.md) | Syntaxe XML, tolérances, repères statistiques, groupes tout ou rien |
| [4. Corriger les classeurs](corriger-classeurs.md) | Préparation des remises, listes d'étudiants, notation manuelle POINTSPLUS et export des résultats |
| [5. Comprendre la note et le feedback](feedback-et-notation.md) | Calcul du barème, coefficient de progression, points par feuille et panneaux d'information |
| [6. Contrôles et statistiques](controles-et-statistiques.md) | Historique, métadonnées, vitesse de gain et empreintes d'erreurs |
| [7. Référence technique et dépannage](reference-technique.md) | Structure du XML, paramètres, organisation du code et résolution des problèmes courants |

## Parcours d'une évaluation

```mermaid
flowchart TD
    subgraph P["1. Préparation de l'évaluation"]
        A["Classeur de correction ODS"] --> B["Génération du fichier d'analyse XML"]
        B --> C["Sélection des critères et attribution des points"]
        C --> Z[("Base de données des évaluations")]
    end

    subgraph E["2. Préparation de la liste des étudiants"]
        H["Fichier CSV des étudiants"] --> N[("Base de données des listes d'étudiants")]
    end

    subgraph Q["3. Correction et notation"]
        D["Évaluation automatique des classeurs ODS"]
        F["Notation manuelle POINTSPLUS facultative"]
        D --> G["Calcul de la note finale"]
        F --> G
    end

    Z --> D
    N --> D
    C --> D

    subgraph R["4. Résultats de l'évaluation"]
        G --> K["Feedbacks HTML dans une archive ZIP"]
        G --> I["Fichier CSV des notes"]
        G --> J["Bilan statistique dans AnalyseCalc"]
    end

    K --> L["Importation dans Moodle"]
    I --> L

    style P fill:#e3edf9,stroke:#5483b3
    style E fill:#eae2f5,stroke:#9575b5
    style Q fill:#e3f3e5,stroke:#59a36b
    style R fill:#fff0d6,stroke:#d69b3c
    style L fill:#f9d9ba,stroke:#e07b22
```

Le fichier d'analyse définit ce qui est évalué et le nombre de points attribué à chaque critère. Il peut être réutilisé d'une année à l'autre ou adapté à un autre exercice. Le classeur de correction sert à construire ce fichier, puis les classeurs rendus par les étudiants sont comparés aux critères définis.

## Exemple de feedback

![Résultat fictif avec points par feuille et notation manuelle](feedback-exemple.png)

[Ouvrir la fiche de démonstration HTML](feedback-exemple.html). Le fichier peut être téléchargé et consulté dans un navigateur. Les données de cet exemple sont fictives.

Pour une question sur le logiciel, utiliser les [Issues GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/issues).

**Auteur — Pablo Rodriguez**
