package example.trueshifts.preview

import java.time.LocalDate

data class Shift(
    val id: String, val workerId: String, val clientId: String, val date: LocalDate,
    val start: String, val end: String, val role: String, val location: String,
    val notes: String, val status: String, val offerId: String?
) {
    val time get() = "$start – $end" + if (end < start) " (+1 day)" else ""
}

data class Roster(
    val today: LocalDate, val workerId: String, val name: String,
    val clients: Map<String, String>, val shifts: List<Shift>
) {
    fun jobs(date: LocalDate) = shifts.filter {
        it.workerId == workerId && it.date == date && it.status in listOf("offered", "confirmed")
    }.sortedBy { it.start }

    fun respond(offer: Shift, accept: Boolean) = copy(shifts = shifts.map {
        if (it.workerId == workerId && it.id == offer.id && it.status == "offered" &&
            it.offerId != null && it.offerId == offer.offerId)
            it.copy(status = if (accept) "confirmed" else "declined")
        else it
    })
}
