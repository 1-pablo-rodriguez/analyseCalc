param(
    [string]$Jdk = 'C:\Program Files\Java\jdk-19',
    [string]$Zip4j = (Join-Path $env:USERPROFILE 'eclipse-workspace\zip4j-1.2.7.jar'),
    [string]$MigLayout = '',
    [string]$CompilateurEclipse = (Join-Path $env:USERPROFILE '.p2\pool\plugins\org.eclipse.jdt.core.compiler.batch_3.33.0.v20230218-1114.jar'),
    [string]$Launch4j = 'C:\Program Files (x86)\Launch4j',
    [string]$InnoSetup = 'C:\Program Files (x86)\Inno Setup 6',
    [string]$RuntimeZip = '',
    [string]$RuntimeSha256 = ''
)

$ErrorActionPreference = 'Stop'
$projet = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$build = Join-Path $PSScriptRoot 'build'
$cache = Join-Path $build 'cache'
$classes = Join-Path $build 'classes'
$payload = Join-Path $build 'payload'
$utf8 = New-Object System.Text.UTF8Encoding($false)
New-Item -ItemType Directory -Force -Path $build,$cache | Out-Null

if ([string]::IsNullOrWhiteSpace($RuntimeZip)) {
    $archives = @(Get-ChildItem -LiteralPath $cache -File -Filter 'OpenJDK21U-jre_x64_windows_hotspot_*.zip')
    if ($archives.Count -ne 1) {
        throw 'Indiquez le fichier ZIP Temurin 21 x64 avec -RuntimeZip et sa somme SHA-256 avec -RuntimeSha256.'
    }
    $RuntimeZip = $archives[0].FullName
    $RuntimeSha256 = (Get-Content -LiteralPath (Join-Path $cache 'temurin.sha256') -Raw).Trim()
}
if ($RuntimeSha256 -notmatch '^[a-fA-F0-9]{64}$' -or
    (Get-FileHash -LiteralPath $RuntimeZip -Algorithm SHA256).Hash -ine $RuntimeSha256) {
    throw 'La somme SHA-256 du runtime Java ne correspond pas.'
}

$java = Join-Path $Jdk 'bin\java.exe'
$jar = Join-Path $Jdk 'bin\jar.exe'
if ([string]::IsNullOrWhiteSpace($MigLayout)) { $MigLayout = Join-Path $projet 'miglayout15-swing.jar' }
$l4j = Join-Path $Launch4j 'launch4jc.exe'
$iscc = Join-Path $InnoSetup 'ISCC.exe'
foreach ($fichier in @($java,$jar,$Zip4j,$migLayout,$CompilateurEclipse,$l4j,$iscc)) {
    if (-not (Test-Path -LiteralPath $fichier -PathType Leaf)) { throw "Fichier introuvable : $fichier" }
}

$commandes = Get-Content -LiteralPath (Join-Path $projet 'src\calc\commandes.java') -Raw
if ($commandes -notmatch 'public\s+static\s+String\s+version\s*=\s*"V?(\d+\.\d+\.\d+)"') {
    throw "Impossible de déterminer la version d’analyseCalc."
}
$version = $Matches[1]

# Les seuls dossiers effacés sont les répertoires de compilation générés par ce script.
$racineBuild = (Resolve-Path -LiteralPath $build).Path
foreach ($dossier in @($classes,$payload)) {
    if (Test-Path -LiteralPath $dossier) {
        $cible = (Resolve-Path -LiteralPath $dossier).Path
        $attendue = Join-Path $racineBuild (Split-Path -Leaf $dossier)
        if ($cible -ne $attendue -or (Get-Item -LiteralPath $cible).Attributes.HasFlag([IO.FileAttributes]::ReparsePoint)) {
            throw "Dossier de compilation inattendu : $cible"
        }
        Remove-Item -LiteralPath $cible -Recurse -Force
    }
    New-Item -ItemType Directory -Path $dossier | Out-Null
}

