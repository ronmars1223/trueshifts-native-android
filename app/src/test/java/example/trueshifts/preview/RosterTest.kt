package example.trueshifts.preview

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class RosterTest {
    private val day = LocalDate.parse("2026-12-19")
    private val offer = Shift("a","w1","c1",day,"22:00","06:00","Crew","Gate B","","offered","o1")
    private val early = offer.copy(id = "b", clientId = "c2", start = "09:00", end = "14:00", status = "confirmed")
    private val data = Roster(day,"w1","Jamie", emptyMap(),listOf(offer, early))

    @Test fun twoClients() {
        assertEquals(listOf("c2","c1"), data.jobs(day).map { it.clientId })
        assertEquals("22:00 – 06:00 (+1 day)", offer.time)
        assertTrue(data.jobs(day.plusDays(1)).isEmpty())
    }
    @Test fun wrongWorker() {
        assertTrue(data.copy(workerId = "w2").jobs(day).isEmpty())
    }
    @Test fun staleOffer() {
        val accepted = data.respond(offer, true)
        assertEquals("confirmed", accepted.respond(offer, false).jobs(day).last().status)
        assertEquals(data, data.respond(offer.copy(offerId = "old"), false))
        assertEquals(listOf(early), data.respond(offer, false).jobs(day))
    }
}
