#ifndef MyAppVersion
  #define MyAppVersion "3.0.0"
#endif
#ifndef PayloadDir
  #define PayloadDir "build\payload"
#endif

#define MyAppName "analyseCalc"
#define MyAppPublisher "Pablo Rodriguez"
#define MyAppURL "https://github.com/1-pablo-rodriguez/analyseCalc"

[Setup]
AppId={{49C47297-398B-46FA-B0E2-DA82C021478C}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
AppPublisherURL={#MyAppURL}
AppSupportURL={#MyAppURL}/issues
AppUpdatesURL={#MyAppURL}
DefaultDirName={localappdata}\Programs\analyseCalc
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
ArchitecturesAllowed=x64
ArchitecturesInstallIn64BitMode=x64
UninstallDisplayIcon={app}\analyseCalc.exe
SetupIconFile={#PayloadDir}\analyseCalc.ico
LicenseFile={#PayloadDir}\licence.txt
OutputDir=Output
OutputBaseFilename=Installation_analyseCalc_{#MyAppVersion}_x64
Compression=lzma2
SolidCompression=yes
WizardStyle=modern

[Languages]
Name: "french"; MessagesFile: "compiler:Languages\French.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
Source: "{#PayloadDir}\analyseCalc.exe"; DestDir: "{app}"; Flags: ignoreversion
Source: "{#PayloadDir}\analyseCalc.jar"; DestDir: "{app}"; Flags: ignoreversion
Source: "{#PayloadDir}\licence.txt"; DestDir: "{app}"; Flags: ignoreversion
Source: "{#PayloadDir}\Licences-tierces.txt"; DestDir: "{app}"; Flags: ignoreversion
Source: "{#PayloadDir}\lib\*"; DestDir: "{app}\lib"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "{#PayloadDir}\runtime\*"; DestDir: "{app}\runtime"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "{#PayloadDir}\indexBaseEvaluation.xml"; DestDir: "{app}"; Flags: onlyifdoesntexist uninsneveruninstall; Check: NouvelleBase

[Dirs]
Name: "{app}\base"; Flags: uninsneveruninstall

[Icons]
Name: "{autoprograms}\{#MyAppName}"; Filename: "{app}\analyseCalc.exe"; WorkingDir: "{app}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\analyseCalc.exe"; WorkingDir: "{app}"; Tasks: desktopicon

[Run]
Filename: "{app}\analyseCalc.exe"; WorkingDir: "{app}"; Description: "{cm:LaunchProgram,{#MyAppName}}"; Flags: nowait postinstall skipifsilent

[Code]
function NouvelleBase: Boolean;
begin
  Result := not FileExists(ExpandConstant('{app}\base_evaluations_analyseCalc.xml'));
end;
