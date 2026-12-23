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
