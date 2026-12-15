package com.raxxel.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Bg = Color(0xFF050912)
private val Panel = Color(0xFF0D1928)
private val Blue = Color(0xFF63C7FF)
private val Cyan = Color(0xFF54F0D0)
private val Green = Color(0xFF66E6A5)
private val Muted = Color(0xFF9BB4CA)
private val Red = Color(0xFFFF7185)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Blue,
                onBackground = Color.White, onSurface = Color.White
            )) { RaxxelV3App() }
        }
    }
}

@Composable
private fun RaxxelV3App() {
    var page by rememberSaveable { mutableStateOf("DASHBOARD") }
    var adminUnlocked by rememberSaveable { mutableStateOf(false) }
    var adminCode by rememberSaveable { mutableStateOf("") }
    var adminMessage by rememberSaveable { mutableStateOf("") }
    var command by rememberSaveable { mutableStateOf("") }
    var terminalOutput by rememberSaveable { mutableStateOf(listOf("RAXXEL TERMINAL V3.0", "Type help to see available demo commands.")) }
    var projectName by rememberSaveable { mutableStateOf("") }
    var projects by rememberSaveable { mutableStateOf(listOf("RAXXEL Mobile", "Demo Workspace")) }
    var realmCode by rememberSaveable { mutableStateOf("") }
    var realmResult by rememberSaveable { mutableStateOf("") }
    var seconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    val transition = rememberInfiniteTransition(label = "pulse")
    val glow by transition.animateFloat(
        initialValue = 0.25f, targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "glow"
    )

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF081629), Bg, Color(0xFF080D18)))
        )
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Header(glow)
            Navigation(page) { page = it }
            when (page) {
                "DASHBOARD" -> Dashboard(seconds, glow, projects.size) { page = it }
                "TERMINAL" -> TerminalScreen(command, { command = it }, terminalOutput) { input ->
                    val result = runSafeCommand(input)
                    terminalOutput = (terminalOutput + "> $input" + result).takeLast(35)
                    command = ""
                }
                "PROJECTS" -> ProjectScreen(projectName, { projectName = it }, projects) { name ->
                    projects = projects + name.trim()
                    projectName = ""
                }
                "REALM LAB" -> RealmSimulator(realmCode, { realmCode = it }, realmResult) { code ->
                    realmResult = "SIMULATION COMPLETE: $code\nNo server connection or network request was made."
                }
                "ADMIN" -> AdminScreen(adminUnlocked, adminCode, { adminCode = it }, adminMessage,
                    onLogin = {
                        if (adminCode == "DEMO") {
                            adminUnlocked = true
                            adminMessage = "Demo admin view unlocked on this device."
                        } else {
                            adminMessage = "Demo code not recognised. Try DEMO."
                        }
                    },
                    onLogout = {
                        adminUnlocked = false
                        adminCode = ""
                        adminMessage = "Demo session ended."
                    })
            }
        }
    }
}

