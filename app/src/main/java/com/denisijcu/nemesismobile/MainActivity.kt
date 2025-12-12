package com.denisijcu.nemesismobile



import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- PALETA DE COLORES CYBERPUNK ---
val CyberBlack = Color(0xFF050505)
val CyberDark = Color(0xFF0A0F14)
val NeonGreen = Color(0xFF00FF41)
val NeonRed = Color(0xFFFF003C)
val NeonCyan = Color(0xFF00E5FF)
val NeonGold = Color(0xFFFFD700)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val viewModel: MainViewModel by viewModels()
        // 🔥 INICIALIZACIÓN COMPLETA (DB + SETTINGS)
        viewModel.initSystem(this)

        setContent {
            val context = LocalContext.current
            val soundManager = remember { SoundManager(context) }
            MaterialTheme {
                NemesisDashboard(viewModel = viewModel, soundManager = soundManager)
            }
        }
    }
}

@Composable
fun NemesisDashboard(viewModel: MainViewModel, soundManager: SoundManager) {
    var showHelp by remember { mutableStateOf(false) }

    // SISTEMA DE SONIDO INTELIGENTE (RESPETA MODO SIGILO)
    LaunchedEffect(viewModel.analysisResult) {
        if (!viewModel.isStealthMode) { // Solo suena si NO estamos en Stealth
            viewModel.analysisResult?.let {
                if (viewModel.isThreatConfirmed) soundManager.playThreatAlert()
                else if (!viewModel.isConnectionError) soundManager.playSafe()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(CyberBlack)) {
        CyberGridBackground()

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // BARRA SUPERIOR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { viewModel.showVault = true }) {
                    Text("[ 📂 VAULT ]", color = NeonGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }

                // BOTÓN SETTINGS (ENGRANAJE)
                IconButton(onClick = { viewModel.showSettings = true }) {
                    Text("⚙️", fontSize = 18.sp)
                }

                TextButton(onClick = { showHelp = true }) {
                    Text("[ MANUAL ]", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
            }

            CyberHeader("NÉMESIS", "SYSTEM V.2.0")
            Spacer(modifier = Modifier.height(20.dp))

            // RADAR
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    drawCircle(brush = Brush.sweepGradient(listOf(Color.Transparent, NeonGreen, Color.Transparent)), style = Stroke(width = 2.dp.toPx()))
                }
                RadarAnimation(isThreat = viewModel.isThreatConfirmed)
            }
            Spacer(modifier = Modifier.height(24.dp))

            // HONEYPOT
            CyberCard(title = "ACTIVE DEFENSE", color = if(viewModel.isHoneypotActive) NeonRed else NeonCyan) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("HONEYPOT SENSOR", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        Text(if (viewModel.isHoneypotActive) "● LISTENING: PORT 8080" else "○ STANDBY", color = if (viewModel.isHoneypotActive) NeonRed else Color.Gray, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Switch(checked = viewModel.isHoneypotActive, onCheckedChange = { viewModel.toggleHoneypot() }, colors = SwitchDefaults.colors(checkedThumbColor = NeonRed, checkedTrackColor = Color(0xFF440000), uncheckedThumbColor = NeonCyan, uncheckedTrackColor = CyberDark))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // INYECCIÓN
            CyberCard(title = "INJECTION PROTOCOLS", color = NeonGreen) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CyberButton("SQLi", NeonGreen, Modifier.weight(1f)) { viewModel.attackInput = "' OR '1'='1" }
                    CyberButton("XSS", NeonCyan, Modifier.weight(1f)) { viewModel.attackInput = "<script>alert(1)</script>" }
                    CyberButton("RCE", NeonRed, Modifier.weight(1f)) { viewModel.attackInput = "; cat /etc/passwd" }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = viewModel.attackInput,
                    onValueChange = { viewModel.attackInput = it },
                    textStyle = androidx.compose.ui.text.TextStyle(color = NeonGreen, fontFamily = FontFamily.Monospace),
                    modifier = Modifier.fillMaxWidth().background(CyberDark),
                    maxLines = 1,
                    placeholder = { Text("Enter Payload...", color = Color.Gray, fontFamily = FontFamily.Monospace) },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen, unfocusedBorderColor = Color.DarkGray)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.sendPayloadToBeast() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = CutCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomEnd = 0.dp, bottomStart = 12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (viewModel.isLoading) CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(20.dp))
                    else Text("EXECUTE ANALYSIS // RUN", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // RESULTADOS
            viewModel.analysisResult?.let { result ->
                val (color, title) = when {
                    viewModel.isConnectionError -> NeonGold to "⚠️ CONNECTION ERROR"
                    viewModel.isThreatConfirmed -> NeonRed to "💀 THREAT DETECTED"
                    else -> NeonGreen to "🛡️ SYSTEM SECURE"
                }
                CyberCard(title = "DIAGNOSTIC RESULT", color = color) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(title, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(result, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (viewModel.isThreatConfirmed) {
                    Button(
                        onClick = { viewModel.consultTacticalAgent() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        border = BorderStroke(1.dp, NeonGold),
                        modifier = Modifier.fillMaxWidth().height(40.dp)
                    ) {
                        if (viewModel.isAgentThinking) CircularProgressIndicator(color = NeonGold, modifier = Modifier.size(20.dp))
                        else Text("⚡ CONSULT TACTICAL AGENT (KRATOS)", color = NeonGold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // LOGS
            CyberCard(title = "SYSTEM LOGS", color = Color.Gray) {
                Box(modifier = Modifier.fillMaxWidth().height(150.dp).background(Color.Black).padding(8.dp)) {
                    Text(text = viewModel.consoleLogs, color = NeonGreen, fontFamily = FontFamily.Monospace, fontSize = 10.sp, lineHeight = 12.sp, modifier = Modifier.verticalScroll(rememberScrollState()))
                }
                TextButton(onClick = { viewModel.clearConsole() }, modifier = Modifier.align(Alignment.End)) { Text("[ CLEAR LOGS ]", color = Color.Gray, fontFamily = FontFamily.Monospace, fontSize = 10.sp) }
            }
        } // Fin Column

        // DIALOGS FLOTANTES
        if (showHelp) CyberHelpDialog { showHelp = false }
        viewModel.agentReport?.let { AgentReportDialog(it) { viewModel.closeReport() } }

        if (viewModel.showVault) {
            VaultDialog(
                logs = viewModel.vaultLogs,
                onDismiss = { viewModel.showVault = false },
                onNuke = { viewModel.nukeVault() },
                onExport = { viewModel.generateForensicReport() }
            )
        }

        // DIALOG DE SETTINGS
        if (viewModel.showSettings) {
            SettingsDialog(
                currentUrl = viewModel.currentApiUrl,
                isStealth = viewModel.isStealthMode,
                onDismiss = { viewModel.showSettings = false },
                onSave = { url, stealth -> viewModel.saveConfig(url, stealth) }
            )
        }
    }
}

// ==========================================
//   COMPONENTES VISUALES AUXILIARES
// ==========================================

@Composable
fun SettingsDialog(currentUrl: String, isStealth: Boolean, onDismiss: () -> Unit, onSave: (String, Boolean) -> Unit) {
    var tempUrl by remember { mutableStateOf(currentUrl) }
    var tempStealth by remember { mutableStateOf(isStealth) }
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth().border(2.dp, Color.Gray, CutCornerShape(16.dp)).background(Color(0xF2050505)).padding(16.dp)) {
            Column {
                Text("/// SYSTEM CONFIG ///", color = Color.Gray, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(20.dp))
                Text("NEURAL CORE URL (API):", color = NeonGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                OutlinedTextField(value = tempUrl, onValueChange = { tempUrl = it }, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp), modifier = Modifier.fillMaxWidth().background(Color.Black), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen, unfocusedBorderColor = Color.DarkGray))
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column { Text("STEALTH MODE", color = NeonRed, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace); Text("Disable Sound/Vibration", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace) }
                    Switch(checked = tempStealth, onCheckedChange = { tempStealth = it }, colors = SwitchDefaults.colors(checkedThumbColor = NeonRed, checkedTrackColor = Color(0xFF440000)))
                }
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray), modifier = Modifier.weight(1f)) { Text("CANCEL", fontFamily = FontFamily.Monospace) }
                    Button(onClick = { onSave(tempUrl, tempStealth); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = NeonGreen), modifier = Modifier.weight(1f)) { Text("SAVE CONFIG", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
                }
            }
        }
    }
}

@Composable
fun VaultDialog(logs: List<AttackLog>, onDismiss: () -> Unit, onNuke: () -> Unit, onExport: () -> String) {
    val context = LocalContext.current
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(modifier = Modifier.fillMaxWidth().height(700.dp).border(2.dp, NeonGold, CutCornerShape(16.dp)).background(Color(0xF2050505)).padding(16.dp)) {
            Column {
                Text("/// EVIDENCE VAULT ///", color = NeonGold, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(4.dp))
                Text("TOTAL RECORDS: ${logs.size}", color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))
                if (logs.isEmpty()) { Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("NO RECORDS FOUND.", color = Color.Gray, fontFamily = FontFamily.Monospace) } }
                else { LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(logs.size) { index -> VaultItem(logs[index]) } } }
                Spacer(modifier = Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { val reportText = onExport(); val sendIntent = Intent().apply { action = Intent.ACTION_SEND; putExtra(Intent.EXTRA_TEXT, reportText); type = "text/plain" }; context.startActivity(Intent.createChooser(sendIntent, "EXPORT CASE FILE")) }, colors = ButtonDefaults.buttonColors(containerColor = NeonCyan), shape = CutCornerShape(8.dp), modifier = Modifier.fillMaxWidth().height(45.dp)) { Text("📄 EXPORT OFFICIAL REPORT", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
                    Button(onClick = onNuke, colors = ButtonDefaults.buttonColors(containerColor = NeonRed.copy(alpha = 0.8f)), shape = CutCornerShape(8.dp), modifier = Modifier.fillMaxWidth().height(45.dp)) { Text("🗑️ PURGE ALL DATA", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
                    OutlinedButton(onClick = onDismiss, border = BorderStroke(1.dp, NeonGold), shape = CutCornerShape(8.dp), modifier = Modifier.fillMaxWidth().height(45.dp)) { Text("CLOSE ARCHIVE", color = NeonGold, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) }
                }
            }
        }
    }
}

@Composable
fun VaultItem(log: AttackLog) {
    Column(modifier = Modifier.fillMaxWidth().border(1.dp, Color.DarkGray, RoundedCornerShape(4.dp)).background(Color(0xFF111111)).padding(8.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) { Text(log.attackType, color = NeonRed, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace); Text(log.timestamp.take(10), color = Color.Gray, fontSize = 10.sp, fontFamily = FontFamily.Monospace) }
        Spacer(modifier = Modifier.height(4.dp))
        Text("PAYLOAD: ${log.payload}", color = Color.White, fontSize = 10.sp, fontFamily = FontFamily.Monospace, maxLines = 1)
        Text("HASH: ${log.evidenceHash.take(10)}...", color = NeonGold, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun RadarAnimation(isThreat: Boolean) {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(initialValue = 0f, targetValue = 360f, animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing), repeatMode = RepeatMode.Restart))
    val baseColor = if (isThreat) NeonRed else NeonGreen
    Box(contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(120.dp)) {
            val center = Offset(size.width / 2, size.height / 2); val radius = size.minDimension / 2
            drawCircle(color = baseColor, style = Stroke(width = 2.dp.toPx())); drawCircle(color = baseColor.copy(alpha = 0.5f), radius = radius * 0.6f, style = Stroke(width = 1.dp.toPx())); drawCircle(color = baseColor.copy(alpha = 0.3f), radius = radius * 0.2f, style = Stroke(width = 1.dp.toPx()))
            drawLine(color = baseColor.copy(alpha = 0.3f), start = Offset(center.x, 0f), end = Offset(center.x, size.height), strokeWidth = 1.dp.toPx()); drawLine(color = baseColor.copy(alpha = 0.3f), start = Offset(0f, center.y), end = Offset(size.width, center.y), strokeWidth = 1.dp.toPx())
            rotate(rotation) {
                drawLine(color = baseColor, start = center, end = Offset(center.x, 0f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawArc(brush = Brush.sweepGradient(0.0f to Color.Transparent, 0.75f to Color.Transparent, 1.0f to baseColor.copy(alpha = 0.5f)), startAngle = -90f, sweepAngle = 360f, useCenter = true, topLeft = Offset(0f, 0f), size = size)
            }
        }
        if (isThreat) Text("⚠️", fontSize = 24.sp)
    }
}

@Composable
fun CyberGridBackground() { Canvas(modifier = Modifier.fillMaxSize()) { val step = 40.dp.toPx(); for (x in 0..size.width.toInt() step step.toInt()) drawLine(color = Color.White.copy(alpha = 0.03f), start = Offset(x.toFloat(), 0f), end = Offset(x.toFloat(), size.height), strokeWidth = 1f); for (y in 0..size.height.toInt() step step.toInt()) drawLine(color = Color.White.copy(alpha = 0.03f), start = Offset(0f, y.toFloat()), end = Offset(size.width, y.toFloat()), strokeWidth = 1f) } }

@Composable
fun CyberHeader(title: String, subtitle: String) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(text = title, color = NeonGreen, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, letterSpacing = 4.sp); Text(text = ">>> $subtitle <<<", color = NeonCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp) } }

@Composable
fun CyberCard(title: String, color: Color, content: @Composable ColumnScope.() -> Unit) { Column(modifier = Modifier.fillMaxWidth().border(1.dp, color.copy(alpha = 0.5f), CutCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomEnd = 0.dp, bottomStart = 16.dp)).background(color.copy(alpha = 0.05f)).padding(16.dp)) { Text(title, color = color, fontSize = 10.sp, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp); Spacer(modifier = Modifier.height(8.dp)); content() } }

@Composable
fun CyberButton(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) { OutlinedButton(onClick = onClick, modifier = modifier, border = BorderStroke(1.dp, color), colors = ButtonDefaults.outlinedButtonColors(contentColor = color), shape = CutCornerShape(4.dp)) { Text(text, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) } }

@Composable
fun CyberHelpDialog(onDismiss: () -> Unit) { androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) { Box(modifier = Modifier.fillMaxWidth().border(2.dp, NeonCyan, CutCornerShape(16.dp)).background(Color(0xF2050505)).padding(2.dp)) { Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) { Text("/// SYSTEM MANUAL V.2.0 ///", color = NeonCyan, fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterHorizontally)); Spacer(modifier = Modifier.height(20.dp)); HelpSection("1. ACTIVE DEFENSE", "Activates a local server on Port 8080. Detects any device scanning your IP."); HelpSection("2. INJECTION PROTOCOLS", "Test payloads to verify detection engine resilience."); HelpSection("3. NEURAL ANALYSIS", "Hybrid AI + Rule based detection with evasive payload decoding."); HelpSection("4. VAULT & SETTINGS", "Persistent Evidence Storage and Dynamic Configuration."); Spacer(modifier = Modifier.height(24.dp)); Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = NeonCyan), modifier = Modifier.fillMaxWidth().height(50.dp), shape = CutCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomEnd = 0.dp, bottomStart = 12.dp)) { Text("ACKNOWLEDGE // CLOSE", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace) } } } } }

@Composable
fun HelpSection(title: String, body: String) { Column(modifier = Modifier.padding(bottom = 16.dp)) { Text(">> $title", color = NeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace); Spacer(modifier = Modifier.height(4.dp)); Text(body, color = Color.LightGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 14.sp) } }

@Composable
fun AgentReportDialog(report: String, onDismiss: () -> Unit) { androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) { Box(modifier = Modifier.fillMaxWidth().border(2.dp, NeonGold, CutCornerShape(16.dp)).background(Color(0xF2050505)).padding(4.dp)) { Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) { Text("/// CLASSIFIED REPORT: KRATOS ///", color = NeonGold, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, modifier = Modifier.align(Alignment.CenterHorizontally)); Spacer(modifier = Modifier.height(16.dp)); Text(text = report, color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp); Spacer(modifier = Modifier.height(20.dp)); Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = NeonGold), modifier = Modifier.fillMaxWidth()) { Text("ACKNOWLEDGE", color = Color.Black, fontWeight = FontWeight.Bold) } } } } }