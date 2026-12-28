package com.gocode.app

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF0B1020)
private val Panel = Color(0xFF151D31)
private val Accent = Color(0xFF8B7CFF)
private val Muted = Color(0xFF9AA6C0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GoCodeApp() }
    }
}

@Composable
fun GoCodeApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gocode_progress", Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Home") }
    var lives by remember { mutableIntStateOf(prefs.getInt("lives", 10)) }
    var giftHandled by remember { mutableStateOf(prefs.getBoolean("gift_handled", false)) }
    var completed by remember { mutableStateOf(prefs.getBoolean("lesson_one_done", false)) }
    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
    var beginnerHelp by remember { mutableStateOf(prefs.getBoolean("beginner_help", true)) }

    LaunchedEffect(lives, giftHandled, completed, xp, beginnerHelp) {
        prefs.edit().putInt("lives", lives).putBoolean("gift_handled", giftHandled)
            .putBoolean("lesson_one_done", completed).putInt("xp", xp)
            .putBoolean("beginner_help", beginnerHelp).apply()
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel, onBackground = Color.White, onSurface = Color.White)) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf("Home", "Learn", "Code", "Awards", "Profile").forEach { item ->
                        val icon = when (item) {
                            "Home" -> Icons.Default.Home
                            "Learn" -> Icons.Default.MenuBook
                            "Code" -> Icons.Default.Code
                            "Awards" -> Icons.Default.EmojiEvents
                            else -> Icons.Default.Person
                        }
                        NavigationBarItem(selected = tab == item, onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item) }, label = { Text(item) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Accent, selectedTextColor = Accent, indicatorColor = Accent.copy(alpha = .16f)))
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("GoCode", fontSize = 27.sp, fontWeight = FontWeight.Black)
                        Text("LEARN • BUILD • LEVEL UP", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(20.dp)) {
                        Text(if (lives == 1) "♥½ LAST HEART" else "♥ $lives / 10", Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = if (lives == 1) Color(0xFFFFC36B) else Color(0xFFFF7894), fontWeight = FontWeight.Bold)
                    }
                }
                when (tab) {
                    "Home" -> HomeScreen({ tab = "Learn" }, { tab = "Code" }, completed, xp)
                    "Learn" -> LearnScreen(onCorrect = { if (!completed) { completed = true; xp += 25 } }, onWrong = { if (lives > 0) lives-- })
                    "Code" -> CodeScreen(beginnerHelp, { beginnerHelp = it })
                    "Awards" -> AwardsScreen(completed, xp)
                    else -> ProfileScreen(beginnerHelp, xp)
                }
            }
        }
        if (lives == 0 && !giftHandled) {
            AlertDialog(onDismissRequest = { },
                title = { Text("A surprise gift arrived!") },
                text = { Text("Someone awesome gifted you a free refill. Accept 10 free lives now, or carry on without refilling.") },
                confirmButton = { TextButton(onClick = { lives = 10; giftHandled = false }) { Text("Accept 10 lives") } },
                dismissButton = { TextButton(onClick = { giftHandled = true }) { Text("Not now") } },
                containerColor = Panel)
        }
    }
}

