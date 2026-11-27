# 🛠️ Como Gerar o Executável de Instalação (Inno Setup)

Este documento descreve o passo a passo para compilar a aplicação e gerar o instalador `.exe` do **Audio Suite Pro**.

---

## 📋 Pré-requisitos

1. **JDK 17** ou superior instalado e configurado nas variáveis de ambiente.
2. **Inno Setup 6** instalado no Windows (caminho padrão: `C:\Program Files (x86)\Inno Setup 6`).

---

## 🚀 Passo a Passo

### 1️⃣ Gerar os Binários da Aplicação (Gradle)

O projeto utiliza **Compose Multiplatform Desktop**. O primeiro passo é compilar o projeto Kotlin e gerar a distribuição descomprimida da aplicação.

No terminal do projeto (ou no terminal do Android Studio/IntelliJ), execute:

```bash
# No Windows (PowerShell / CMD):
.\gradlew.bat composeApp:createDistributable

# Ou em ambiente Linux/macOS/Bash:
./gradlew composeApp:createDistributable
```

> 💡 **Via IDE:** No painel do Gradle (à direita no Android Studio / IntelliJ IDEA), você também pode executar navegando até:
> `composeApp` ➔ `Tasks` ➔ `compose desktop` ➔ `createDistributable`.

**O que este comando faz:**  
Ele compila o código e gera a pasta com todos os arquivos binários e dependências da aplicação em:
`composeApp/build/compose/binaries/main/app/`

---

### 2️⃣ Gerar o Instalador (.exe) com o Inno Setup

Com a pasta `composeApp/build/compose/binaries/main/app/` criada, utilize o script de configuração do Inno Setup localizado na raiz do projeto (`setup_script.iss`).

#### **Opção A: Interface Gráfica (Inno Setup Compiler)**
1. Abra o aplicativo **Inno Setup Compiler**.
2. Clique em `File` ➔ `Open` e selecione o arquivo `setup_script.iss` na raiz do projeto.
3. Clique no botão **Compile** na barra de ferramentas (ou pressione `Ctrl + F9`).

#### **Opção B: Linha de Comando (PowerShell / Prompt)**
Execute o compilador do Inno Setup via terminal:

```powershell
& "C:\Program Files (x86)\Inno Setup 6\ISCC.exe" setup_script.iss
```

---

## 📦 Resultado Final

Após a conclusão da compilação do Inno Setup, o instalador gerado estará disponível na pasta:

📁 `installer_output/AudioSuitePro_Setup_v1.0.1.exe`

---

## 🔍 O que o Script `setup_script.iss` inclui no Instalador:

* **Arquivos do Compose Desktop:** Copia todo o conteúdo gerado de `composeApp/build/compose/binaries/main/app/*`.
* **Ambiente Python Portátil:** Inclui o runtime do Python e os executáveis do FFmpeg contidos em `python_core/*`.
* **Atalhos e Ícones:** Define o ícone do app (`composeApp/src/jvmMain/ComposeResources/drawable/app_icon.ico`) e cria os atalhos no Menu Iniciar e na Área de Trabalho.
* **Execução Pós-Instalação:** Permite abrir a aplicação automaticamente ao finalizar o assistente de instalação.
