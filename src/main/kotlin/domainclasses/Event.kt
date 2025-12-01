package domainclasses

import java.time.LocalDate

class Event(
    val name: String,
    val eventType: String,
    var eventDate: LocalDate,
    var venue: Venue? = null,
    val id: Long? = null
) {

    private val participants: MutableList<Participant> = mutableListOf()

    fun addParticipant(participant: Participant): Boolean {
        participants.add(participant)
        return true
    }

    fun getParticipants(): List<Participant> = participants.toList()

    fun updateDate(newDate: LocalDate) {
        this.eventDate = newDate
    }

    override fun toString(): String {
        val venueName = venue?.name ?: "UNASSIGNED"
        return "$name ($eventType) at $venueName on $eventDate | participants: ${participants.size}"
    }
}