@Composable
private fun HomeScreen(onLearn: () -> Unit, onCode: () -> Unit, completed: Boolean, xp: Int) {
    var selectedCourse by remember { mutableStateOf<String?>(null) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Your coding journey", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Small steps. Real skills. Your next project starts here.", color = Muted) }
        item { CardBlock {
            Text("YOUR PROGRESS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(if (completed) "1 lesson completed" else "Ready to begin?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("$xp XP • Level " + (xp / 100 + 1), color = Accent, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { if (completed) .12f else 0f }, modifier = Modifier.fillMaxWidth(), color = Accent)
            Text(if (completed) "Keep the momentum going." else "Complete your first lesson to start tracking progress.", color = Muted)
        } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickCard("Continue learning", "Python basics", Icons.Default.MenuBook, onLearn, Modifier.weight(1f))
            QuickCard("Open editor", "Try some code", Icons.Default.Code, onCode, Modifier.weight(1f))
        } }
        item { SectionTitle("Your learning path") }
        item { CourseRow("Python", "Beginner • First steps", "Start course", "🐍") { onLearn() } }
        item { CourseRow("C++", "Beginner • Coming soon", "View details", "⚙") { selectedCourse = "C++" } }
        item { CourseRow("Lua", "Beginner • Coming soon", "View details", "🌙") { selectedCourse = "Lua" } }
        item { SectionTitle("Coming to GoCode") }
        item { FeatureRow("🌳", "Coding skill tree", "See topics branch out as you learn.") }
        item { FeatureRow("🏆", "Challenge tower", "Take on tougher coding puzzles.") }
        item { FeatureRow("🧠", "AI coding tutor", "Get explanations and hints when you're stuck.") }
        item { FeatureRow("📁", "Project workshop", "Build and save things you create.") }
    }
    selectedCourse?.let { course ->
        AlertDialog(
            onDismissRequest = { selectedCourse = null },
            title = { Text("$course course") },
            text = { Text("The $course course is not available in this prototype yet. Python is the only interactive lesson currently included.") },
            confirmButton = { TextButton(onClick = { selectedCourse = null }) { Text("Got it") } },
            containerColor = Panel
        )
    }
}

