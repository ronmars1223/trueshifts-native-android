package example.trueshifts.preview

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

fun fixture(context: Context): Roster {
    val data = context.assets.open("demo.json").bufferedReader().use { JSONObject(it.readText()) }
    fun rows(key: String) = data.getJSONArray(key).let { items ->
        List(items.length()) { items.getJSONObject(it) }
    }
    val worker = rows("workers").single()
    return Roster(
        LocalDate.parse(data.getString("today")), worker.getString("id"), worker.getString("name"),
        rows("clients").associate { it.getString("id") to it.getString("name") },
        rows("shifts").map {
            Shift(it.getString("id"), it.getString("workerId"), it.getString("clientId"),
                LocalDate.parse(it.getString("date")), it.getString("start"), it.getString("end"),
                it.getString("role"), it.getString("location"), it.getString("notes"),
                it.getString("status"), if (it.has("offerId")) it.getString("offerId") else null)
        }
    )
}
