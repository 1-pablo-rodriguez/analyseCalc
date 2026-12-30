<div align="center">
  <img src="../src/resources/accueilanalysecalc.png" alt="AnalyseCalc" width="360">
</div>

# Documentation d'AnalyseCalc

Guide utilisateur pour la version 3.2.0, destiné aux enseignants qui préparent et corrigent des travaux sur tableur ainsi qu'aux étudiants qui consultent leurs résultats.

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
        A@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/ods.svg", label: "Classeur de correction ODS", pos: "b", h: 60, constraint: "on" }
        B["Génération du fichier d'analyse XML"]
        X@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/xml.svg", label: "Fichier d'analyse XML", pos: "b", h: 60, constraint: "on" }
        C["Sélection des critères et attribution des points"]
        Z[("Base de données des évaluations")]

        A --> B
        B --> X
        X --> C
        C --> Z
    end

    subgraph E["2. Préparation de la liste des étudiants"]
        H@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/csv.svg", label: "Fichier CSV des étudiants", pos: "b", h: 60, constraint: "on" }
        N[("Base de données des listes d'étudiants")]

        H --> N
    end

    subgraph Q["3. Correction et notation"]
        D["Évaluation automatique des classeurs ODS"]
        F["Notation manuelle POINTSPLUS facultative"]
        G["Calcul de la note finale"]

        D --> G
        F -.-> G
    end

T@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/moodle.svg", label: "Téléchargement des travaux depuis Moodle", pos: "b", h: 60, constraint: "on" }

    M@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/dossier.svg", label: "Dossier contenant les classeurs des étudiants", pos: "b", h: 60, constraint: "on" }

    Z --> D
    N -.-> D
    T -.-> M
    M --> D
    C -.-> D

    subgraph R["4. Résultats de l'évaluation"]
        K@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/zip.svg", label: "Feedbacks HTML dans une archive ZIP", pos: "b", h: 60, constraint: "on" }
        I@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/csv.svg", label: "Fichier CSV des notes", pos: "b", h: 60, constraint: "on" }
        J["Bilan statistique dans AnalyseCalc"]

        G -.-> K
        G --> I
        G --> J
    end

    L@{ img: "https://raw.githubusercontent.com/1-pablo-rodriguez/analyseCalc/main/docs/moodle.svg", label: "Importation dans Moodle", pos: "b", h: 60, constraint: "on" }

    K -.-> L
    I -.-> L

    %% Couleurs des différentes phases
    style P fill:#233e63,stroke:#80a9de,color:#ffffff,stroke-width:2px
    style E fill:#49355f,stroke:#b79cdb,color:#ffffff,stroke-width:2px
    style Q fill:#254c3c,stroke:#80bb94,color:#ffffff,stroke-width:2px
    style R fill:#60431f,stroke:#e0b56c,color:#ffffff,stroke-width:2px

    %% Mise en évidence de Moodle
    style L fill:#7c3c1b,stroke:#f1a66e,color:#ffffff,stroke-width:2px

    %% Mise en évidence de la génération du fichier XML
    style B fill:#ffd166,stroke:#e69500,color:#302000,stroke-width:3px,font-weight:bold
```

Les flèches en pointillé indiquent les commandes facultatives.

Le fichier d'analyse définit ce qui est évalué et le nombre de points attribué à chaque critère. Il peut être réutilisé d'une année à l'autre ou adapté à un autre exercice. Le classeur de correction sert à construire ce fichier, puis les classeurs rendus par les étudiants sont comparés aux critères définis.

Le fichier d'analyse permet également de personnaliser le feedback grâce aux nœuds de communication, qui peuvent contenir des explications, des illustrations et des captures d'écran. Des titres peuvent être associés aux différentes parties de l'évaluation (feuilles, lignes, cellules, etc.) afin de structurer les résultats présentés à l'étudiant.

Il contient aussi les propriétés de sécurité et de contrôle des classeurs remis, notamment la présence du suivi des modifications, l'auteur initial du fichier, la date de création, la date minimale des modifications et la durée minimale d'édition. L'enseignant configure ces contrôles selon les conditions de l'évaluation.

## Exemple de feedback

![Résultat fictif avec points par feuille et notation manuelle](feedback-exemple.png)

[Ouvrir la fiche de démonstration HTML](feedback-exemple.html). Le fichier peut être téléchargé et consulté dans un navigateur. Les données de cet exemple sont fictives.

Pour une question sur le logiciel, utiliser les [Issues GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/issues).

**Auteur — Pablo Rodriguez**