Write-Host "Compilation d’analyseCalc $version"
$sources = @(Get-ChildItem -LiteralPath (Join-Path $projet 'src') -Recurse -File -Filter '*.java')
$listeSources = Join-Path $build 'sources.txt'
$argumentsSources = $sources | ForEach-Object { '"' + $_.FullName.Replace('\','/') + '"' }
[IO.File]::WriteAllLines($listeSources,[string[]]$argumentsSources,$utf8)

& $java -jar $CompilateurEclipse -19 -encoding UTF-8 -nowarn -d $classes -classpath "$Zip4j;$migLayout" "@$listeSources"
if ($LASTEXITCODE -ne 0) { throw 'Échec de la compilation Java.' }

Copy-Item -LiteralPath (Join-Path $projet 'src\resources') -Destination $classes -Recurse
Copy-Item -LiteralPath (Join-Path $projet 'images\accueilanalyseCalcl.svg') -Destination $classes
Copy-Item -LiteralPath (Join-Path $projet 'src\resources\evaluate.png') -Destination $classes
Copy-Item -LiteralPath (Join-Path $projet 'src\resources\licence.txt') -Destination $classes
New-Item -ItemType Directory -Path (Join-Path $payload 'lib') | Out-Null
Copy-Item -LiteralPath $Zip4j -Destination (Join-Path $payload 'lib\zip4j-1.2.7.jar')
Copy-Item -LiteralPath $migLayout -Destination (Join-Path $payload 'lib\miglayout15-swing.jar')
Copy-Item -LiteralPath (Join-Path $projet 'src\resources\licence.txt') -Destination $payload
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Licences-tierces.txt') -Destination $payload

$manifest = Join-Path $build 'MANIFEST.MF'
[IO.File]::WriteAllText($manifest,"Manifest-Version: 1.0`r`nMain-Class: fenetres.mainApp`r`nClass-Path: lib/zip4j-1.2.7.jar lib/miglayout15-swing.jar`r`n`r`n",$utf8)
& $jar cfm (Join-Path $payload 'analyseCalc.jar') $manifest -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'Échec de la création du fichier JAR.' }

# Création d’une icône Windows à partir de l’icône PNG existante de l’application.
$png = [IO.File]::ReadAllBytes((Join-Path $projet 'src\resources\evalcalc.png'))
$largeur = $png[19]
$hauteur = $png[23]
$icon = Join-Path $payload 'analyseCalc.ico'
$writer = [IO.BinaryWriter]::new([IO.File]::Create($icon))
try {
    $writer.Write([uint16]0)
    $writer.Write([uint16]1)
    $writer.Write([uint16]1)
    $writer.Write([byte]$largeur)
    $writer.Write([byte]$hauteur)
    $writer.Write([byte]0)
    $writer.Write([byte]0)
    $writer.Write([uint16]1)
    $writer.Write([uint16]32)
    $writer.Write([uint32]$png.Length)
    $writer.Write([uint32]22)
    $writer.Write([byte[]]$png)
} finally {
    $writer.Dispose()
}

Write-Host 'Préparation du runtime Temurin 21'
$extraction = Join-Path $payload 'extraction'
Expand-Archive -LiteralPath $RuntimeZip -DestinationPath $extraction
$runtimes = @(Get-ChildItem -LiteralPath $extraction -Directory)
if ($runtimes.Count -ne 1 -or -not (Test-Path -LiteralPath (Join-Path $runtimes[0].FullName 'bin\javaw.exe'))) {
    throw 'Archive Java inattendue.'
}
Move-Item -LiteralPath $runtimes[0].FullName -Destination (Join-Path $payload 'runtime')
Remove-Item -LiteralPath $extraction

# Une base vierge est fournie uniquement pour les nouvelles installations.
[IO.File]::WriteAllText((Join-Path $payload 'indexBaseEvaluation.xml'),'<indexBaseEvaluation version="1"></indexBaseEvaluation>',$utf8)

Write-Host 'Création du lanceur Windows'
$configuration = Join-Path $payload 'launch4j.xml'
[IO.File]::WriteAllText($configuration,@"
<launch4jConfig>
  <headerType>gui</headerType>
  <jar>analyseCalc.jar</jar>
  <dontWrapJar>true</dontWrapJar>
  <outfile>analyseCalc.exe</outfile>
  <errTitle>analyseCalc</errTitle>
  <chdir>.</chdir>
  <icon>analyseCalc.ico</icon>
  <jre>
    <path>runtime</path>
    <requires64Bit>true</requires64Bit>
    <minVersion>19</minVersion>
  </jre>
</launch4jConfig>
"@,$utf8)
& $l4j $configuration
if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath (Join-Path $payload 'analyseCalc.exe'))) {
    throw 'Échec de la création du lanceur Windows.'
}
Remove-Item -LiteralPath $configuration

Write-Host "Compilation de l’installateur Inno Setup"
& $iscc "/DMyAppVersion=$version" "/DPayloadDir=$payload" (Join-Path $PSScriptRoot 'AnalyseCalc.iss')
if ($LASTEXITCODE -ne 0) { throw "Échec de la création de l’installateur." }
Get-Item -LiteralPath (Join-Path $PSScriptRoot "Output\Installation_analyseCalc_${version}_x64.exe")
