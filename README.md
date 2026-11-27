# 🎵 Audio Suite Pro

![Kotlin](https://img.shields.io/badge/kotlin-%237F52FF.svg?style=for-the-badge&logo=kotlin&logoColor=white)
![Python](https://img.shields.io/badge/python-3670A0?style=for-the-badge&logo=python&logoColor=ffdd54)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-000000?style=for-the-badge&logo=jetpackcompose&logoColor=white)

## 📌 Visão Geral da Engenharia

O **Audio Suite Pro** é um estudo de caso prático focado em **Sistemas Distribuídos Locais** e **Interoperabilidade entre Linguagens**.

Em vez de ser um aplicativo monolítico, este projeto demonstra como construir uma aplicação Desktop em Kotlin (JVM) que atua como orquestradora de processos externos escritos em Python e binários nativos do FFmpeg, sem exigir que o usuário final configure ambientes ou instale dependências manualmente.

O aplicativo resolve o problema de distribuir ferramentas CLI (Command Line Interface) poderosas empacotando-as com uma Interface Gráfica (GUI) moderna e reativa construída com **Compose Multiplatform**.

### Principais Desafios Resolvidos:
* Orquestração de threads e leitura de fluxos de dados (`stdout`/`stderr`) em tempo real entre a JVM e os processos externos via `ProcessBuilder`.
* Gerenciamento de estado reativo na UI (MVVM) baseado em Kotlin `Coroutines` e `Flow`.
* Embutimento (*Embedding*) de um ambiente Python portátil e binários do FFmpeg diretamente no instalador do Windows.
* Processamento paralelo inteligente em Python (`ThreadPoolExecutor`) para normalização de volume no padrão EBU R128 (-14 LUFS / -9 LUFS), controlando dinamicamente o uso de recursos de CPU.

---

## ⚠️ Aviso Legal / Disclaimer

Este projeto é uma **Prova de Conceito (PoC)** educacional focada em arquitetura de software, desenvolvimento KMP (Kotlin Multiplatform) e integração de processos no sistema operacional.

O aplicativo atua apenas como um meio para testar a integração com bibliotecas de mídia e utilitários CLI. O uso deste software para obter ou converter conteúdo protegido por direitos autorais sem a devida permissão pode violar os Termos de Serviço de plataformas e as leis locais.

O desenvolvedor **não incentiva a pirataria** e não se responsabiliza pelo uso indevido da ferramenta. O projeto foi desenhado sob o conceito de *Format Shifting* e *Preservação Digital* para arquivamento pessoal e offline de mídias de domínio público ou *Creative Commons*.

---

## 🏗️ Arquitetura e Fluxo de Dados

O aplicativo segue os princípios da **Clean Architecture** e do padrão **MVVM (Model-View-ViewModel)**, garantindo a separação de responsabilidades e facilitando a manutenção. A comunicação com os processos externos é feita de forma assíncrona, mantendo a UI Thread leve e responsiva.

### Diagrama de Execução

```text
[ Compose UI (Kotlin) ]
        │
        ▼ (Ações do Usuário)
[ AppViewModel ] ──(Gerencia Estado Reativo / Coroutines)──┐
        │                                                  │
        ▼ (Delega Execução)                                │ (Atualiza UI via Flow)
[ PythonRepository ]                                       │
        │                                                  │
        ▼ (ProcessBuilder c/ Redirecionamento IO)          │
[ Python Embeddable (Ambiente Isolado) ]                   │
        │                                                  │
        ├─► downloader.py (yt-dlp) ────────────────────────┤ (Emite Logs via stdout)
        │                                                  │
        └─► universal_converter.py (ThreadPool / FFmpeg) ──┘
```

---

## 🛠️ Stack Tecnológica

* **Frontend / Core:** Kotlin Multiplatform (JVM), Compose Desktop, Coroutines & Flow, Gradle KTS.
* **Backend Interno:** Python 3 (Ambiente Portátil/Embeddable), `yt-dlp`, FFmpeg (Normalização EBU R128).
* **Distribuição:** Inno Setup (Empacotamento automático e isolamento de dependências).

---

## 👨‍💻 Para Desenvolvedores (Build Local)

Se você deseja explorar a arquitetura KMP, clonar e rodar o projeto na sua máquina:

### 1. Pré-requisitos
* **JDK 17** ou superior.
* **Android Studio** ou **IntelliJ IDEA**.
* (Opcional) **Inno Setup 6** para gerar o instalador do Windows.

### 2. Clonando e Executando
O projeto usa o **Gradle** para gerenciar as dependências do Kotlin Multiplatform e do Compose Desktop.

```bash
# Clone o repositório
git clone https://github.com/SEU_USUARIO/AudioSuitePro.git

# Entre no diretório do projeto
cd AudioSuitePro

# Execute a aplicação em modo de desenvolvimento (JVM)
./gradlew composeApp:run

# Para gerar o pacote distribuível descomprimido:
./gradlew composeApp:createDistributable
```
