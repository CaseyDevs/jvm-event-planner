package domainclasses
import java.time.LocalDate

class Event(val name: String,
            val eventType: String,
            var eventDate: LocalDate,
            val venue: Venue,
            val id: Long? = null
) {

    // Dynamic list of participant
    private val participants: MutableList<Participant> = mutableListOf()

    /*
    * Create a new instance of participant.
    * Add the new participant to the list.
    * Returns true if added, false if the event is full.
    */
    fun addParticipant(participant: Participant): Boolean {
        return if (participants.size < venue.capacity) {
            participants.add(participant)
            true
        } else {
            false
        }
    }

    fun getParticipants(): List<Participant> = participants.toList()

    fun updateDate(newDate: LocalDate) {
        this.eventDate = newDate;
    }

    override fun toString(): String {
        return "$name ($eventType) at ${venue.name} " +
                "date: $eventDate, " +
                "participants: ${participants.size}/${venue.capacity}"
    }

}