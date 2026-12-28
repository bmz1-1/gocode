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
import java.time.LocalDate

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
    var completedLessons by remember { mutableIntStateOf(prefs.getInt("completed_questions", 0)) }
    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 0)) }
    var beginnerHelp by remember { mutableStateOf(prefs.getBoolean("beginner_help", true)) }
    var dailyCount by remember { mutableIntStateOf(prefs.getInt("daily_count", 0)) }
    var dailyGoal by remember { mutableIntStateOf(prefs.getInt("daily_goal", 5)) }
    var streak by remember { mutableIntStateOf(prefs.getInt("streak", 0)) }
    var lastActiveDate by remember { mutableStateOf(prefs.getString("last_active_date", "") ?: "") }

    fun recordDailyProgress() {
        val today = LocalDate.now().toString()
        if (lastActiveDate != today) {
            streak = if (lastActiveDate == LocalDate.now().minusDays(1).toString()) streak + 1 else 1
            lastActiveDate = today
            dailyCount = 0
        }
        dailyCount += 1
    }

    LaunchedEffect(lives, giftHandled, completed, completedLessons, xp, beginnerHelp, dailyCount, dailyGoal, streak, lastActiveDate) {
        prefs.edit().putInt("lives", lives).putBoolean("gift_handled", giftHandled)
            .putBoolean("lesson_one_done", completed).putInt("completed_lessons", completedLessons).putInt("completed_questions", completedLessons).putInt("xp", xp)
            .putBoolean("beginner_help", beginnerHelp).putInt("daily_count", dailyCount).putInt("daily_goal", dailyGoal)
            .putInt("streak", streak).putString("last_active_date", lastActiveDate).apply()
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
                    "Home" -> HomeScreen({ tab = "Learn" }, { tab = "Code" }, completedLessons, xp, dailyCount, dailyGoal, streak, { dailyGoal = it })
                    "Learn" -> LearnScreen(completedQuestions = completedLessons, onQuestionComplete = { completedLessons += 1; completed = true; xp += 5; recordDailyProgress() }, onWrong = { if (lives > 0) lives-- })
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
private fun HomeScreen(onLearn: () -> Unit, onCode: () -> Unit, completedLessons: Int, xp: Int, dailyCount: Int, dailyGoal: Int, streak: Int, onGoalChange: (Int) -> Unit) {
    var selectedCourse by remember { mutableStateOf<String?>(null) }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Your coding journey", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Small steps. Real skills. Your next project starts here.", color = Muted) }
        item { CardBlock {
            Text("YOUR PROGRESS", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(if (completedLessons > 0) "$completedLessons questions completed" else "Ready to begin?", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("$xp XP • Level " + (xp / 100 + 1), color = Accent, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (completedLessons / 60f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Accent)
            Text(if (completedLessons > 0) "Your next lesson is ready when you are." else "Complete your first lesson to start tracking progress.", color = Muted)
        } }
        item { CardBlock {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("DAILY CODING GOAL", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("$dailyCount / $dailyGoal questions", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("🔥 $streak day streak", color = Color(0xFFFFC36B), fontWeight = FontWeight.Bold)
                    Text("Keep your practice consistent", color = Muted, fontSize = 10.sp)
                }
            }
            LinearProgressIndicator(progress = { (dailyCount.toFloat() / dailyGoal).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Accent)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 5, 10).forEach { goal ->
                    FilterChip(selected = dailyGoal == goal, onClick = { onGoalChange(goal) }, label = { Text("$goal / day") })
                }
            }
            Text(if (dailyCount >= dailyGoal) "Daily goal complete. Great work!" else "A few focused questions each day add up.", color = Muted, fontSize = 12.sp)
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
private data class PythonSection(val name: String, val subtitle: String, val lessons: List<LessonContent>)
private fun q(t:String,e:String,x:String,p:String,a:String,b:String,c:String,k:Int,f:String) =
    LessonContent(t,e,x,p,listOf(a,b,c),k,f)

private val pythonSections = listOf(
 PythonSection("Newbie — The Python's Tail","The building blocks: your first commands and how Python reads code.",listOf(
 q("Your first command","print() displays information in the output.","print(\"Hello!\")","What text appears?","Hello!","print(Hello!)","Nothing",0,"The text inside the quotes is displayed."),
 q("Text needs quotes","Text values are written inside quotation marks.","print(\"Python\")","Which part is the text value?","\"Python\"","print","()",0,"Python is the string between the quotation marks."),
 q("Uppercase matters","Python names are case-sensitive.","print(\"Hi\")","Which spelling is the built-in command?","PRINT","print","Print",1,"The built-in function is written in lowercase: print."),
 q("Run in order","Python normally runs statements from top to bottom.","print(\"First\")\nprint(\"Second\")","Which word appears first?","Second","First","Both together",1,"The first print statement runs before the second."),
 q("Comments","A # starts a comment that Python ignores when running the program.","# Say hello\nprint(\"Hello\")","What does the line starting with # do?","Displays a hashtag","Creates a variable","Adds a comment",2,"The # line is a comment for people reading the code."),
 q("Spaces in text","Spaces inside quotation marks are part of the text.","print(\"Hello there\")","What is displayed?","Hellothere","Hello there","Hello  there",1,"The single space inside the quotes is preserved."),
 q("Print a number","print() can display numbers as well as text.","print(12)","What appears in the output?","\"12\"","twelve","12",2,"The number 12 is displayed."),
 q("Add numbers","The + operator adds numbers.","print(2 + 3)","What is the result?","23","5","6",1,"2 plus 3 equals 5."),
 q("A name for a value","A variable stores a value under a name.","score = 10\nprint(score)","What appears?","score","10","0",1,"score refers to the value 10."),
 q("Your first mini-program","You can combine variables and print() in a short program.","pet = \"cat\"\nprint(pet)","What does this program display?","pet","cat","print(pet)",1,"The variable pet stores the text cat.")
 )),
 PythonSection("Beginner — First Steps","Build confidence with variables, types, input and calculations.",listOf(
 q("Changing a variable","A new assignment replaces the value a variable refers to.","coins = 4\ncoins = 9\nprint(coins)","What is displayed?","4","9","13",1,"The second assignment changes coins to 9."),
 q("Joining text","The + operator joins strings together.","first = \"Go\"\nlast = \"Code\"\nprint(first + last)","What is displayed?","Go Code","GoCode","firstlast",1,"Joining strings does not add a space automatically."),
 q("Booleans","True and False are Boolean values.","is_ready = True","What type of value is True?","String","Boolean","Integer",1,"True is a Boolean value."),
 q("Value types","type() reports the type of a value.","print(type(7))","Which type does 7 have?","str","bool","int",2,"A whole number such as 7 is an int."),
 q("Convert text to a number","int() converts suitable numeric text into an integer.","age = int(\"14\")","What type is age?","int","str","bool",0,"int() converts the string 14 into the integer 14."),
 q("Get user input","input() returns what the user types as text.","name = input(\"Name: \")","What does input() return?","Always a number","The text entered","The variable name",1,"The entered response is returned as a string."),
 q("Rounding numbers","round() rounds a number to the nearest whole number by default.","print(round(4.6))","What is displayed?","4","5","4.6",1,"4.6 rounds to 5."),
 q("Division","The / operator performs normal division.","print(8 / 2)","What is displayed?","4","4.0","82",1,"Normal division returns 4.0 here."),
 q("Remainder","% gives the remainder after division.","print(10 % 3)","What is displayed?","3","1","0",1,"Three fits into ten three times, leaving 1."),
 q("String length","len() returns the number of characters in a string.","print(len(\"Python\"))","What number is displayed?","5","6","7",1,"Python has six characters.")
 )),
 PythonSection("Know Some — Getting Comfortable","Use decisions, loops, lists and functions to build useful programs.",listOf(
 q("An if statement","if runs its indented block when its condition is true.","if 5 > 3:\n    print(\"Yes\")","What is displayed?","No","Yes","5 > 3",1,"5 is greater than 3, so the block runs."),
 q("An else branch","else runs when the matching if condition is false.","if 2 > 5:\n    print(\"A\")\nelse:\n    print(\"B\")","What is displayed?","A","B","Nothing",1,"2 > 5 is false, so else runs."),
 q("Compare equality","== checks equality; = assigns a value.","print(4 == 4)","What is displayed?","True","False","4",0,"Both sides are equal, so the comparison is True."),
 q("A for loop","for repeats a block for each item in a sequence.","for n in range(3):\n    print(n)","Which numbers are printed?","1, 2, 3","0, 1, 2","0, 1, 2, 3",1,"range(3) produces 0, 1 and 2."),
 q("A while loop","while repeats as long as its condition remains true.","count = 0\nwhile count < 2:\n    count += 1","How many times does the loop run?","1","2","3",1,"It runs for count 0 and 1, then stops at 2."),
 q("Lists","A list stores multiple values in order.","pets = [\"cat\", \"dog\"]","How many items are in pets?","1","2","3",1,"The list contains cat and dog."),
 q("List positions","Python list indexes start at zero.","colours = [\"red\", \"blue\"]\nprint(colours[0])","What is displayed?","blue","red","0",1,"Index 0 refers to the first item, red."),
 q("Add to a list","append() adds one item to the end of a list.","items = [1, 2]\nitems.append(3)","What is the list afterwards?","[1, 2]","[3, 1, 2]","[1, 2, 3]",2,"append(3) adds 3 at the end."),
 q("Define a function","def begins a function definition.","def greet():\n    print(\"Hi\")","Which keyword defines the function?","func","def","make",1,"Python uses def to define a function."),
 q("Call a function","A function runs when you call it by name with parentheses.","def greet():\n    print(\"Hi\")\ngreet()","What is displayed?","greet","Hi","Nothing",1,"The final line calls greet(), so its print statement runs.")
 )),
 PythonSection("Intermediate — Problem Solver","Organise data, handle errors and write reusable code.",listOf(
 q("Dictionary keys","A dictionary stores values associated with keys.","user = {\"name\": \"Mia\"}\nprint(user[\"name\"])","What is displayed?","name","Mia","user",1,"The key name maps to the value Mia."),
 q("Loop through a list","A for loop visits each list item in order.","for fruit in [\"pear\", \"plum\"]:\n    print(fruit)","What is printed second?","pear","plum","fruit",1,"plum is the second item."),
 q("Use continue","continue skips the rest of the current loop iteration.","for n in range(3):\n    if n == 1:\n        continue\n    print(n)","Which values are printed?","0 and 2","0, 1 and 2","1 only",0,"The iteration for 1 is skipped."),
 q("Use break","break exits the nearest loop immediately.","for n in range(5):\n    if n == 2:\n        break\n    print(n)","What is the last value printed?","1","2","4",0,"The loop stops at 2 before printing it."),
 q("Default parameters","A default parameter is used when the caller leaves that argument out.","def greet(name=\"Coder\"):\n    print(name)\ngreet()","What is displayed?","name","Coder","Nothing",1,"The default value Coder is used."),
 q("Return values","return sends a value back to the caller.","def double(n):\n    return n * 2\nprint(double(4))","What is displayed?","4","6","8",2,"double(4) returns 8."),
 q("Handle an error","try and except let a program respond to an exception.","try:\n    number = int(\"cat\")\nexcept ValueError:\n    print(\"Invalid\")","Which message is displayed?","Invalid","cat","ValueError",0,"int(\"cat\") raises ValueError, which the except block handles."),
 q("Read a file safely","with manages a file resource and closes it when the block ends.","with open(\"notes.txt\") as file:\n    text = file.read()","What does with help manage?","The file resource","The screen brightness","The Python version",0,"The with statement manages the file context and cleanup."),
 q("Import a module","import makes a module's functionality available.","import math\nprint(math.sqrt(9))","What is displayed?","6","3.0","9",1,"The square root of 9 is 3.0."),
 q("List comprehension","A list comprehension creates a list from an iterable and an expression.","squares = [n * n for n in range(3)]","What is squares?","[0, 1, 4]","[1, 4, 9]","[0, 1, 2]",0,"The values 0, 1 and 2 are squared.")
 )),
 PythonSection("Expert — Python Power","Explore iteration, scope, generators and advanced language behaviour.",listOf(
 q("Enumerate","enumerate() provides an index alongside each item.","for i, name in enumerate([\"A\", \"B\"]):\n    print(i, name)","What index is paired with B?","0","1","2",1,"The second item has index 1."),
 q("Zip","zip() combines items from iterables position by position.","pairs = list(zip([1, 2], [\"a\", \"b\"]))","How many pairs are created?","1","2","4",1,"There are two matching positions, so two pairs are created."),
 q("Sets","A set stores unique values and removes duplicates.","values = {2, 2, 3}","How many distinct values are in values?","1","2","3",1,"The duplicate 2 is stored only once."),
 q("Tuple basics","A tuple is an ordered sequence that cannot be changed in place.","point = (3, 4)","Which description fits point?","A mutable list","An immutable tuple","A dictionary",1,"Parentheses with comma-separated values create a tuple here."),
 q("Lambda","lambda creates a small anonymous function expression.","triple = lambda n: n * 3\nprint(triple(4))","What is displayed?","7","12","16",1,"The lambda multiplies 4 by 3."),
 q("Variable scope","A local variable defined inside a function is normally local to that function.","def show():\n    message = \"Hi\"\n    print(message)","Where is message defined?","Inside show()","At module level","Inside print()",0,"message is assigned inside the function body."),
 q("Finally blocks","A finally block runs as the try statement exits.","try:\n    print(\"Work\")\nfinally:\n    print(\"Done\")","Which statement is true about finally?","It only runs after errors","It runs as the try exits","It prevents all errors",1,"finally runs when the try statement exits, including after an exception."),
 q("Generators","yield produces a value from a generator and pauses its execution.","def numbers():\n    yield 1\n    yield 2","What does yield produce here?","Generated values","A dictionary","A syntax error",0,"Each yield provides the next value as the generator is iterated."),
 q("Sort with a key","sorted() can use key to calculate the value used for ordering.","words = [\"pear\", \"fig\", \"banana\"]\nprint(sorted(words, key=len)[0])","Which word comes first?","banana","pear","fig",2,"Sorting by length puts the three-letter word fig first."),
 q("Object equality","== checks value equality, while is checks object identity.","a = [1]\nb = [1]\nprint(a == b)","What is displayed?","True","False","None",0,"The lists have equal contents, so == is True.")
 )),
 PythonSection("Mastery — Think Like a Programmer","Combine core Python skills to solve larger problems.",listOf(
 q("Nested loops","A nested loop is a loop inside another loop.","for row in range(2):\n    for col in range(3):\n        print(row, col)","How many times does print run?","2","3","6",2,"The outer loop runs twice and the inner loop runs three times each time: 2 × 3 = 6."),
 q("Dictionary update","Assigning to an existing dictionary key replaces its value.","scores = {\"Ada\": 8}\nscores[\"Ada\"] = 10","What is scores[\"Ada\"] now?","8","10","None",1,"The assignment updates the value stored under the Ada key."),
 q("Set membership","The in operator checks whether a value is present in a collection.","allowed = {\"red\", \"blue\"}\nprint(\"red\" in allowed)","What is displayed?","True","False","red",0,"red is one of the values in the set."),
 q("String formatting","An f-string inserts expressions inside curly braces.","name = \"Sam\"\nprint(f\"Hi {name}!\")","What is displayed?","Hi name!","Hi Sam!","Hi {name}!",1,"The expression inside the braces is replaced with the value of name."),
 q("Slice a list","A slice selects part of a sequence; the ending index is excluded.","values = [10, 20, 30, 40]\nprint(values[1:3])","What is displayed?","[10, 20]","[20, 30]","[20, 30, 40]",1,"The slice starts at index 1 and stops before index 3."),
 q("Check for a key","The in operator can test whether a key exists in a dictionary.","person = {\"name\": \"Kai\"}\nprint(\"age\" in person)","What is displayed?","True","False","age",1,"The dictionary has a name key but no age key."),
 q("Use any","any() returns True if at least one item in an iterable is truthy.","print(any([False, False, True]))","What is displayed?","True","False","None",0,"At least one item is True, so any() returns True."),
 q("Use all","all() returns True only when every item in an iterable is truthy.","print(all([True, True, False]))","What is displayed?","True","False","0",1,"One item is False, so all() returns False."),
 q("Sort without changing","sorted() returns a new sorted list and leaves the original iterable unchanged.","numbers = [3, 1, 2]\nresult = sorted(numbers)","What is numbers still equal to?","[1, 2, 3]","[3, 1, 2]","[2, 1, 3]",1,"sorted() creates a new list; it does not change numbers."),
 q("Choose the right tool","A function is useful when you need to reuse a named set of instructions.","def area(width, height):\n    return width * height","What does area(3, 4) return?","7","12","34",1,"The function multiplies width by height: 3 × 4 = 12.")
 ))
)

@Composable
private fun LearnScreen(completedQuestions: Int, onQuestionComplete: () -> Unit, onWrong: () -> Unit) {
    var selectedSection by remember { mutableIntStateOf(-1) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var reviewingSkipped by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }
    val skipped = remember { mutableStateListOf<Int>() }
    val section = pythonSections.getOrNull(selectedSection)
    val lesson = section?.lessons?.getOrNull(questionIndex)

    if (section == null) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Python learning path", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("60 small steps. Every section builds on the last.", color = Muted)
                Text(completedQuestions.toString() + " / 60 questions completed", color = Accent, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { (completedQuestions / 60f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth(), color = Accent)
            }
            items(pythonSections.size) { index ->
                val start = index * 10
                val unlocked = completedQuestions >= start
                val done = completedQuestions >= start + 10
                Card(modifier = Modifier.fillMaxWidth().clickable(enabled = unlocked) {
                    selectedSection = index
                    questionIndex = (completedQuestions - start).coerceIn(0, 9)
                    skipped.clear()
                    reviewingSkipped = false
                    answered = false
                    feedback = null
                }, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (done) "✓" else if (unlocked) "▶" else "🔒", color = Accent)
                            Spacer(Modifier.width(10.dp))
                            Text(pythonSections[index].name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(if (done) "Complete" else if (unlocked) "Start" else "Locked", color = Muted, fontSize = 12.sp)
                        }
                        Text(pythonSections[index].subtitle, color = Muted, fontSize = 12.sp)
                        Text((completedQuestions - start).coerceIn(0, 10).toString() + " / 10 questions", color = Accent, fontSize = 12.sp)
                    }
                }
            }
            item { Text("Skipped questions return in a review queue. You must answer every question to unlock the next section.", color = Muted, fontSize = 12.sp) }
        }
    } else if (lesson != null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { selectedSection = -1; answered = false; feedback = null }) { Text("← All sections") }
            Text(section.name + " • Question " + (questionIndex + 1) + " of 10", color = Accent, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (questionIndex + 1) / 10f }, modifier = Modifier.fillMaxWidth(), color = Accent)
            Text(lesson.title, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(lesson.explanation, color = Muted)
            CardBlock {
                Text("Example", color = Muted, fontWeight = FontWeight.Bold)
                Text(lesson.example, color = Color(0xFF9FE6C0), fontSize = 15.sp)
            }
            Text("Your turn", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(lesson.question)
            lesson.answers.forEachIndexed { index, answer ->
                OutlinedButton(onClick = {
                    if (!answered) {
                        answered = true
                        if (index == lesson.correctIndex) {
                            feedback = "Correct! " + lesson.feedback
                            skipped.remove(questionIndex)
                            onQuestionComplete()
                        } else {
                            feedback = "Not quite. " + lesson.feedback
                            onWrong()
                        }
                    }
                }, modifier = Modifier.fillMaxWidth(), enabled = !answered) { Text(answer) }
            }
            feedback?.let { Text(it, color = if (it.startsWith("Correct")) Color(0xFF9FE6C0) else Color(0xFFFFC36B)) }
            if (answered && feedback?.startsWith("Correct") == true) {
                Button(onClick = {
                    answered = false
                    feedback = null
                    if (reviewingSkipped) {
                        if (skipped.isNotEmpty()) questionIndex = skipped.removeAt(0)
                        else { selectedSection = -1; reviewingSkipped = false }
                    } else if (questionIndex < 9) questionIndex++
                    else if (skipped.isNotEmpty()) { reviewingSkipped = true; questionIndex = skipped.removeAt(0) }
                    else selectedSection = -1
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (questionIndex == 9 && skipped.isEmpty()) "Finish section" else "Next question")
                }
            } else if (answered) {
                TextButton(onClick = { answered = false; feedback = null }) { Text("Try again") }
            }
            TextButton(onClick = {
                if (!skipped.contains(questionIndex)) skipped.add(questionIndex)
                answered = false
                feedback = null
                if (reviewingSkipped) {
                    if (skipped.isNotEmpty()) questionIndex = skipped.removeAt(0)
                    else questionIndex = questionIndex
                } else if (questionIndex < 9) questionIndex++
                else { reviewingSkipped = true; questionIndex = skipped.removeAt(0) }
            }, enabled = !answered) { Text("Skip for now — ask me again later") }
            if (skipped.isNotEmpty()) Text(skipped.size.toString() + " question(s) waiting in your review queue.", color = Muted, fontSize = 12.sp)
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
