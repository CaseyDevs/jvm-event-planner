package DomainClasses

class Event(val name: String, val eventType: String, val address: String, val participants: Array<Participant>,
            val startTime: String, val endTime: String) {
    override fun toString():String {
        return "$name, $eventType, $address, $participants"
    }
}