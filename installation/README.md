# Construire l'installateur Windows

Le paquet Windows 64 bits est créé à partir des sources d'AnalyseCalc avec Java 19, le compilateur Eclipse (ECJ), Launch4j 3.50 et Inno Setup 6.

Il faut également disposer de Zip4j 1.2.7, de MigLayout Swing et d'une archive ZIP d'Eclipse Temurin JRE 21 pour Windows x64, ainsi que de la somme SHA-256 de cette archive. Les chemins des outils s'ajustent avec les paramètres du script.

Depuis la racine du projet, exécuter dans PowerShell

```powershell
.\installation\Construire-Installation.ps1 `
    -Zip4j "C:\chemin\zip4j-1.2.7.jar" `
    -MigLayout "C:\chemin\miglayout15-swing.jar" `
    -CompilateurEclipse "C:\chemin\ecj.jar" `
    -RuntimeZip "C:\chemin\OpenJDK21U-jre_x64_windows_hotspot.zip" `
    -RuntimeSha256 "<somme SHA-256 officielle>"
```

Le runtime est disponible sur le [site Eclipse Adoptium](https://adoptium.net/temurin/releases/?version=21&os=windows&arch=x64&package=jre).

Le fichier d'installation est créé dans le dossier `installation/Output`. La version de l'installateur est déterminée à partir de la classe `calc.commandes`.

## Publier une nouvelle version

AnalyseCalc utilise des numéros de version à trois composantes (`MAJEUR.MINEUR.CORRECTIF`). Par exemple, à partir de `3.0.0`, `3.0.1` désigne une version de correction, `3.1.0` une version avec de nouvelles fonctionnalités et `4.0.0` une évolution majeure.

1. Modifier la variable `version` dans [`src/calc/commandes.java`](../src/calc/commandes.java), par exemple `V3.1.0`.
2. Construire l'installateur Windows avec le script ci-dessus et vérifier son fonctionnement.
3. Enregistrer et publier les sources de cette version sur la branche `main` de GitHub.
4. Dans les [Releases GitHub](https://github.com/1-pablo-rodriguez/analyseCalc/releases), créer une nouvelle Release. Choisir le tag `v3.1.0` et le commit correspondant aux sources de cette version.
5. Ajouter les notes de version et le fichier `installation/Output/Installation_analyseCalc_3.1.0_x64.exe` aux fichiers de la Release, puis publier la Release stable.

Au démarrage, AnalyseCalc interroge la dernière Release stable de GitHub et signale une nouvelle version si son numéro est supérieur à celui de la version installée. Les versions préliminaires et les brouillons sont exclus de ce contrôle. Le bouton « Les versions du logiciel », accessible depuis « Version & Documentation », ouvre la page GitHub des Releases.
