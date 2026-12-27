package com.gocode.app

import android.os.Bundle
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
    val prefs = remember { context.getSharedPreferences("gocode_progress", ComponentActivity.MODE_PRIVATE) }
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
        item { CourseRow("Python", "Beginner • First steps", "Start course", "🐍") }
        item { CourseRow("C++", "Beginner • Coming up next", "Explore", "⚙") }
        item { CourseRow("Lua", "Beginner • Coming up next", "Explore", "🌙") }
        item { SectionTitle("Coming to GoCode") }
        item { FeatureRow("🌳", "Coding skill tree", "See topics branch out as you learn.") }
        item { FeatureRow("🏆", "Challenge tower", "Take on tougher coding puzzles.") }
        item { FeatureRow("🧠", "AI coding tutor", "Get explanations and hints when you're stuck.") }
        item { FeatureRow("📁", "Project workshop", "Build and save things you create.") }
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
    var code by remember { mutableStateOf("print(\"Hello, GoCode!\")") }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Code playground", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Python • Editor preview", color = Muted)
        CardBlock {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("main.py", color = Accent, fontWeight = FontWeight.Bold); Text("Python", color = Muted)
            }
            OutlinedTextField(value = code, onValueChange = { code = it }, modifier = Modifier.fillMaxWidth().height(190.dp),
                textStyle = androidx.compose.ui.text.TextStyle(color = Color(0xFFB8F2D0), fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 14.sp),
                label = { Text("Your code") })
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Beginner assistance", modifier = Modifier.weight(1f))
                Switch(checked = beginnerHelp, onCheckedChange = onToggle)
            }
            Text("Code execution, syntax checking and project saving are planned next.", color = Muted, fontSize = 12.sp)
        }
        Text("Output preview", fontWeight = FontWeight.Bold)
        CardBlock { Text("Your output will appear here when the code runner is added.", color = Muted) }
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
        FeatureRow("🎯", "Learning goal", "Set a daily goal that works for you.")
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
private fun CourseRow(name: String, detail: String, action: String, emoji: String) {
    CardBlock { Row(verticalAlignment = Alignment.CenterVertically) {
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
