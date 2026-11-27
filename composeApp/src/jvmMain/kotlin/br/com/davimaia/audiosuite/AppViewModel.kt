package br.com.davimaia.audiosuite

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.awt.Desktop
import java.io.File
import java.util.regex.Pattern
import javax.swing.JFileChooser

class AppViewModel {
    private val repository = PythonRepository()
    private val scope = CoroutineScope(Dispatchers.Main)
    private var currentJob: Job? = null

    // Configuracoes Globais
    var selectedFormat by mutableStateOf("mp3") // mp3, flac, m4a, wav
    var selectedLoudness by mutableStateOf("-14") // -14 (Streaming), -9 (DJ/Festa)

    // Inputs FASE 1
    var urlInput by mutableStateOf("")
    var isRunning by mutableStateOf(false)
    var downloadProgress by mutableStateOf(0f)
    var conversionProgress by mutableStateOf(0f)
    var downloadStatus by mutableStateOf("Aguardando...")
    var conversionStatus by mutableStateOf("Aguardando download...")
    var errorMessage by mutableStateOf("")

    // Inputs FASE MANUAL
    var manualPath by mutableStateOf("Nenhum arquivo selecionado")
    var isManualProcessing by mutableStateOf(false)
    var manualStatus by mutableStateOf("Aguardando seleção...")

    // Auto-update yt-dlp
    var isUpdatingYtdlp by mutableStateOf(false)
    var updateYtdlpStatus by mutableStateOf("")

    // Regex para capturar [índice/total] e a porcentagem
    private val downloadPattern = Pattern.compile("\\[download\\] \\[(\\d+)/(\\d+)\\]\\s+(\\d{1,3}(?:\\.\\d+)?)%")
    private val conversionPattern = Pattern.compile("\\[(\\d+)/(\\d+)\\]")

