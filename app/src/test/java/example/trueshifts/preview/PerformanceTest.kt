package example.trueshifts.preview

import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class PerformanceTest {
    private val demo = DemoRatings(File("src/main/assets/performance.json").readText())

    @Test fun lateReplyAndPrivateFields() = runBlocking {
        val store = PerformanceStore()
        store.connect("w1") { method, path, json ->
            val stale = demo.session("w1")(method, path, json)
            store.connect("w2", demo.session("w2"))
            stale
        }
        assertEquals(listOf("b1"), store.snapshot?.history?.map { it.id })
        val data = JSONObject(demo.session("w1")("GET", "/api/workspace", null).body)
        data.getJSONArray("performance").getJSONObject(0)
            .put("managementNote", "staff-only").put("author", "supervisor-only")
        val visible = PerformanceSnapshot.decode(data.toString(), "w1").history.first().toString()
        assertFalse(visible.contains("staff-only"))
        assertFalse(visible.contains("supervisor-only"))
        store.connect("w2") { _,_,_ -> Reply(401) }
        assertNull(store.snapshot)
    }

    @Test fun labelsAndDates() = runBlocking {
        val store = PerformanceStore()
        store.connect("w1", demo.session("w1"))
        val data = requireNotNull(store.snapshot)
        assertEquals(listOf("a1","a2","a3","a4","a5"), data.history.map { it.id })
        assertEquals(listOf("a1","a2","a4"), data.recent.map { it.id })
        assertEquals(4, data.counted.size)
        assertEquals("4.0", PerformanceSnapshot.mean(data.recent))
        assertEquals("3.5", PerformanceSnapshot.mean(data.counted))
        assertEquals(listOf(null,null,"Excluded from averages","Rating retained","Under review"), data.history.map { it.outcome })
        assertEquals(listOf("5 stars · Excellent","4 stars · Good","1 star · Unsatisfactory",
            "3 stars · Meets expectations","2 stars · Needs improvement"), data.history.map { it.label })
        assertFalse(validConcern("  "))
        assertTrue(validConcern("🙂".repeat(300)))
        assertFalse(validConcern("🙂".repeat(301)))
    }

    @Test fun isolationAndDuplicates() = runBlocking {
        val store = PerformanceStore()
        val request = demo.session("w1")
        val payload = """{"id":"a1","concern":"Check shift"}"""
        assertEquals(404, demo.session("w2")("POST","/api/ratings/concern",payload).status)
        store.connect("w1", request)
        store.selection = store.snapshot?.history?.first()
        store.draft = "Check shift"
        store.submit()
        assertEquals("Under review", store.snapshot?.history?.first()?.outcome)
        assertEquals(409, request("POST","/api/ratings/concern",payload).status)
        store.draft = "Private"
        store.connect("w2", demo.session("w2"))
        assertEquals(listOf("b1"),store.snapshot?.history?.map { it.id })
        assertTrue(store.draft.isEmpty())
        store.clear()
        assertNull(store.snapshot)
        store.connect("w2",request)
        assertNull(store.snapshot)
        store.connect("w3",demo.session("w3"))
        assertTrue(store.snapshot!!.history.isEmpty())
    }

    @Test fun uncertainReply() = runBlocking {
        for (conflict in listOf(true,false)) {
            val fresh = DemoRatings(File("src/main/assets/performance.json").readText())
            val store = PerformanceStore()
            val paths = mutableListOf<String>()
            val request = fresh.session("w1")
            store.connect("w1") { method, path, body ->
                paths += path
                val result = request(method,path,body)
                if (method == "POST") {
                    val json = JSONObject(body!!)
                    assertEquals(setOf("id","concern"), json.keys().asSequence().toSet())
                    assertEquals("a1",json.getString("id"))
                    if (!conflict) throw IOException("Timeout")
                    Reply(409)
                } else result
            }
            store.selection = store.snapshot?.history?.first()
            store.draft = "Check"
            store.submit()
            assertEquals(listOf("/api/workspace","/api/ratings/concern","/api/workspace"),paths)
            assertEquals("Under review",store.snapshot?.history?.first()?.outcome)
        }
    }
}
