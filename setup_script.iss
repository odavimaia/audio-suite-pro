; =====================================================================
; Inno Setup Compiler Script - Audio Suite Pro
; Template de empacotamento para distribuição no Windows
; =====================================================================

#define MyAppName "Audio Suite Pro"
#define MyAppVersion "1.0.5"
#define MyAppPublisher "Audio Suite Software"
#define MyAppExeName "AudioSuitePro.exe"

[Setup]
AppId={{D3D14F30-8E30-4A30-9E30-AudioSuitePro}}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\{#MyAppName}
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
SetupIconFile=composeApp\src\jvmMain\ComposeResources\drawable\app_icon.ico
UninstallDisplayIcon={app}\{#MyAppExeName}

; Pasta e nome do instalador gerado
OutputDir=installer_output
OutputBaseFilename=AudioSuitePro_Setup_v1.0.5
Compression=lzma
SolidCompression=yes
WizardStyle=modern

[Languages]
Name: "brazilianportuguese"; MessagesFile: "compiler:Languages\BrazilianPortuguese.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
; Copia a distribuição da aplicação Compose Desktop gerada pelo Gradle
Source: "composeApp\build\compose\binaries\main\app\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

; Copia o ambiente Python isolado e scripts internos
Source: "python_core\*"; DestDir: "{app}\python_core"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\AudioSuitePro\{#MyAppExeName}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\AudioSuitePro\{#MyAppExeName}"; Tasks: desktopicon

[Run]
Filename: "{app}\AudioSuitePro\{#MyAppExeName}"; Description: "{cm:LaunchProgram,{#MyAppName}}"; Flags: nowait postinstall skipifsilent