@Composable
private fun LearnScreen(onCorrect: () -> Unit, onWrong: () -> Unit) {
    var answered by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Python • Lesson 1", color = Accent, fontWeight = FontWeight.Bold)
        Text("Meet the print() function", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("In Python, print() displays information on the screen.", color = Muted)
        CardBlock {
            Text("Example", color = Muted)
            Text("print(\"Hello, world!\")", color = Color(0xFF9FE6C0), fontSize = 18.sp)
            Text("Output: Hello, world!", color = Muted)
        }
        Text("Quick check", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Which command displays text in Python?")
        listOf("show(\"Hello\")", "print(\"Hello\")", "echo(\"Hello\")").forEachIndexed { index, answer ->
            OutlinedButton(onClick = {
                if (!answered) {
                    answered = true
                    if (index == 1) { feedback = "Correct! print() displays text."; onCorrect() }
                    else { feedback = "Not quite. Review the example and try again."; onWrong() }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(answer) }
        }
        feedback?.let { Text(it, color = Accent) }
        if (answered) TextButton(onClick = { answered = false; feedback = null }) { Text("Try again") }
    }
}

@Composable
private fun CodeScreen(beginnerHelp: Boolean, onToggle: (Boolean) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("gocode_projects", Context.MODE_PRIVATE) }
    var code by remember { mutableStateOf(prefs.getString("last_code", "print(\"Hello, GoCode!\")") ?: "print(\"Hello, GoCode!\")") }
    var output by remember { mutableStateOf("Run your code to see supported output here.") }
    var diagnostics by remember { mutableStateOf("No checks run yet.") }
    var projectName by remember { mutableStateOf(prefs.getString("project_name", "main.py") ?: "main.py") }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showOpenDialog by remember { mutableStateOf(false) }
    var ignoredSuggestion by remember { mutableStateOf("") }
    val spellingSuggestion = remember(code) {
        listOf("pritn" to "print", "improt" to "import", "retrun" to "return", "lenght" to "length")
            .firstOrNull { (wrong, _) -> Regex("\\b${Regex.escape(wrong)}\\b").containsMatchIn(code) }
    }

    fun checkCode(): String {
        val issues = mutableListOf<String>()
        val typoFixes = mapOf("pritn" to "print", "improt" to "import", "retrun" to "return", "lenght" to "length")
        typoFixes.forEach { (wrong, right) ->
            if (Regex("\\b$wrong\\b").containsMatchIn(code)) issues += "Possible spelling mistake: '$wrong' — did you mean '$right'?"
        }
        val openCount = code.count { it == '(' }
        val closeCount = code.count { it == ')' }
        if (openCount != closeCount) issues += "Bracket check: the number of opening and closing parentheses does not match."
        code.lines().forEachIndexed { index, line ->
            val trimmed = line.trim()
            if ((trimmed.startsWith("if ") || trimmed.startsWith("for ") || trimmed.startsWith("while ") || trimmed.startsWith("def ")) && !trimmed.endsWith(":")) {
                issues += "Line ${index + 1}: this statement usually needs a colon (:) at the end."
            }
        }
        return if (issues.isEmpty()) "No basic issues found. This is a simple checker, not a full Python debugger." else issues.joinToString("\n")
    }

    fun runPreview(): String {
        val lines = code.lines()
        val results = mutableListOf<String>()
        val printPattern = Regex("^\\s*print\\(\\s*([\"'])(.*?)\\1\\s*\\)\\s*(#.*)?$")
        lines.forEachIndexed { index, line ->
            val match = printPattern.matchEntire(line)
            if (match != null) results += match.groupValues[2]
            else if (line.trim().isNotEmpty() && !line.trim().startsWith("#") && !line.trim().startsWith("if ") && !line.trim().startsWith("for ") && !line.trim().startsWith("while ") && !line.trim().startsWith("def ")) {
                return "Preview stopped at line ${index + 1}. This prototype only previews simple print(\"text\") statements; it does not execute Python."
            }
        }
        return if (results.isEmpty()) "No supported print() output found. This is a limited preview, not a real Python runtime." else results.joinToString("\n")
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Code playground", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Python • Local editor prototype", color = Muted)
        CardBlock {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(projectName, color = Accent, fontWeight = FontWeight.Bold)
                Text("Python", color = Muted)
            }
            OutlinedTextField(
                value = code,
                onValueChange = { code = it; prefs.edit().putString("last_code", it).apply() },
                modifier = Modifier.fillMaxWidth().height(210.dp),
                textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFFB8F2D0), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 14.sp),
                label = { Text("Write Python code") }
            )
            if (spellingSuggestion != null && ignoredSuggestion != spellingSuggestion.first) {
                CardBlock {
                    Text("Possible spelling mistake", color = Color(0xFFFFC36B), fontWeight = FontWeight.Bold)
                    Text("'${spellingSuggestion.first}' may be '${spellingSuggestion.second}'.", color = Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = {
                            val pattern = Regex("\\b${Regex.escape(spellingSuggestion.first)}\\b")
                            code = pattern.replace(code, spellingSuggestion.second)
                            prefs.edit().putString("last_code", code).apply()
                            ignoredSuggestion = ""
                        }, modifier = Modifier.weight(1f)) { Text("Fix it") }
                        OutlinedButton(onClick = { ignoredSuggestion = spellingSuggestion.first }, modifier = Modifier.weight(1f)) { Text("Ignore") }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { showSaveDialog = true }, modifier = Modifier.weight(1f)) { Text("Save") }
                OutlinedButton(onClick = { showOpenDialog = true }, modifier = Modifier.weight(1f)) { Text("Open") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { diagnostics = checkCode() }, modifier = Modifier.weight(1f)) { Text("Check code") }
                Button(onClick = { output = runPreview() }, modifier = Modifier.weight(1f)) { Text("Run preview") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Beginner assistance", modifier = Modifier.weight(1f))
                Switch(checked = beginnerHelp, onCheckedChange = onToggle)
            }
            Text("Autosaves your latest edits on this device. The run button is a limited print() preview, not full Python execution.", color = Muted, fontSize = 11.sp)
        }
        Text("Code checker", fontWeight = FontWeight.Bold)
        CardBlock { Text(diagnostics, color = if (diagnostics.startsWith("No basic")) Color(0xFF9FE6C0) else Color(0xFFFFC36B)) }
        Text("Output", fontWeight = FontWeight.Bold)
        CardBlock { Text(output, color = Color(0xFF9FE6C0)) }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save project") },
            text = { OutlinedTextField(value = projectName, onValueChange = { projectName = it }, label = { Text("Project name") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    val safeName = projectName.trim().ifBlank { "main.py" }
                    projectName = safeName
                    prefs.edit().putString("project_name", safeName).putString("saved_code", code).putString("last_code", code).apply()
                    showSaveDialog = false
                    output = "Saved '$safeName' on this device."
                }) { Text("Save project") }
            },
            dismissButton = { TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") } },
            containerColor = Panel
        )
    }
    if (showOpenDialog) {
        AlertDialog(
            onDismissRequest = { showOpenDialog = false },
            title = { Text("Open saved project") },
            text = { Text(if (prefs.contains("saved_code")) "Load '${prefs.getString("project_name", "main.py")}' from this device?" else "No saved project yet. Save your code first.") },
            confirmButton = {
                TextButton(onClick = {
                    val saved = prefs.getString("saved_code", null)
                    if (saved != null) {
                        code = saved
                        projectName = prefs.getString("project_name", "main.py") ?: "main.py"
                        output = "Opened '$projectName'."
                    }
                    showOpenDialog = false
                }, enabled = prefs.contains("saved_code")) { Text("Open project") }
            },
            dismissButton = { TextButton(onClick = { showOpenDialog = false }) { Text("Close") } },
            containerColor = Panel
        )
    }
}

