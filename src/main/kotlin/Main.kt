import domainclasses.Event
import domainclasses.Participant
import domainclasses.Venue
import java.time.LocalDate


fun main() {


    // Initialize repositories
    val venueRepository = JdbcVenueRepository()
    val participantRepository = JdbcParticipantRepository()
    val eventRepository = JdbcEventRepository(participantRepository, venueRepository)

    // Create a Venue
    val venue1 = Venue("Main Hall", "London", capacity = 10)
    val venue2 = Venue("second Hall", "London", capacity = 20)
    val venue3 = Venue("third Hall", "London", capacity = 25)
    val venue4 = Venue("fourth Hall", "London", capacity = 50)

    // Save the venue into the database
    val savedVenue = venueRepository.save(venue1)
    println("Saved venue: $savedVenue")

    // Create an Event referencing the savedVenue
    val event = Event("Party 2", "Social", LocalDate.now(), savedVenue)
    val event1 = Event("event 1", "Social", LocalDate.of(2025, 12,3), venue4)
    val event2 = Event("event 2", "Social", LocalDate.of(2025, 12,4), venue2)
    val event3 = Event("event 3", "Social", LocalDate.of(2025, 12,5), venue3)
    val event4 = Event("event 4", "Social", LocalDate.now(), venue1)

    // Create and save Participants (so they have IDs)
    val p1 = participantRepository.save(Participant("Sukhi"))
    val p2 = participantRepository.save(Participant("Alex"))
    val p3 = participantRepository.save(Participant("Third Person"))

    // Add Participants to the event
    println("Adding p1: ${event.addParticipant(p1)}")  // true
    println("Adding p2: ${event.addParticipant(p2)}")  // true
    println("Adding p3: ${event.addParticipant(p3)}")  // false, event is full

    println("Event before saving: $event")

    // Save the event (which will link to participants via event_participants)
    val savedEvent = eventRepository.save(event)
    println("Saved event: $savedEvent")

    // Retrieve and print event from the database
    val loadedEvent = eventRepository.findById(savedEvent.id!!)
    println("Loaded event: $loadedEvent")

    // Retrieve and print all events
    println("All events in DB:")
    eventRepository.findAll().forEach { println(it) }

    // Retrieve and print all venues
    println("All venues in DB:")
    venueRepository.findAll().forEach { println(it) }


    try {
        val scalaClass = Class.forName("logic.SlotFinder$")
        val scalaObject = scalaClass.getField("MODULE$").get(null)

        val venuesList = listOf(venue1, venue2, venue3, venue4)
        val eventsList = listOf(event1, event2, event3, event4)

        val method = scalaClass.getMethod("findFirstAvailableVenue", List::class.java, List::class.java, Int::class.javaPrimitiveType)

        val result = method.invoke(scalaObject, venuesList, eventsList, 1)

        println("Result from Scala: $result")

    } catch (e: Exception) {
        e.printStackTrace()
        println("Could not call Scala logic: " + e.message)
    }

}
