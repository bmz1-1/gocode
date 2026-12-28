package com.gocode.app

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
    var completedLessons by remember { mutableIntStateOf(prefs.getInt("completed_lessons", if (prefs.getBoolean("lesson_one_done", false)) 1 else 0)) }
    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
    var beginnerHelp by remember { mutableStateOf(prefs.getBoolean("beginner_help", true)) }

    LaunchedEffect(lives, giftHandled, completed, completedLessons, xp, beginnerHelp) {
        prefs.edit().putInt("lives", lives).putBoolean("gift_handled", giftHandled)
            .putBoolean("lesson_one_done", completed).putInt("completed_lessons", completedLessons).putInt("xp", xp)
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
                    "Home" -> HomeScreen({ tab = "Learn" }, { tab = "Code" }, completedLessons, xp)
                    "Learn" -> LearnScreen(completedLessons = completedLessons, onLessonComplete = { lessonNumber -> if (lessonNumber > completedLessons) { completedLessons = lessonNumber; completed = true; xp += 25 } }, onWrong = { if (lives > 0) lives-- })
                    "Code" -> CodeScreen(beginnerHelp, { beginnerHelp = it })
                    "Awards" -> AwardsScreen(completed, xp)
                    else -> ProfileScreen(beginnerHelp, { beginnerHelp = it }, xp)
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
private fun HomeScreen(onLearn: () -> Unit, onCode: () -> Unit, completedLessons: Int, xp: Int) {
    var selectedCourse by remember { mutableStateOf<String?>(null) }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Your coding journey", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Small steps. Real skills. Your next project starts here.", color = Muted) }
        item { CardBlock {
            Text("YOUR PROGRESS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(if (completedLessons > 0) "$completedLessons lessons completed" else "Ready to begin?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("$xp XP • Level " + (xp / 100 + 1), color = Accent, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (completedLessons / 5f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Accent)
            Text(if (completedLessons > 0) "Your next lesson is ready when you are." else "Complete your first lesson to start tracking progress.", color = Muted)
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

private data class LessonContent(
    val title: String, val explanation: String, val example: String,
    val question: String, val answers: List<String>, val correctIndex: Int, val feedback: String
)

private fun lessonFor(number: Int, difficulty: String): LessonContent {
    val beginner = listOf(
        LessonContent("Meet print()", "print() displays text or values in the output. The text inside quotation marks is what appears; the print() command itself is not shown.", "print(\"Hello, world!\")", "Run the example above. What exact text appears in the output?", listOf("Hello, world!", "print(\"Hello, world!\")", "Nothing appears"), 0, "Correct! print() displays the text inside the quotation marks, so the output is Hello, world!"),
        LessonContent("Variables", "A variable gives a value a name so you can use it later. print(name) displays the value stored in name.", "name = \"Alex\"\nprint(name)", "What appears in the output when this example runs?", listOf("Alex", "name", "Hello, Alex!"), 0, "The variable name stores the text Alex, and print(name) displays Alex."),
        LessonContent("Numbers and maths", "Python can calculate with numbers using +, -, * and /. The example adds 4 and 3, then displays the result.", "total = 4 + 3\nprint(total)", "What number appears in the output?", listOf("43", "7", "12"), 1, "4 + 3 equals 7, so print(total) displays 7."),
        LessonContent("Getting input", "input() asks the person running a program to type something. It returns the text they enter and stores it in the name variable.", "name = input(\"Your name: \")", "What happens when this line runs?", listOf("It asks the user to enter text and stores it in name", "It automatically prints Hello", "It adds two numbers"), 0, "input() displays the prompt and stores the entered text in name."),
        LessonContent("Making decisions", "An if statement checks a condition. In this example, age is 15 and 15 is greater than or equal to 13, so the indented print() line runs.", "age = 15\nif age >= 13:\n    print(\"Teen\")", "What does this example display?", listOf("Teen", "15", "Nothing"), 0, "The condition 15 >= 13 is true, so the program displays Teen."),
    )
    val intermediate = listOf(
        LessonContent("Print and formatting", "f-strings insert variable values into text using braces.", "name = \"Sam\"\nprint(f\"Hello, {name}!\")", "What appears when this example runs?", listOf("Hello, {name}!", "Hello, Sam!", "Sam"), 1, "The f-string replaces {name} with Sam, so the output is Hello, Sam!."),
        LessonContent("Variables and types", "Variables can refer to different data types. int() converts suitable text to an integer.", "level_text = \"8\"\nlevel = int(level_text)", "What is the type of level?", listOf("str", "int", "bool"), 1, "int() converts the text 8 into the integer 8."),
        LessonContent("Maths and remainder", "% gives the remainder after division.", "remainder = 17 % 5", "What is 17 % 5?", listOf("2", "3", "3.4"), 0, "5 goes into 17 three times, leaving 2."),
        LessonContent("Input validation", "Input is text by default. Convert it before doing numeric comparisons.", "age = int(input(\"Age: \"))", "Why use int() here?", listOf("To turn input into a number", "To print the input", "To make it a list"), 0, "int() allows numeric operations and comparisons."),
        LessonContent("Combining conditions", "and requires both conditions to be true. or requires at least one.", "if score >= 50 and lives > 0:\n    print(\"Continue\")", "When is an and condition true?", listOf("When either side is true", "When both sides are true", "When neither is true"), 1, "and is true only when both conditions are true.")
    )
    val expert = listOf(
        LessonContent("Output and expressions", "Function arguments can be expressions. Python evaluates them before calling print().", "value = 6\nprint(value ** 2)", "What is printed?", listOf("12", "36", "64"), 1, "** is exponentiation, so 6 squared is 36."),
        LessonContent("Mutable variables", "Assignment binds a name to an object. Reassignment changes what the name refers to.", "count = 3\ncount = count + 2", "What is count after both lines?", listOf("3", "5", "6"), 1, "The second line reads 3, adds 2, then stores 5."),
        LessonContent("Operator precedence", "Multiplication is evaluated before addition unless parentheses change the order.", "result = 2 + 3 * 4", "What is result?", listOf("20", "14", "24"), 1, "3 * 4 is evaluated first, then 2 is added."),
        LessonContent("Input and exceptions", "Converting arbitrary input with int() can raise ValueError if the text is not a valid integer.", "try:\n    age = int(raw_age)\nexcept ValueError:\n    print(\"Enter a whole number\")", "Which exception can int(\"hello\") raise?", listOf("ValueError", "IndexError", "KeyError"), 0, "Invalid integer text raises ValueError."),
        LessonContent("Boolean logic", "Comparisons produce booleans. not reverses a boolean value.", "ready = True\nprint(not ready)", "What does not True evaluate to?", listOf("True", "False", "None"), 1, "not reverses True to False.")
    )
    val source = when (difficulty) { "Intermediate" -> intermediate; "Expert" -> expert; else -> beginner }
    return source[(number - 1).coerceIn(0, source.lastIndex)]
}

@Composable
private fun LearnScreen(completedLessons: Int, onLessonComplete: (Int) -> Unit, onWrong: () -> Unit) {
    var selectedLesson by remember { mutableIntStateOf(0) }
    var difficulty by remember { mutableStateOf("Beginner") }
    var showDifficulty by remember { mutableStateOf(false) }
    var answered by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val lesson = if (selectedLesson > 0) lessonFor(selectedLesson, difficulty) else null

    if (selectedLesson == 0) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Python learning path", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Choose a lesson. Each one builds on the previous lesson.", color = Muted)
                Text("$completedLessons / 5 lessons completed", color = Accent, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { (completedLessons / 5f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Accent)
            }
            items(5) { index ->
                val number = index + 1
                val unlocked = number <= completedLessons + 1
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(enabled = unlocked) {
                        selectedLesson = number
                        showDifficulty = true
                        answered = false
                        feedback = null
                    },
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (number <= completedLessons) "✓" else if (unlocked) "▶" else "🔒", color = Accent, fontSize = 20.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Lesson $number", color = Muted, fontSize = 11.sp)
                            Text(listOf("Meet print()", "Variables", "Numbers and maths", "Getting input", "Making decisions")[index], fontWeight = FontWeight.Bold)
                        }
                        Text(if (number <= completedLessons) "Completed" else if (unlocked) "Start" else "Locked", color = if (unlocked) Accent else Muted, fontSize = 12.sp)
                    }
                }
            }
            item { Text("Complete a lesson correctly to unlock the next one. You can replay completed lessons.", color = Muted, fontSize = 12.sp) }
        }
    } else if (showDifficulty) {
        AlertDialog(
            onDismissRequest = { showDifficulty = false; selectedLesson = 0 },
            title = { Text("Choose your difficulty") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Beginner", "Intermediate", "Expert").forEach { level ->
                        OutlinedButton(onClick = {
                            difficulty = level
                            showDifficulty = false
                            answered = false
                            feedback = null
                        }, modifier = Modifier.fillMaxWidth()) { Text(level) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDifficulty = false; selectedLesson = 0 }) { Text("Cancel") } },
            containerColor = Panel
        )
    } else if (lesson != null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { selectedLesson = 0; answered = false; feedback = null }) { Text("← All lessons") }
            Text("Python • Lesson $selectedLesson • $difficulty", color = Accent, fontWeight = FontWeight.Bold)
            Text(lesson.title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(lesson.explanation, color = Muted)
            CardBlock {
                Text("Example", color = Muted, fontWeight = FontWeight.Bold)
                Text(lesson.example, color = Color(0xFF9FE6C0), fontSize = 15.sp)
            }
            Text("Knowledge check", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(lesson.question)
            lesson.answers.forEachIndexed { index, answer ->
                OutlinedButton(
                    onClick = {
                        if (!answered) {
                            answered = true
                            if (index == lesson.correctIndex) {
                                feedback = "Correct! " + lesson.feedback
                                onLessonComplete(selectedLesson)
                            } else {
                                feedback = "Not quite. Review the explanation and try again."
                                onWrong()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !answered
                ) { Text(answer) }
            }
            feedback?.let { Text(it, color = if (it.startsWith("Correct")) Color(0xFF9FE6C0) else Color(0xFFFFC36B)) }
            if (answered && feedback?.startsWith("Correct") == true) {
                Button(onClick = { selectedLesson = 0; answered = false; feedback = null }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedLesson < 5) "Back to lessons" else "Finish course")
                }
            } else if (answered) {
                TextButton(onClick = { answered = false; feedback = null }) { Text("Try again") }
            }
        }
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

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Achievements", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
        item { Text("Milestones earned through learning. Total: $xp XP", color = Muted) }
        item { FeatureRow("🌱", "First steps", if (completed) "Unlocked • First lesson completed" else "Locked • Complete your first lesson") }
        item { FeatureRow("⭐", "Rising coder", if (xp >= 100) "Unlocked • Earn 100 XP" else "Locked • Earn 100 XP ($xp/100)") }
        item { FeatureRow("📚", "Learning in progress", "Complete lessons to build your course progress.") }
    }
}

@Composable
private fun ProfileScreen(beginnerHelp: Boolean, onToggle: (Boolean) -> Unit, xp: Int) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Your profile", fontSize = 25.sp, fontWeight = FontWeight.Bold) }
        item { CardBlock {
            Text("CODER LEVEL", color = Muted, fontSize = 11.sp)
            Text("Level " + (xp / 100 + 1) + " • " + if (xp < 100) "New coder" else "Growing coder", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("$xp XP earned • " + (100 - (xp % 100)) + " XP to next level", color = Muted)
        } }
        item { CardBlock {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Beginner assistance", fontWeight = FontWeight.Bold)
                    Text(if (beginnerHelp) "Step-by-step hints are enabled." else "You will see shorter explanations.", color = Muted, fontSize = 12.sp)
                }
                Switch(checked = beginnerHelp, onCheckedChange = onToggle)
            }
        } }
        item { FeatureRow("🔒", "Free forever", "No subscriptions, adverts or paid features.") }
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