@Composable
private fun AwardsScreen(completed: Boolean, xp: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Achievements", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Every step counts. Total: $xp XP", color = Muted)
        FeatureRow("🌱", "First steps", if (completed) "Unlocked • First lesson completed" else "Locked • Complete your first lesson")
        FeatureRow("🔥", "Keep the streak", "Locked • Learn on multiple days")
        FeatureRow("🧩", "Problem solver", "Locked • Complete 10 challenges")
        FeatureRow("🛠", "Builder", "Locked • Finish your first project")
    }
}

@Composable
private fun ProfileScreen(beginnerHelp: Boolean, xp: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Your profile", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        CardBlock {
            Text("CODER LEVEL", color = Muted, fontSize = 11.sp)
            Text("Level " + (xp / 100 + 1) + " • " + if (xp < 100) "New coder" else "Growing coder", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("$xp XP earned • " + (100 - (xp % 100)) + " XP to next level", color = Muted)
        }
        FeatureRow("🎯", "Learning goal", "Daily goal settings are not implemented yet.")
        FeatureRow("🔒", "Free forever", "No subscriptions, adverts or paid features.")
        Text(if (beginnerHelp) "Beginner assistance is on." else "Beginner assistance is off.", color = Muted)
    }
}

@Composable
private fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp), content = content)
    }
}
@Composable private fun SectionTitle(title: String) { Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
@Composable
private fun QuickCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = Accent); Text(title, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted, fontSize = 12.sp)
        }
    }
}
@Composable
private fun CourseRow(name: String, detail: String, action: String, emoji: String, onClick: () -> Unit) {
    CardBlock { Row(Modifier.fillMaxWidth().clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 26.sp); Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) { Text(name, fontWeight = FontWeight.Bold); Text(detail, color = Muted, fontSize = 12.sp) }
        Text(action, color = Accent, fontSize = 12.sp)
    } }
}
@Composable
private fun FeatureRow(symbol: String, title: String, detail: String) {
    CardBlock { Row(verticalAlignment = Alignment.CenterVertically) {
        Text(symbol, fontSize = 25.sp); Spacer(Modifier.width(12.dp))
        Column { Text(title, fontWeight = FontWeight.Bold); Text(detail, color = Muted, fontSize = 12.sp) }
    } }
}