    fun openMusicFolder() {
        try {
            val dir = File(repository.defaultMusicFolder)
            if (!dir.exists()) {
                dir.mkdirs()
            }
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(dir)
            }
        } catch (e: Exception) {
            errorMessage = "Não foi possível abrir a pasta: ${e.message}"
        }
    }

    fun cancelProcess() {
        repository.cancelCurrentProcess()
        currentJob?.cancel()
        isRunning = false
        isManualProcessing = false
        downloadStatus = "🛑 Cancelado pelo usuário"
        conversionStatus = "🛑 Cancelado pelo usuário"
        manualStatus = "🛑 Cancelado pelo usuário"
    }

    fun updateYtdlp() {
        if (isUpdatingYtdlp) return
        isUpdatingYtdlp = true
        updateYtdlpStatus = "Verificando/Atualizando yt-dlp..."
        scope.launch {
            try {
                var outputLog = ""
                repository.updateYtdlp().collect { line ->
                    outputLog += line + "\n"
                    if (line.contains("Successfully installed") || line.contains("up-to-date")) {
                        updateYtdlpStatus = "Extrator Atualizado ✅"
                    }
                }
                if (updateYtdlpStatus.startsWith("Verificando")) {
                    updateYtdlpStatus = "Extrator Atualizado ✅"
                }
            } catch (e: Exception) {
                updateYtdlpStatus = "❌ Falha ao atualizar: ${e.message}"
            } finally {
                isUpdatingYtdlp = false
            }
        }
    }

    fun startProcess() {
        if (urlInput.isBlank()) return

        isRunning = true
        downloadProgress = 0f
        conversionProgress = 0f
        downloadStatus = "Iniciando..."
        conversionStatus = "Aguardando download..."
        errorMessage = ""

        val fullLogBuffer = StringBuilder()

        currentJob = scope.launch {
            try {
                // FASE 1: DOWNLOAD
                downloadStatus = "Baixando metadata..."
                var scriptRodouComSucesso = false
                var targetPathForNormalization = repository.defaultMusicFolder

                repository.downloadAudio(urlInput, selectedFormat).collect { line ->
                    fullLogBuffer.append(line).append("\n")

                    if (line.contains("[TARGET_PATH]")) {
                        val pathExtracted = line.substringAfter("[TARGET_PATH]").trim()
                        if (pathExtracted.isNotEmpty() && File(pathExtracted).exists()) {
                            targetPathForNormalization = pathExtracted
                        }
                    }

                    if (line.contains("%") && line.contains("[download]")) {
                        scriptRodouComSucesso = true
                    }
                    if (line.contains("ERRO FATAL") || line.contains("Traceback") || line.contains("❌ ERRO") || line.contains("ERROR:")) {
                        downloadStatus = "❌ Erro no Download"
                        scriptRodouComSucesso = false
                    }
                    parseDownloadLine(line)
                }

                if (scriptRodouComSucesso) {
                    downloadProgress = 1f
                    downloadStatus = "Download Concluído ✅"
                } else {
                    downloadProgress = 0f
                    downloadStatus = "⚠️ Falha no Download"
                    errorMessage = "Erro no Download:\n\n$fullLogBuffer"
                    return@launch
                }

                // FASE 2: CONVERSÃO AUTOMÁTICA APENAS DA PASTA/ARQUIVO RECÉM-BAIXADO
                conversionStatus = "Normalizando arquivos baixados..."
                repository.convertAudio(
                    path = targetPathForNormalization,
                    format = selectedFormat,
                    loudness = selectedLoudness
                ).collect { line ->
                    fullLogBuffer.append(line).append("\n")
                    parseConversionLine(line)
                }
                conversionProgress = 1f
                conversionStatus = "Concluído ✅"
                urlInput = ""

            } catch (e: Exception) {
                downloadStatus = "Erro Interno"
                errorMessage = "Erro Java:\n${e.message}"
            } finally {
                isRunning = false
            }
        }
    }

    private fun parseDownloadLine(line: String) {
        if (line.contains("[download]")) {
            val matcher = downloadPattern.matcher(line)
            if (matcher.find()) {
                val currentIdx = matcher.group(1).toFloatOrNull() ?: 1f
                val totalEntries = matcher.group(2).toFloatOrNull() ?: 1f
                val percentCurrent = matcher.group(3).toFloatOrNull() ?: 0f

                downloadProgress = ((currentIdx - 1) + (percentCurrent / 100f)) / totalEntries
                downloadStatus = "Baixando ${currentIdx.toInt()}/${totalEntries.toInt()}: ${percentCurrent}%"

                if (conversionProgress < 1f) {
                    conversionProgress = (currentIdx - 1) / totalEntries
                    conversionStatus = "Aguardando (${currentIdx.toInt() - 1}/${totalEntries.toInt()} prontos)"
                }
            }
        }
    }

    private fun parseConversionLine(line: String) {
        val matcher = conversionPattern.matcher(line)
        if (matcher.find()) {
            val current = matcher.group(1).toFloat()
            val total = matcher.group(2).toFloat()
            if (total > 0) {
                conversionProgress = current / total
                conversionStatus = "Processando ${current.toInt()}/${total.toInt()}"
            }
        }
    }

    fun selectFileOrDirectory() {
        val fileChooser = JFileChooser()
        fileChooser.fileSelectionMode = JFileChooser.FILES_AND_DIRECTORIES
        val result = fileChooser.showOpenDialog(null)
        if (result == JFileChooser.APPROVE_OPTION) {
            manualPath = fileChooser.selectedFile.absolutePath
            manualStatus = "Pronto para converter"
        }
    }

    fun startFullLibraryConversion() {
        manualPath = repository.defaultMusicFolder
        startManualConversion()
    }

    fun startManualConversion() {
        if (manualPath == "Nenhum arquivo selecionado") return
        isManualProcessing = true
        manualStatus = "Iniciando conversão..."
        currentJob = scope.launch {
            try {
                repository.convertAudio(
                    path = manualPath,
                    format = selectedFormat,
                    loudness = selectedLoudness
                ).collect { line ->
                    val matcher = conversionPattern.matcher(line)
                    if (matcher.find()) {
                        manualStatus = "Processando ${matcher.group(1)}/${matcher.group(2)}"
                    }
                }
                manualStatus = "Conversão Manual Concluída ✅"
            } catch (e: Exception) {
                manualStatus = "Erro Crítico"
            } finally {
                isManualProcessing = false
            }
        }
    }
}
