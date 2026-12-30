# Construire l'installateur Windows

Le paquet Windows 64 bits est créé à partir des sources d'AnalyseCalc avec Java 25 LTS, le compilateur Javac, Launch4j 3.50 et Inno Setup 6.

L'installateur intègre un runtime Eclipse Temurin 25 LTS pour Windows x64. L'utilisateur final n'a donc pas besoin d'installer Java séparément.

## Prérequis

Les outils suivants sont nécessaires sur la machine de développement :

- JDK Eclipse Temurin 25 LTS.
- Windows PowerShell 5.1 ou PowerShell 7.
- Launch4j 3.50.
- Inno Setup 6.
- Une archive ZIP d'Eclipse Temurin JRE 25 pour Windows x64.
- La somme SHA-256 officielle de cette archive.

Les bibliothèques Java nécessaires sont directement intégrées au dépôt Git dans le dossier `lib/` :

- Zip4j 1.2.7.
- MigLayout Swing 3.7.4.

Il n'est donc plus nécessaire de télécharger séparément ces deux bibliothèques.

## Préparer le runtime Java

Le runtime est disponible sur le [site Eclipse Adoptium](https://adoptium.net/temurin/releases/?version=25&os=windows&arch=x64&package=jre).

Télécharger l'archive ZIP du JRE pour Windows x64 avec la machine virtuelle HotSpot, ainsi que sa somme SHA-256 officielle.

Placer l'archive dans le dossier `installation/build/cache/`.

Enregistrer la somme SHA-256 officielle, sous la forme de 64 caractères hexadécimaux, dans le fichier `installation/build/cache/temurin25.sha256`.

Le dossier de cache doit contenir une seule archive correspondant au motif `OpenJDK25U-jre_x64_windows_hotspot_*.zip` pour permettre sa sélection automatique.

Le script vérifie l'intégrité de l'archive avant son utilisation.

## Construire l'installateur

Depuis la racine du projet, exécuter dans PowerShell :

```powershell
.\installation\Construire-Installation.ps1
```

Lorsque les outils sont installés dans des répertoires différents de ceux définis par défaut dans le script, leurs chemins peuvent être précisés explicitement :

```powershell
.\installation\Construire-Installation.ps1 `
    -Jdk "C:\chemin\vers\jdk-25" `
    -Launch4j "C:\Program Files (x86)\Launch4j" `
    -InnoSetup "C:\Program Files (x86)\Inno Setup 6" `
    -RuntimeZip "C:\chemin\OpenJDK25U-jre_x64_windows_hotspot.zip" `
    -RuntimeSha256 "<somme SHA-256 officielle>"
```

Les paramètres facultatifs `-Zip4j` et `-MigLayout` permettent également de spécifier d'autres emplacements pour les bibliothèques.

## Construire un installateur expérimental

Pour tester une modification sans remplacer un installateur définitif, utiliser le paramètre `-VersionTest` :

```powershell
.\installation\Construire-Installation.ps1 -VersionTest
```

Le nom de l'installateur expérimental comporte la mention `TEST_Java25` ainsi qu'un horodatage.

## Étapes automatisées de construction

Le script PowerShell réalise les opérations suivantes :

1. Vérification des outils et des bibliothèques.
2. Vérification SHA-256 de l'archive du runtime Java.
3. Nettoyage des répertoires de compilation générés.
4. Compilation des sources avec Javac et l'option `--release 25`.
5. Intégration des ressources graphiques et des autres ressources de l'application.
6. Construction du fichier JAR exécutable.
7. Intégration et vérification du runtime Eclipse Temurin 25 x64.
8. Création du lanceur Windows avec Launch4j.
9. Construction de l'installateur avec Inno Setup.

Le script interrompt la construction lorsqu'une erreur est détectée.

## Fichiers générés

Le fichier d'installation est créé dans le dossier `installation/Output/`.

La version de l'installateur est déterminée automatiquement à partir de la variable `version` de la classe `calc.commandes`.

Pour la version 3.2.0, le fichier définitif est nommé :

`Installation_analyseCalc_3.2.0_x64.exe`

Le script refuse d'écraser un installateur portant déjà le même nom.

Les dossiers `installation/build/` et `installation/Output/` sont exclus du suivi Git.

## Encodage des fichiers

Les sources Java et les ressources textuelles du projet utilisent l'encodage UTF-8.

Le script `Construire-Installation.ps1` utilise spécifiquement UTF-8 avec BOM afin de garantir la lecture correcte des caractères accentués par Windows PowerShell 5.1.

## Licences des composants tiers

Les licences des bibliothèques Java sont disponibles dans le dossier [lib/licenses](../lib/licenses/).

Le fichier [Licences-tierces.txt](Licences-tierces.txt) rassemble les informations relatives aux composants tiers utilisés pour la distribution d'AnalyseCalc.

Les licences et notices originales du runtime Eclipse Temurin sont conservées dans les emplacements `runtime/legal/` et `runtime/NOTICE` de l'application installée.

La distribution publique doit également respecter les obligations de mise à disposition du code source correspondant au runtime Java redistribué.

## Publier une nouvelle version

AnalyseCalc utilise des numéros de version à trois composantes (`MAJEUR.MINEUR.CORRECTIF`).

Par exemple :

- `3.2.1` désigne une version corrective.
- `3.3.0` désigne une évolution fonctionnelle ou technique significative.
- `4.0.0` désigne une évolution majeure.

Procédure de publication :

1. Modifier la variable `version` dans [`src/calc/commandes.java`](../src/calc/commandes.java), par exemple `V3.2.0`.
2. Actualiser la documentation et les informations relatives aux composants redistribués.
3. Vérifier la compilation et le fonctionnement de l'application.
4. Construire et tester un installateur expérimental si nécessaire.
5. Enregistrer et publier les sources de cette version sur la branche `main` de GitHub.
6. Construire l'installateur définitif et vérifier son fonctionnement.
7. Dans les [Releases GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/releases), créer une nouvelle Release. Choisir le tag `v3.2.0` et le commit correspondant aux sources de cette version.
8. Ajouter les notes de version, l'installateur définitif et les éléments nécessaires à la redistribution des composants tiers, puis publier la Release stable.

Au démarrage, AnalyseCalc interroge la dernière Release stable de GitHub et signale une nouvelle version si son numéro est supérieur à celui de la version installée.

Les versions préliminaires et les brouillons sont exclus de ce contrôle.

Le bouton « Les versions du logiciel », accessible depuis « Version & Documentation », ouvre la page GitHub des Releases.