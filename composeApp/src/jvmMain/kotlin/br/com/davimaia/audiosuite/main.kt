package br.com.davimaia.audiosuite

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

// Cores do Tema
val DarkBg = Color(0xFF1E1E1E)
val CardBg = Color(0xFF2D2D2D)
val AccentColor = Color(0xFFBB86FC)
val SuccessColor = Color(0xFF4CAF50)
val ErrorBg = Color(0xFF2B1212)
val ErrorBorder = Color(0xFFB00020)

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Audio Suite Pro",
        state = rememberWindowState(
            width = 920.dp,
            height = 820.dp,
            position = WindowPosition(Alignment.Center)
        ),
        resizable = true
    ) {
        MaterialTheme(colors = darkColors(background = DarkBg, surface = CardBg, primary = AccentColor)) {
            App()
        }
    }
}

@Composable
fun App() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colors.background) {
        MainContent()
    }
}

@Composable
fun MainContent() {
    val viewModel = remember { AppViewModel() }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Downloader Integrado", "Conversor Local")

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.MusicNote, contentDescription = null, tint = AccentColor, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Audio Suite Pro", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)

            Spacer(modifier = Modifier.height(12.dp))

            // Barra de Ferramentas de Ações Rápidas
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { viewModel.openMusicFolder() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentColor),
                    border = BorderStroke(1.dp, AccentColor)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Abrir Pasta de Músicas", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = { viewModel.updateYtdlp() },
                    enabled = !viewModel.isUpdatingYtdlp,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.LightGray),
                    border = BorderStroke(1.dp, Color.Gray)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (viewModel.isUpdatingYtdlp) "Atualizando..." else "Atualizar Extrator", fontSize = 12.sp)
                }
            }

            if (viewModel.updateYtdlpStatus.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    viewModel.updateYtdlpStatus,
                    fontSize = 11.sp,
                    color = if (viewModel.updateYtdlpStatus.contains("✅")) SuccessColor else AccentColor
                )
            }
        }

        // Navegação das Abas
        TabRow(
            selectedTabIndex = selectedTab,
            backgroundColor = CardBg,
            contentColor = AccentColor,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.Bold, color = if (selectedTab == index) AccentColor else Color.Gray) }
                )
            }
        }

        // Conteúdo Dinâmico
        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                ConfigSelectors(viewModel)

                Spacer(modifier = Modifier.height(20.dp))

                when (selectedTab) {
                    0 -> DownloaderTab(viewModel)
                    1 -> ConversorTab(viewModel)
                }

                // Diagnóstico de Erro
                if (viewModel.errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Card(backgroundColor = ErrorBg, border = BorderStroke(1.dp, ErrorBorder), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("❌ DIAGNÓSTICO DE ERRO:", color = ErrorBorder, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            SelectionContainer {
                                Text(text = viewModel.errorMessage, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ConfigSelectors(viewModel: AppViewModel) {
    Card(
        backgroundColor = CardBg,
        elevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text("🎛️ Configurações de Saída de Áudio", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AccentColor)
            Spacer(modifier = Modifier.height(10.dp))

            // Formato
            Text("Formato de Saída:", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val formats = listOf("mp3" to "MP3 (320k)", "flac" to "FLAC (Lossless)", "m4a" to "M4A (AAC)", "wav" to "WAV")
                formats.forEach { (fmt, label) ->
                    val isSelected = viewModel.selectedFormat == fmt
                    Button(
                        onClick = { viewModel.selectedFormat = fmt },
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (isSelected) AccentColor else Color.DarkGray
                        ),
                        modifier = Modifier.weight(1f).padding(horizontal = 2.dp).height(32.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.Black else Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Loudness Target
            Text("Nível de Volume (EBU R128 Loudness):", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                val loudnessOpts = listOf("-14" to "Streaming Standard (-14 LUFS)", "-9" to "DJ / Balada (-9 LUFS)")
                loudnessOpts.forEach { (lval, label) ->
                    val isSelected = viewModel.selectedLoudness == lval
                    Button(
                        onClick = { viewModel.selectedLoudness = lval },
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (isSelected) AccentColor else Color.DarkGray
                        ),
                        modifier = Modifier.weight(1f).padding(horizontal = 2.dp).height(32.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.Black else Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun DownloaderTab(viewModel: AppViewModel) {
    val animatedDownload by animateFloatAsState(targetValue = viewModel.downloadProgress)
    val animatedConversion by animateFloatAsState(targetValue = viewModel.conversionProgress)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Baixar e Processar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Cole a URL para baixar e normalizar com capa do álbum.", fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = viewModel.urlInput,
            onValueChange = { viewModel.urlInput = it },
            label = { Text("URL do Mídia / Playlist") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !viewModel.isRunning,
            colors = TextFieldDefaults.outlinedTextFieldColors(
                focusedBorderColor = AccentColor,
                cursorColor = AccentColor
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        ProgressSection("1. Download + Capa do Álbum", viewModel.downloadStatus, animatedDownload)
        Spacer(modifier = Modifier.height(16.dp))
        ProgressSection("2. Conversão & Normalização", viewModel.conversionStatus, animatedConversion)

        Spacer(modifier = Modifier.height(24.dp))

        if (viewModel.isRunning) {
            Button(
                onClick = { viewModel.cancelProcess() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(backgroundColor = ErrorBorder)
            ) {
                Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CANCELAR PROCESSO", color = Color.White, fontWeight = FontWeight.Bold)
            }
        } else {
            Button(
                onClick = { viewModel.startProcess() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = viewModel.urlInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(backgroundColor = AccentColor)
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("INICIAR DOWNLOAD E PROCESSAMENTO")
            }
        }
    }
}

@Composable
fun ConversorTab(viewModel: AppViewModel) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Ferramentas Manuais", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Trate arquivos de áudio que já estão no seu computador.", fontSize = 12.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(20.dp))

        // Card de Atalho para Biblioteca Completa
        Card(
            backgroundColor = CardBg,
            elevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = AccentColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Biblioteca Completa AudioSuitePro", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Digitaliza e normaliza em paralelo todas as músicas e subpastas salvas na pasta padrão de Músicas.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { viewModel.startFullLibraryConversion() },
                    enabled = !viewModel.isManualProcessing,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(backgroundColor = AccentColor)
                ) {
                    Text("NORMALIZAR TODA A BIBLIOTECA", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            backgroundColor = CardBg,
            elevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Conversor & Normalizador", fontWeight = FontWeight.Bold, color = AccentColor)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Selecione um arquivo de áudio ou uma pasta inteira para padronizar o volume no formato escolhido.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = { viewModel.selectFileOrDirectory() },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray),
                        modifier = Modifier.weight(0.3f)
                    ) {
                        Text("Escolher", color = Color.White, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = viewModel.manualPath,
                        color = Color.White,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(0.7f).background(Color.Black.copy(alpha = 0.3f)).padding(8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(viewModel.manualStatus, fontSize = 12.sp, color = if (viewModel.manualStatus.contains("✅")) SuccessColor else AccentColor)
                Spacer(modifier = Modifier.height(12.dp))

                if (viewModel.isManualProcessing) {
                    Button(
                        onClick = { viewModel.cancelProcess() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(backgroundColor = ErrorBorder)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("CANCELAR CONVERSÃO", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { viewModel.startManualConversion() },
                        enabled = viewModel.manualPath != "Nenhum arquivo selecionado",
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(backgroundColor = SuccessColor)
                    ) {
                        Text("CONVERTER SELEÇÃO")
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressSection(title: String, status: String, progress: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, fontWeight = FontWeight.Bold, color = Color.White)
            Text(status, fontSize = 12.sp, color = if (status.contains("✅")) SuccessColor else Color.Gray)
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(8.dp).background(Color.Black, shape = RoundedCornerShape(4.dp)),
            color = if (progress >= 1f) SuccessColor else AccentColor,
            backgroundColor = Color.Black
        )
    }
}
