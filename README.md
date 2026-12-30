<div align="center">
  <img src="src/resources/accueilanalysecalc.png" alt="AnalyseCalc — Évaluer les tableurs au format ODF" width="514">

  # AnalyseCalc

  **Évaluer les compétences sur tableur et accompagner les apprentissages**

  ![Java](https://img.shields.io/badge/Java-25%20LTS-orange)
  ![Format ODF](https://img.shields.io/badge/Format-ODS-168a43)
  ![Interface](https://img.shields.io/badge/Interface-Swing-356ca5)
  [![Licence GPL v3](https://img.shields.io/badge/Licence-GPL%20v3-blue)](LICENSE)
  <img src="docs/drapeau-fr.png" alt="Drapeau français" width="24" height="16"> **Français**
</div>

[![Télécharger pour Windows](https://img.shields.io/badge/Télécharger%20pour%20Windows-64%20bits-0078D4?style=for-the-badge)](https://github.com/1-pablo-rodriguez/analyseCalc/releases/latest)

[![Documentation](https://img.shields.io/badge/Documentation-Guide%20utilisateur-355F91?style=for-the-badge)](docs/README.md)

AnalyseCalc est un logiciel libre d'évaluation des classeurs au format OpenDocument Spreadsheet (`.ods`), développé par Pablo Rodriguez pour **l'enseignement de l'informatique à l'université**.

Il permet à l'enseignant de construire ses propres critères de correction à partir d'un classeur de référence, de corriger les travaux remis par une promotion et de restituer à chaque étudiant un feedback détaillé. L'évaluation peut porter sur le résultat obtenu, la méthode de calcul, la mise en forme et l'organisation du classeur.

## Documentation

Le [guide complet d'AnalyseCalc](docs/README.md) présente la prise en main, la création d'une évaluation, les codes et groupes de points, la notation manuelle POINTSPLUS, la correction collective, les statistiques et le dépannage.

- [Installer et prendre en main AnalyseCalc](docs/prise-en-main.md)
- [Créer une évaluation](docs/creer-evaluation.md)
- [Utiliser les codes d'évaluation et les groupes de points](docs/codes-evaluation.md)
- [Corriger les classeurs remis et utiliser POINTSPLUS](docs/corriger-classeurs.md)
- [Comprendre la note et le feedback](docs/feedback-et-notation.md)
- [Comprendre les contrôles et les statistiques](docs/controles-et-statistiques.md)
- [Référence technique et dépannage](docs/reference-technique.md)

## Contexte pédagogique

Dans un enseignement sur tableur, deux classeurs qui présentent les mêmes résultats à l'écran peuvent reposer sur des méthodes très différentes. Une valeur saisie manuellement, par exemple, peut être identique au résultat d'une formule attendue. AnalyseCalc permet de différencier ces critères et d'attribuer des points aux compétences effectivement évaluées.

Le logiciel a été conçu pour accompagner les travaux dirigés et les évaluations, notamment en histoire, en géographie, en administration économique et sociale (AES) et en langues étrangères appliquées (LEA) à **l'Université d'Artois**.

<p align="center">
  <img src="docs/Université_Artois.svg" alt="Logo de l'Université d'Artois">
</p>

- **Pour l'enseignant**, définir un barème précis, harmoniser la correction et repérer les difficultés récurrentes dans une promotion.
- **Pour l'étudiant**, comprendre la note obtenue, identifier les erreurs et mesurer sa maîtrise des différentes compétences.

## Fonctionnement

| Étape | Action |
|---|---|
| 1. Préparer | Réaliser le classeur de correction. |
| 2. Définir les critères | Importer le classeur dans AnalyseCalc et choisir les éléments à évaluer dans son arborescence. |
| 3. Construire le barème | Attribuer des points, des tolérances, des repères statistiques et, si nécessaire, des groupes de points. |
| 4. Évaluer | Sélectionner le dossier des classeurs remis par les étudiants et lancer la correction. |
| 5. Restituer | Générer les feedbacks HTML, le fichier CSV des notes et le bilan de l'évaluation. |

Une évaluation est décrite dans un fichier XML. Elle peut être enregistrée dans la base des évaluations, réouverte, modifiée ou dupliquée pour un prochain TD.

### Parcours d'une évaluation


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

## Un feedback individuel et détaillé

Chaque étudiant reçoit un document HTML autonome, consultable dans un navigateur. Les informations sont organisées en sections repliables avec un menu de navigation fixe et des commandes permettant d'adapter la taille du texte.

Le feedback présente notamment les informations suivantes.

- La note finale et le détail des points obtenus par feuille.
- Des barres de réussite associées aux compétences évaluées.
- Le résultat des groupes de points et les cellules en échec.
- La comparaison détaillée des valeurs attendues et des valeurs trouvées.
- La notation manuelle complémentaire et les commentaires de l'enseignant, avec des illustrations si nécessaire.
- Des panneaux d'information sur la distribution des notes, la progression du barème, les vitesses de gain de points et les groupes d'erreurs identiques.

**Exemple de feedback** (données entièrement fictives)

![Exemple de feedback AnalyseCalc avec la note finale et la répartition des points par feuille](docs/feedback-exemple.png)

[Télécharger le feedback HTML de démonstration](docs/feedback-exemple.html) et l'ouvrir dans un navigateur pour découvrir les sections interactives.

## Les éléments évaluables

L'enseignant sélectionne les critères dans l'arborescence du classeur. Il peut notamment évaluer les éléments suivants.

| Domaine | Exemples de critères |
|---|---|
| Structure | Noms des feuilles, organisation des cellules, largeur des colonnes et hauteur des lignes |
| Données | Contenu des cellules, types de valeurs, formats numériques, monétaires et de pourcentage |
| Formules | Fonctions mathématiques et textuelles, références relatives, absolues et mixtes |
| Présentation | Police, taille, couleur, arrière-plan, bordures et alignements |
| Analyse de données | Résultats de tris, de filtres et validations de données |
| Diagrammes | Titres et propriétés des graphiques |

### Définir des critères souples

Les codes d'évaluation inscrits dans le fichier XML permettent de choisir la précision de la comparaison. Le symbole `‽` sépare la valeur attendue du nombre de points attribués.

Par exemple, une formule utilisant la fonction `SUM` peut rapporter dix points.

```xml
Formule="of:=SUM([.B2:.B10])‽10"
```

Le langage de critères permet également d'accepter des variantes de réponse.

| Code | Comparaison |
|---|---|
| `¦` | Présence littérale d'au moins un fragment accepté |
| `≡` | Présence d'un fragment en ignorant la casse, les espaces et les apostrophes |
| `‡` | Présence d'un fragment en ignorant les espaces et les signes dollar |
| `→` | Valeur comprise dans un intervalle |
| `Null` | Absence acceptée d'un attribut |

Une couleur de fond blanche ou l'absence de cet attribut peuvent ainsi être acceptées par un même critère.

```xml
CouleurArrierPlan="Null¦#ffffff‽2"
```

### Les repères statistiques

Un repère permet de regrouper les résultats de plusieurs critères associés à une même compétence, qu'ils soient situés dans des cellules ou des feuilles différentes.

```xml
Formule="of:=AVERAGE([.B2:.B10])‽10-rep:Calcul_Moyenne"
```

L'étudiant peut visualiser son pourcentage de réussite pour chaque repère, et l'enseignant dispose d'un bilan global des compétences de la promotion.

### Les groupes de points

Certaines tâches exigent que plusieurs cellules ou plusieurs propriétés soient correctes ensemble. Le mode « Tout ou rien » attribue les points d'un groupe lorsque l'ensemble de ses critères est réussi.

```xml
<groupePoints nom="Mise en forme de la table"
              plage="A1:A6;A10:A12"
              attribut="Bordures,CouleurArrierPlan"
              mode="tout-ou-rien"/>
```

Ce nœud est placé directement sous la feuille concernée. Les critères correspondants doivent disposer de points. Un groupe peut comporter plusieurs plages de cellules et plusieurs attributs. Les points communs à plusieurs groupes ne sont comptabilisés qu'une seule fois.

## Le calcul de la note

L'enseignant définit le barème et le coefficient de progression de l'évaluation.

**Note automatique = barème × (points gagnés / points totaux)<sup>coefficient</sup>**

- Un coefficient de **1** donne une progression linéaire.
- Un coefficient compris entre **0 et 1** valorise davantage les réussites partielles.
- Un coefficient supérieur à **1** valorise davantage la maîtrise de l'ensemble des critères.

Par exemple, avec 75 % des points et un barème de 20, l'étudiant obtient 15/20 avec un coefficient de 1 et 11,25/20 avec un coefficient de 2.

### Simulateur interactif du coefficient de progression

Le coefficient de progression permet à l'enseignant d'adapter
la transformation des points obtenus en note selon ses
objectifs pédagogiques.

Le simulateur permet de modifier le coefficient de progression,
le pourcentage des points obtenus et le barème de l'évaluation,
puis d'observer immédiatement leur influence sur la note.

<p align="center">
  <a href="https://1-pablo-rodriguez.github.io/analyseCalc/simulateur-progression.html">
    <img src="docs/simulateur-progression.svg"
         alt="Courbes de progression de la note selon différents coefficients"
         width="650">
  </a>
</p>

<p align="center">
  <a href="https://1-pablo-rodriguez.github.io/analyseCalc/simulateur-progression.html">
    <img src="https://img.shields.io/badge/Simulateur-Ouvrir%20le%20simulateur%20interactif-355F91?style=for-the-badge"
         alt="Ouvrir le simulateur interactif">
  </a>
</p>

La simulation porte sur la note automatique, avant
l'application des pénalités et de la notation manuelle
complémentaire POINTSPLUS.

### Associer une notation manuelle

L'enseignant peut combiner la correction automatique et sa propre appréciation, par exemple pour évaluer la pertinence d'une analyse ou d'une production complémentaire.

```xml
<POINTSPLUS evaluer="true" baremePointsPlus="5" image=""/>
```

Pour chaque étudiant, le fichier `prenom_nom_POINTSPLUS.ods` est placé dans le dossier `POINTSPLUS`, au sein du dossier des remises. La feuille `Feuille1` est renseignée dès la ligne 1, sans en-tête, selon cette organisation.

| Colonne A — Élément | Colonne B — Note | Colonne C — Barème |
|---|---:|---:|
| Pertinence de l'analyse | 2 | 3 |
| Qualité de la présentation | 1,5 | 2 |

La note manuelle s'ajoute à la note automatique et son barème s'ajoute au barème automatique. Le détail est intégré au feedback.

## Bilan statistique de l'évaluation

Après la correction des classeurs, AnalyseCalc fournit à l'enseignant et aux étudiants, dans leurs feedbacks, une synthèse des notes (moyenne, médiane, minimum, maximum et nombre de notes de part et d'autre de la moitié du barème), ainsi que les réussites par repère.

Des graphiques permettent également de visualiser la distribution des notes et les points gagnés par seconde à partir des durées d'édition enregistrées dans les classeurs.

![Fenêtre de résultats d'AnalyseCalc avec le bilan des notes et leur histogramme](docs/fenetre_resultat_analysecalc.png)

*Bilan statistique dans AnalyseCalc après l'évaluation de 73 classeurs.*

![Panneau statistique de l'évaluation avec histogramme de la répartition des notes](docs/statistiques-exemple.png)

*Exemple du panneau d'information dans un feedback étudiant (données fictives).*

### Analyse des ressemblances entre remises

AnalyseCalc propose plusieurs contrôles complémentaires, notamment la comparaison des historiques de modifications, lorsque ceux-ci sont disponibles, et le rapprochement de certaines métadonnées des classeurs.

Il peut aussi calculer une empreinte SHA-256 des erreurs relevées sur les critères que l'enseignant choisit de suivre. Les remises présentant une empreinte identique sont regroupées pour faciliter l'examen des erreurs communes. Des statistiques sur les vitesses de gain de points et des règles de pénalisation sont intégrées à la correction.

**Ces indicateurs doivent être interprétés dans leur contexte pédagogique.** Les durées d'édition dépendent des métadonnées enregistrées par le logiciel bureautique. Des ressemblances peuvent également résulter de consignes communes ou d'erreurs fréquentes. Ces informations peuvent orienter l'examen des remises par l'enseignant.

## Gestion des évaluations

![Fenêtre de la base de données des évaluations](docs/fenetre-baseEvaluation.png)

- Base de données des évaluations avec un index XML et un fichier par évaluation.
- Classement par niveau, modification des propriétés et duplication d'une évaluation.
- Gestion de listes d'étudiants et export des notes au format CSV.
- Production de feedbacks individuels, avec possibilité de les regrouper dans une archive ZIP.

## Compatibilité et installation

AnalyseCalc traite les classeurs au format `.ods`, notamment ceux produits avec LibreOffice Calc. Pour utiliser un classeur `.xlsx`, une conversion préalable au format `.ods` est nécessaire. Après conversion, il convient de vérifier que les formules et propriétés utiles à l'évaluation ont été conservées.

### Installer AnalyseCalc sous Windows

**[Télécharger la dernière version de l'installateur Windows 64 bits](https://github.com/1-pablo-rodriguez/analyseCalc/releases/latest)**

1. Télécharger le fichier `Installation_analyseCalc_<version>_x64.exe` correspondant à la dernière version.
2. Ouvrir le fichier et suivre l'assistant d'installation en français.
3. Lancer AnalyseCalc depuis le menu Démarrer.

À partir de la version 3.2.0, l'installateur intègre Java 25 LTS (Eclipse Temurin), les bibliothèques nécessaires et une base d'évaluations vierge pour une nouvelle installation. Il est donc possible d'utiliser AnalyseCalc sans installation préalable de Java.

Les autres versions sont disponibles dans les [Releases GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/releases).

### Récupérer les sources

```bash
git clone https://github.com/1-pablo-rodriguez/analyseCalc.git
```

Le projet est développé en Java 25 LTS avec une interface Swing. Les fichiers de configuration Eclipse et les bibliothèques nécessaires sont inclus dans le dépôt.

### Ouvrir le projet dans Eclipse

1. Installer un JDK 25 LTS et une version d'Eclipse compatible avec Java 25.
2. Dans Eclipse, choisir **File > Import > General > Existing Projects into Workspace**.
3. Sélectionner le répertoire cloné, sans copier le projet dans le workspace.
4. Vérifier que l'environnement d'exécution `JavaSE-25` est associé à un JDK 25.
5. Lancer `src/fenetres/mainApp.java` avec **Run As > Java Application**.

Les sources et ressources sont dans `src/`, les dépendances dans `lib/` et les fichiers compilés dans `bin/`. Le projet utilise UTF-8. Les bibliothèques Zip4j 1.2.7 et MigLayout 3.7.4 sont déjà configurées dans `.classpath`.

### Construire l'installateur Windows

Les scripts sont disponibles dans le [dossier installation](installation/).

Prérequis : Windows x64, Windows PowerShell 5.1 ou compatible, JDK 25, Launch4j 3.50 et Inno Setup 6 (construction validée avec la version 6.2.2).

Télécharger le JRE Temurin 25 Windows x64 au format ZIP et sa somme SHA-256 officielle depuis les [distributions Temurin 25](https://github.com/adoptium/temurin25-binaries/releases). Placer l'archive `OpenJDK25U-jre_x64_windows_hotspot_*.zip` dans `installation/build/cache/` ainsi que le fichier `temurin25.sha256` contenant uniquement les 64 caractères hexadécimaux de la somme officielle. Le cache doit contenir une seule archive Java 25 si aucun chemin explicite n'est fourni.

Depuis la racine du projet, adapter le chemin du JDK à son installation locale :

```powershell
.\installation\Construire-Installation.ps1 -Jdk "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.10002-hotspot" -VersionTest
```

Le script vérifie la somme SHA-256, compile les sources avec `javac --release 25`, assemble le JAR et ses ressources, intègre les bibliothèques et le runtime, puis génère le lanceur Launch4j et l'installateur Inno Setup. Les paramètres `-Launch4j`, `-InnoSetup`, `-RuntimeZip` et `-RuntimeSha256` permettent d'adapter les chemins et le runtime. Les installateurs sont générés dans `installation/Output/`.

Pour une construction définitive, retirer `-VersionTest`. Le numéro de version est lu dans `src/calc/commandes.java`. Le script refuse d'écraser un installateur portant déjà le même nom.

### Données pédagogiques et confidentialité

Les bases d'évaluations, listes d'étudiants, résultats et feedbacks sont des données locales. Les règles du fichier `.gitignore` excluent notamment les dossiers `base/`, `BaseEtdudiant/`, `feedback/` et les fichiers de données à la racine du projet. Vérifier systématiquement les fichiers sélectionnés avant chaque commit : les exclusions Git ne remplacent ni une sauvegarde ni un contrôle de confidentialité.

La migration a été validée par clonage dans un nouvel espace de travail Eclipse, compilation indépendante et installation propre sur le PC Windows de développement. Un test sur une seconde machine sans Java préinstallé reste à effectuer.

## Technologies utilisées

- Java 25 LTS et Swing pour l'application de bureau.
- Zip4j 1.2.7 et MigLayout 3.7.4 pour les bibliothèques externes.
- Eclipse Temurin 25, Launch4j 3.50 et Inno Setup 6 pour la distribution Windows.
- OpenDocument et XML pour l'analyse des classeurs et la définition des évaluations.
- HTML, CSS, SVG et JavaScript pour les feedbacks interactifs.
- SHA-256 pour les empreintes des erreurs.

## Contribution et licence

Les propositions d'amélioration, les retours d'usage et les signalements de problèmes sont les bienvenus dans les [Issues GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/issues).

AnalyseCalc est un logiciel libre distribué sous licence [GNU General Public License v3.0](LICENSE).

Les notices des composants tiers sont disponibles dans [installation/Licences-tierces.txt](installation/Licences-tierces.txt) et [lib/licenses/](lib/licenses/). Les licences du runtime embarqué sont conservées dans `runtime/legal/` et `runtime/NOTICE`.

**Auteur et développeur — Pablo Rodriguez**
