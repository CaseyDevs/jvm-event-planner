package DomainClasses

class Event(val name: String, val eventType: String, val address: String,
            var startTime: String, val endTime: String, val venue: Venue) {

    // Dynamic list of participant
    val participants: MutableList<Participant> = mutableListOf()

    override fun toString():String {
        return "$name, $eventType, $address, $participants"
    }

    fun getVenue(): Venue {
        return venue;
    }

    /*
    * Create a new instance of participant.
    * Add the new participant to the list.
    */
    fun addParticipant() {
        val newParticipant = Participant();
        participants.add(newParticipant);
    }

    fun updateStartTime(newStartTime: String) {
        this.startTime = newStartTime;
    }

}