package example.trueshifts.preview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun Profile(demo: DemoRatings, exit: () -> Unit) {
    val store = remember { PerformanceStore() }
    val scope = rememberCoroutineScope()
    var worker by remember { mutableStateOf<String?>("w1") }
    var menu by remember { mutableStateOf(false) }
    val type = MaterialTheme.typography
    val rating = store.selection
    fun back() {
        if (!store.busy) {
            if (rating == null) exit() else store.closeReview()
        }
    }
    BackHandler { back() }
    DisposableEffect(Unit) { onDispose { store.clear() } }
    LaunchedEffect(worker) { worker?.let { store.connect(it, demo.session(it)) } }
    Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { back() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
            }
            Text(if (rating == null) "My profile" else "Raise a concern",
                Modifier.weight(1f), style = type.titleLarge, fontWeight = Bold)
            if (rating == null && worker != null) {
                IconButton(enabled = !store.busy, onClick = {
                    worker?.let { scope.launch { store.connect(it, demo.session(it)) } }
                }) { Icon(Icons.Default.Refresh, "Refresh ratings") }
            }
        }
        if (rating != null) {
            ReviewForm(rating, store) { scope.launch { store.submit() } }
            return@Column
        }
        Box {
            TextButton(onClick = { menu = true }, modifier = Modifier.semantics { contentDescription = "Demo worker" }) {
                Icon(Icons.Default.AccountCircle, null)
                Text("  Demo · " + (store.snapshot?.name ?: "Select worker"))
                Icon(Icons.Default.ArrowDropDown, null)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                demo.workers.forEach { (id, name) ->
                    DropdownMenuItem(text = { Text(name) }, enabled = worker != id, onClick = {
                        menu = false
                        store.clear()
                        worker = id
                    })
                }
                if (worker != null) DropdownMenuItem(text = { Text("Sign out of demo") }, onClick = {
                    menu = false
                    store.clear()
                    worker = null
                })
            }
        }
        val data = store.snapshot
        when {
            worker == null -> Text("Signed out", style = type.headlineMedium)
            data != null -> key(worker) { PerformancePanel(data, store) }
            store.busy -> CircularProgressIndicator()
            else -> Text(store.notice)
        }
    }
}

@Composable
private fun PerformancePanel(data: PerformanceSnapshot, store: PerformanceStore) {
    val type = MaterialTheme.typography
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Shift performance", Modifier.semantics { heading() }, style = type.headlineMedium, fontWeight = Bold)
        BoxWithConstraints(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(
            Color(0xff0b1a40), Color(0xff1354ce))), RoundedCornerShape(22.dp)).padding(18.dp)) {
            if (maxWidth.value / androidx.compose.ui.platform.LocalDensity.current.fontScale < 255) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Metric("Overall", data.counted)
                    Metric("Last 30 days", data.recent)
                }
            } else Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Metric("Overall", data.counted)
                VerticalDivider(Modifier.height(90.dp), color = Color.White.copy(alpha = .35f))
                Metric("Last 30 days", data.recent)
            }
        }
        Text("Only assessed shifts count. A rating stays in your average until the agency excludes it.",
            style = type.bodySmall)
        if (store.notice.isNotBlank()) Text(store.notice, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        if (data.history.isEmpty()) {
            Text("No ratings yet", style = type.titleLarge, fontWeight = Bold)
            Text("Feedback will appear here after a shift is rated.")
        } else Text("Rating history and feedback", Modifier.semantics { heading() }, style = type.titleMedium, fontWeight = Bold)
        for (row in data.history) {
            Surface(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RatingDescription(row)
                    val outcome = row.outcome
                    if (outcome == null) {
                        OutlinedButton(enabled = !store.busy, onClick = {
                            store.draft = ""
                            store.selection = row
                        }) { Text("Raise a concern") }
                    } else {
                        HorizontalDivider()
                        Text(outcome, fontWeight = Bold)
                        if (row.concern.isNotEmpty()) Text(row.concern)
                        if (row.response.isNotEmpty()) {
                            Text("Agency response", style = type.titleSmall, fontWeight = Bold)
                            Text(row.response)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, rows: List<Rating>) {
    val type = MaterialTheme.typography
    Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = type.labelLarge, color = Color.White)
        if (rows.isEmpty()) Text("No ratings", style = type.titleMedium, color = Color.White)
        else Row(verticalAlignment = Alignment.CenterVertically) {
            Text(PerformanceSnapshot.mean(rows), style = type.headlineLarge, fontWeight = Bold, color = Color.White)
            Text(" / 5", color = Color.White, fontWeight = Bold)
        }
        Text(if (rows.size == 1) "1 rated shift" else "${rows.size} rated shifts", style = type.bodySmall, color = Color.White)
    }
}

@Composable
private fun RatingDescription(row: Rating) {
    val type = MaterialTheme.typography
    Text(row.date.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.UK)), style = type.bodySmall)
    Text(row.client, style = type.titleLarge, fontWeight = Bold)
    Text(row.site + " · " + row.role, style = type.bodyMedium)
    Row {
        repeat(5) { i ->
            Icon(Icons.Default.Star, null, Modifier.size(19.dp),
                tint = if (i < row.score) Color(0xffed9908) else Color.Gray.copy(alpha = .3f))
        }
    }
    Text(row.label, style = type.titleMedium, fontWeight = Bold)
    if (row.comment.isNotEmpty()) Text(row.comment, style = type.bodyMedium)
}

@Composable
private fun ReviewForm(row: Rating, store: PerformanceStore, send: () -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RatingDescription(row)
        HorizontalDivider()
        Text("What should your agency review?", fontWeight = Bold)
        OutlinedTextField(value = store.draft, onValueChange = { store.draft = it },
            label = { Text("Describe your concern") }, enabled = !store.busy,
            modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 8,
            isError = store.draft.length > 600)
        Text("${store.draft.length} / 600 · One concern per rating", style = MaterialTheme.typography.bodySmall)
        Text("Demo only. Nothing will be sent to the agency.", style = MaterialTheme.typography.bodySmall)
        Button(onClick = send, enabled = !store.busy && validConcern(store.draft)) { Text("Submit demo concern") }
    }
}
