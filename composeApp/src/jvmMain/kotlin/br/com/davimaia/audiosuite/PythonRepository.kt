package br.com.davimaia.audiosuite

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.nio.charset.StandardCharsets

class PythonRepository {

    @Volatile
    private var activeProcess: Process? = null

    val defaultMusicFolder: String = File(System.getProperty("user.home"), "Music/AudioSuitePro").absolutePath

    private fun findScriptsDir(): Pair<File, String> {
        val composeResourcesPath = System.getProperty("compose.application.resources.dir")

        if (composeResourcesPath != null) {
            val dir = File(composeResourcesPath)
            if (File(dir, "downloader.py").exists()) {
                return Pair(dir, "Encontrado em app/resources")
            }
            val subDir = File(dir, "python_core")
            if (subDir.exists() && File(subDir, "downloader.py").exists()) {
                return Pair(subDir, "Encontrado em app/resources/python_core")
            }
        }

        val userDir = System.getProperty("user.dir")
        val devCandidates = listOf(
            File(userDir, "python_core"),
            File(userDir, "../python_core")
        )

        for (dir in devCandidates) {
            if (dir.exists() && File(dir, "downloader.py").exists()) {
                return Pair(dir, "Encontrado no ambiente Dev")
            }
        }

        return Pair(File(userDir), "Pasta não encontrada")
    }

    fun downloadAudio(url: String, format: String = "mp3"): Flow<String> =
        runScript("downloader.py", url, format)

    fun convertAudio(
        path: String = defaultMusicFolder,
        format: String = "mp3",
        loudness: String = "-14"
    ): Flow<String> = runScript("universal_converter.py", path, format, loudness)

    fun updateYtdlp(): Flow<String> = runPythonCommand("-m", "pip", "install", "--upgrade", "yt-dlp")

    fun cancelCurrentProcess() {
        try {
            activeProcess?.destroyForcibly()
            activeProcess = null
        } catch (_: Exception) {
        }
    }

    private fun runScript(scriptName: String, vararg args: String): Flow<String> {
        val scriptArgs = mutableListOf(scriptName)
        scriptArgs.addAll(args)
        return runPythonCommand(*scriptArgs.toTypedArray())
    }

    private fun runPythonCommand(vararg pythonArgs: String): Flow<String> = flow {
        val (targetDir, _) = findScriptsDir()

        if (!targetDir.exists()) {
            emit("❌ ERRO FATAL: O diretório do Python não foi encontrado.")
            return@flow
        }

        val embeddedPython = File(targetDir, "python.exe")
        val pythonCommand = if (embeddedPython.exists()) embeddedPython.absolutePath else "python"

        val command = mutableListOf(pythonCommand, "-u")
        command.addAll(pythonArgs)

        val builder = ProcessBuilder(command)
        builder.directory(targetDir)
        builder.redirectErrorStream(true)
        builder.environment()["PYTHONIOENCODING"] = "utf-8"

        try {
            val process = builder.start()
            activeProcess = process

            process.inputStream.bufferedReader(StandardCharsets.UTF_8).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    emit(line)
                    line = reader.readLine()
                }
            }
            process.waitFor()
        } catch (e: Exception) {
            emit("❌ Erro de Execução: ${e.message}")
        } finally {
            activeProcess = null
        }
    }.flowOn(Dispatchers.IO)
}