@Composable
private fun Header(glow: Float) {
    Column(
        Modifier.fillMaxWidth()
            .background(Panel.copy(alpha = 0.92f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("RAXXEL", color = Blue.copy(alpha = glow + 0.15f), fontSize = 29.sp, fontWeight = FontWeight.Black)
                Text("HACKER TERMINAL  //  MOBILE V3", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
            }
            Text("● ONLINE", color = Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Navigation(page: String, onSelect: (String) -> Unit) {
    val pages = listOf("DASHBOARD", "TERMINAL", "PROJECTS", "REALM LAB", "ADMIN")
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
        pages.forEach { item ->
            val selected = page == item
            OutlinedButton(
                onClick = { onSelect(item) },
                modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 7.dp),
                border = BorderStroke(1.dp, if (selected) Blue else Color(0xFF29435B)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = if (selected) Blue else Muted)
            ) {
                Text(item, fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Dashboard(seconds: Int, glow: Float, projectCount: Int, navigate: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SYSTEM OVERVIEW", color = Blue, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("STATUS", "ONLINE", Green, Modifier.weight(1f))
            StatCard("UPTIME", "${seconds}s", Blue, Modifier.weight(1f))
            StatCard("PROJECTS", "$projectCount", Cyan, Modifier.weight(1f))
        }
        PanelCard {
            Text("COMMAND DASHBOARD", color = Blue, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Animated interface active. Local app status is operational.", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Text("SIGNAL LEVEL", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFF1A2C40), RoundedCornerShape(20.dp))) {
                Box(Modifier.fillMaxWidth(glow).fillMaxHeight().background(Blue, RoundedCornerShape(20.dp)))
            }
        }
        PanelCard {
            Text("QUICK ACCESS", color = Blue, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            listOf("TERMINAL", "PROJECTS", "REALM LAB", "ADMIN").forEach { destination ->
                Button(
                    onClick = { navigate(destination) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                ) { Text("OPEN $destination") }
            }
        }
        Text("STATUS IS LOCAL DEVICE UI ONLY", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun TerminalScreen(
    command: String,
    onCommandChange: (String) -> Unit,
    output: List<String>,
    onRun: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("LOCAL TERMINAL", color = Blue, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        PanelCard {
            Text("SAFE DEMO SHELL  •  NO OS COMMAND EXECUTION", color = Green, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp, max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(output) { line ->
                    Text(line, color = if (line.startsWith(">")) Cyan else Muted, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = command, onValueChange = onCommandChange,
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Enter demo command") },
                placeholder = { Text("help") }
            )
            Button(onClick = { if (command.isNotBlank()) onRun(command.trim()) },
                modifier = Modifier.fillMaxWidth(), enabled = command.isNotBlank()) {
                Text("RUN DEMO COMMAND")
            }
        }
    }
}

private fun runSafeCommand(raw: String): List<String> {
    return when (raw.lowercase()) {
        "help" -> listOf("Available: help, status, date, projects, clear")
        "status" -> listOf("RAXXEL UI: ONLINE", "Execution mode: local demo only")
        "date" -> listOf("Device clock access is not enabled in this demo terminal.")
        "projects" -> listOf("Open Project Manager to view saved-in-session project names.")
        "clear" -> listOf("Tip: output history is limited to the latest 35 lines.")
        else -> listOf("Unknown demo command. Type help.", "No shell or external command was executed.")
    }
}

@Composable
private fun ProjectScreen(
    projectName: String,
    onNameChange: (String) -> Unit,
    projects: List<String>,
    onAdd: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("PROJECT MANAGER", color = Blue, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        PanelCard {
            Text("CREATE PROJECT ENTRY", color = Blue, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = projectName, onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Project name") }
            )
            Button(
                onClick = { if (projectName.isNotBlank()) onAdd(projectName) },
                modifier = Modifier.fillMaxWidth(), enabled = projectName.isNotBlank()
            ) { Text("ADD PROJECT") }
        }
        PanelCard {
            Text("PROJECT LIST  •  ${projects.size}", color = Blue, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            projects.forEachIndexed { index, name ->
                Text("${index + 1}.  $name", color = Muted, modifier = Modifier.padding(vertical = 5.dp))
            }
            Text("Entries are stored in memory for this app session only.", color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun RealmSimulator(
    code: String,
    onCodeChange: (String) -> Unit,
    result: String,
    onSimulate: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("REALM LAB", color = Blue, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        PanelCard {
            Text("LOCAL-ONLY REALM SIMULATOR", color = Green, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "This module is a visual test only. It cannot connect to Minecraft Realms, crash servers, kick players, or send network traffic.",
                color = Muted, fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = code, onValueChange = onCodeChange,
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Fictional demo code") }
            )
            Button(
                onClick = { onSimulate(code.trim()) },
                modifier = Modifier.fillMaxWidth(), enabled = code.isNotBlank()
            ) { Text("RUN LOCAL SIMULATION") }
            if (result.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(result, color = Cyan, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun AdminScreen(
    unlocked: Boolean,
    code: String,
    onCodeChange: (String) -> Unit,
    message: String,
    onLogin: () -> Unit,
    onLogout: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ADMIN ACCESS", color = Blue, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        PanelCard {
            if (unlocked) {
                Text("DEMO ADMIN PANEL", color = Green, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Local demo session active. No account or protected data is connected.", color = Muted, fontSize = 12.sp)
                Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("LOG OUT") }
            } else {
                Text("DEMO LOGIN", color = Blue, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Enter the sample code DEMO. This is a demonstration gate, not real authentication.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = code, onValueChange = onCodeChange,
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Demo access code") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
                Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) { Text("UNLOCK DEMO PANEL") }
            }
            if (message.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(message, color = Cyan, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) {
    Surface(
        modifier, color = Panel, shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF1C4563))
    ) {
        Column(Modifier.padding(11.dp)) {
            Text(label, color = Muted, fontSize = 9.sp)
            Spacer(Modifier.height(5.dp))
            Text(value, color = color, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PanelCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Panel.copy(alpha = 0.96f),
        shape = RoundedCornerShape(19.dp),
        border = BorderStroke(1.dp, Color(0xFF1A496B))
    ) {
        Column(Modifier.padding(15.dp), content = content)
    }
}
