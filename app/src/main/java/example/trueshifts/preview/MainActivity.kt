package example.trueshifts.preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val navy = Color(0xff0b1a40)
private val blue = Color(0xff1354ce)
private val longDate = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.UK)
private val shortDate = DateTimeFormatter.ofPattern("EEE", Locale.UK)
private enum class Scenario { Roster, Loading, Empty, Offline, Error }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xffacd7ff))
                else lightColorScheme(primary = blue, background = Color(0xfff2f7ff), onBackground = navy,
                    surface = Color.White, onSurface = navy)
            MaterialTheme(colorScheme = colors) {
                Surface(Modifier.fillMaxSize(), color = colors.background) { Today() }
            }
        }
    }
}

@Composable
private fun Today() {
    val context = LocalContext.current
    val demo = remember { DemoRatings(context.assets.open("performance.json").bufferedReader().use { it.readText() }) }
    var profile by remember { mutableStateOf(false) }
    var mode by rememberSaveable { mutableStateOf(Scenario.Roster) }
    var menu by remember { mutableStateOf(false) }
    var roster by remember { mutableStateOf<Roster?>(null) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf("") }
    fun reset(scenario: Scenario) {
        menu = false
        mode = scenario
        expanded = null
        index = 0
        message = ""
        roster = if (mode == Scenario.Roster) runCatching { fixture(context) }.getOrNull() else null
        if (mode == Scenario.Roster && roster == null) mode = Scenario.Error
    }
    LaunchedEffect(Unit) {
        if (mode == Scenario.Roster) {
            roster = runCatching { fixture(context) }.getOrNull()
            if (roster == null) mode = Scenario.Error
        }
    }
    val type = MaterialTheme.typography
    if (profile) {
        Profile(demo) { profile = false }
        return
    }
    Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.DateRange, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("True Shifts", Modifier.weight(1f), style = type.titleMedium, fontWeight = Bold)
            if (roster != null) {
                IconButton(onClick = { profile = true }) {
                    Icon(Icons.Default.AccountCircle, "My profile", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Box {
                TextButton(onClick = { menu = true }) {
                    Text("Demo")
                    Icon(Icons.Default.ArrowDropDown, null)
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    Scenario.entries.forEach { state ->
                        DropdownMenuItem(text = { Text(state.name) }, onClick = { reset(state) })
                    }
                }
            }
        }
        val data = roster
        if (data == null) {
            Text("Today", style = type.headlineLarge, fontWeight = Bold)
            Column(Modifier.fillMaxWidth().padding(vertical = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (mode) {
                    Scenario.Offline -> {
                        Text("You’re offline", style = type.titleLarge)
                        Text("Reconnect to check your latest shifts.")
                    }
                    Scenario.Error -> Text("Couldn’t load shifts", style = type.titleLarge)
                    Scenario.Empty -> Text("No shifts on this date", style = type.titleLarge)
                    else -> { CircularProgressIndicator(); Text("Loading shifts…") }
                }
                Button(onClick = { reset(Scenario.Roster) }) {
                    Text(if (mode == Scenario.Empty) "Show demo roster" else "Try again")
                }
            }
        } else {
            val day = data.today.plusDays(index.toLong())
            val jobs = data.jobs(day)
            Week(data, day) { index = it; expanded = null; message = "" }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (index == 0) "Today" else day.format(shortDate), Modifier.weight(1f),
                    style = type.headlineSmall, fontWeight = Bold)
                Text(if (jobs.size == 1) "1 shift" else "${jobs.size} shifts")
            }
            if (message.isNotEmpty()) Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            if (jobs.isEmpty()) Text("No shifts on this date", style = type.titleMedium)
            jobs.forEach { job ->
                JobCard(job, data.clients[job.clientId] ?: "Worksite", expanded == job.id,
                    { expanded = if (expanded == job.id) null else job.id }) { accept ->
                    roster = data.respond(job, accept)
                    message = if (accept) "Demo offer accepted" else "Demo offer declined"
                    expanded = null
                }
            }
            Text("Fictional roster · Changes stay in this demo", style = type.bodySmall)
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun Week(data: Roster, day: LocalDate, choose: (Int) -> Unit) {
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(navy, blue)),
        RoundedCornerShape(24.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Hi, " + data.name.substringBefore(' '), color = Color.White, style = type.headlineMedium, fontWeight = Bold)
        Text(day.format(longDate) + " · Auckland", color = Color.White, style = type.bodyMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            repeat(7) { i ->
                val date = data.today.plusDays(i.toLong())
                val active = day == date
                val ink = if (active) navy else Color.White
                val count = data.jobs(date).size
                Column(Modifier.widthIn(min = 39.dp)
                    .background(Color.White.copy(alpha = if (active) 1f else 0.1f), RoundedCornerShape(14.dp))
                    .semantics(mergeDescendants = true) {
                        selected = active
                        contentDescription = date.format(longDate) + ", $count shifts"
                    }.clickable { choose(i) }.padding(horizontal = 2.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(date.format(shortDate), color = ink, style = type.labelMedium)
                    Text(date.dayOfMonth.toString(), color = ink, style = type.titleMedium, fontWeight = Bold)
                    Box(Modifier.size(5.dp).background(if (count == 0) Color.Transparent else ink, RoundedCornerShape(50)))
                }
            }
        }
    }
}

@Composable
private fun JobCard(job: Shift, client: String, open: Boolean, toggle: () -> Unit, respond: (Boolean) -> Unit) {
    val type = MaterialTheme.typography
    val offered = job.status == "offered"
    Surface(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(job.time, Modifier.weight(1f), style = type.titleMedium, fontWeight = Bold,
                    color = MaterialTheme.colorScheme.primary)
                Text(if (offered) "Offer" else "Confirmed", Modifier.widthIn(max = 128.dp)
                    .background(if (offered) Color(0xffffedb1) else Color(0xffd2f7e5), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp), style = type.labelMedium, fontWeight = Bold,
                    color = if (offered) Color(0xff703900) else Color(0xff00573d))
            }
            Text(client, style = type.titleLarge, fontWeight = Bold)
            Text(job.role)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(job.location, style = type.bodyMedium)
            }
            HorizontalDivider()
            TextButton(onClick = toggle, modifier = Modifier.fillMaxWidth().semantics {
                stateDescription = if (open) "Expanded" else "Collapsed"
            }, contentPadding = PaddingValues(0.dp)) {
                Text("Site instructions", Modifier.weight(1f), style = type.titleMedium)
                Icon(if (open) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null)
            }
            if (open) Text(job.notes)
            if (offered) {
                Button(onClick = { respond(true) }) { Text("Accept demo offer") }
                OutlinedButton(onClick = { respond(false) }) { Text("Decline demo offer") }
            }
        }
    }
}
