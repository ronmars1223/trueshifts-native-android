package example.trueshifts.preview

import androidx.compose.runtime.*
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

data class Rating(
    val id: String, val date: LocalDate, val client: String, val site: String,
    val role: String, val score: Int, val comment: String, val concern: String,
    val decision: String, val response: String
) {
    val label get(): String {
        val meaning = listOf("Unsatisfactory", "Needs improvement", "Meets expectations", "Good", "Excellent")
        return "$score " + (if (score == 1) "star" else "stars") + " · " + meaning[score - 1]
    }
    val outcome get() = when {
        decision == "exclude" -> "Excluded from averages"
        decision == "retain" -> "Rating retained"
        concern.isNotEmpty() -> "Under review"
        else -> null
    }
}

data class PerformanceSnapshot(val today: LocalDate, val name: String, val history: List<Rating>) {
    val counted = history.filter { it.decision != "exclude" }
    val recent = counted.filter { it.date in today.minusDays(29)..today }

    companion object {
        fun mean(rows: List<Rating>): String = if (rows.isEmpty()) "No ratings"
            else BigDecimal(rows.map { it.score }.average()).setScale(1, RoundingMode.HALF_UP).toPlainString()

        // Only allow fields returned by the worker projection. Never retain the raw JSON.
        fun decode(json: String, expected: String): PerformanceSnapshot {
            val data = JSONObject(json)
            val workers = data.getJSONArray("workers")
            require(workers.length() == 1 && workers.getJSONObject(0).getString("id") == expected)
            val ratings = data.getJSONArray("performance")
            val rows = (0 until ratings.length()).mapNotNull { i ->
                val row = ratings.getJSONObject(i)
                val score = row.optInt("score", 0)
                if (score !in 1..5) return@mapNotNull null
                fun text(key: String) = if (row.isNull(key)) "" else row.getString(key)
                Rating(row.getString("id"), LocalDate.parse(row.getString("date")), row.getString("client"),
                    row.getString("site"), row.getString("role"), score, text("comment"),
                    text("concern"), text("decision"), text("response"))
            }
            return PerformanceSnapshot(LocalDate.parse(data.getString("today")),
                workers.getJSONObject(0).getString("name"), rows.sortedByDescending { it.date })
        }
    }
}

fun validConcern(input: String) = input.isNotBlank() && input.length <= 600

// The caller supplies a transport bound to one verified worker session.
data class Reply(val status: Int, val body: String = "")
typealias WorkerRequest = suspend (method: String, path: String, json: String?) -> Reply

class PerformanceStore {
    var snapshot by mutableStateOf<PerformanceSnapshot?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var notice by mutableStateOf("")
        private set
    var selection by mutableStateOf<Rating?>(null)
    var draft by mutableStateOf("")
    private var generation = 0L
    private var worker: String? = null
    private var request: WorkerRequest? = null

    fun closeReview() { selection = null; draft = "" }
    fun clear() {
        generation++
        worker = null
        request = null
        snapshot = null
        busy = false
        notice = ""
        closeReview()
    }

    suspend fun connect(id: String, send: WorkerRequest) {
        clear()
        worker = id
        request = send
        refresh()
    }

    private suspend fun safeSend(send: WorkerRequest, method: String, path: String, body: String? = null): Reply {
        return try { send(method, path, body) }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { Reply(0) }
    }

    private fun apply(reply: Reply) {
        val id = worker ?: return
        if (reply.status != 200) {
            if (reply.status in listOf(401, 403)) clear()
            snapshot = null
            notice = "Can’t verify this profile. Reconnect to refresh."
            return
        }
        try { snapshot = PerformanceSnapshot.decode(reply.body, id) }
        catch (_: Exception) {
            clear()
            notice = "Profile unavailable. Sign in again."
        }
    }

    suspend fun refresh() {
        val send = request ?: return
        if (busy) return
        val key = generation
        busy = true
        notice = ""
        try {
            val reply = safeSend(send, "GET", "/api/workspace")
            if (key == generation) apply(reply)
        } finally { if (key == generation) busy = false }
    }

    suspend fun submit() {
        val send = request ?: return
        val row = selection ?: return
        if (busy || !validConcern(draft) ||
            snapshot?.history?.any { it.id == row.id && it.outcome == null } != true) return
        val key = generation
        val json = JSONObject().put("id", row.id).put("concern", draft.trim()).toString()
        busy = true
        try {
            val reply = safeSend(send, "POST", "/api/ratings/concern", json)
            if (key != generation) return
            closeReview()
            // Resolve conflicts and uncertain delivery with a read. Never auto-retry a POST.
            val latest = if (reply.status in listOf(200, 401, 403)) reply
                else safeSend(send, "GET", "/api/workspace")
            if (key != generation) return
            apply(latest)
            val updated = snapshot ?: return
            notice = when {
                updated.history.find { it.id == row.id }?.outcome == null ->
                    "Delivery unconfirmed. Check the rating before trying again."
                reply.status == 200 -> "Concern submitted for review."
                else -> "Updated from the latest rating history."
            }
        } finally { if (key == generation) busy = false }
    }
}

// Preview-only server. Its worker switcher has no authority over real accounts.
class DemoRatings(fixture: String) {
    private val records = JSONArray(fixture).let { rows ->
        List(rows.length()) { rows.getJSONObject(it) }.associateBy {
            it.getJSONArray("workers").getJSONObject(0).getString("id")
        }
    }
    val workers = records.mapValues { it.value.getJSONArray("workers").getJSONObject(0).getString("name") }

    fun session(worker: String): WorkerRequest = session@{ method, path, body ->
        val data = records[worker] ?: return@session Reply(403)
        when (method to path) {
            "GET" to "/api/workspace" -> Unit
            "POST" to "/api/ratings/concern" -> {
                val fields = JSONObject(requireNotNull(body))
                val items = data.getJSONArray("performance")
                val row = (0 until items.length()).map { items.getJSONObject(it) }
                    .find { it.getString("id") == fields.getString("id") } ?: return@session Reply(404)
                if (row.optString("concern").isNotEmpty()) return@session Reply(409)
                val text = fields.getString("concern")
                if (!validConcern(text)) return@session Reply(400)
                row.put("concern", text.trim())
            }
            else -> return@session Reply(404)
        }
        Reply(200, data.toString())
    }
}
