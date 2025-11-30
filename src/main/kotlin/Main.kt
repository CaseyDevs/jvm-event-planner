import domainclasses.Event
import domainclasses.Participant
import domainclasses.Venue
import java.time.LocalDate

fun main() {

    // Initialise repositories
    val venueRepository = JdbcVenueRepository()
    val participantRepository = JdbcParticipantRepository()
    val eventRepository = JdbcEventRepository(participantRepository, venueRepository)

    // Create some venues and save them
    val venue1 = venueRepository.save(Venue("Main Hall", "London", capacity = 10))
    val venue2 = venueRepository.save(Venue("Second Hall", "London", capacity = 20))
    val venue3 = venueRepository.save(Venue("Third Hall", "London", capacity = 25))
    val venue4 = venueRepository.save(Venue("Fourth Hall", "London", capacity = 50))

    // Create events that reference the venues
    val event = Event("Party 2", "Social", LocalDate.now(), venue1)
    val event1 = Event("Event 1", "Social", LocalDate.of(2025, 12, 3), venue4)
    val event2 = Event("Event 2", "Social", LocalDate.of(2025, 12, 4), venue2)
    val event3 = Event("Event 3", "Social", LocalDate.of(2025, 12, 5), venue3)
    val event4 = Event("Event 4", "Social", LocalDate.now(), venue1)

    // Save participants (so they get IDs)
    val p1 = participantRepository.save(Participant("Sukhi"))
    val p2 = participantRepository.save(Participant("Alex"))
    val p3 = participantRepository.save(Participant("Third Person"))

    // Add participants
    println("Adding p1: ${event.addParticipant(p1)}")
    println("Adding p2: ${event.addParticipant(p2)}")
    println("Adding p3: ${event.addParticipant(p3)}") // Should be false (capacity = 10 but code tries adding 3?)

    println("Event before saving: $event")

    // Save event (this also saves participant links)
    val savedEvent = eventRepository.save(event)
    eventRepository.save(event1)
    eventRepository.save(event2)
    eventRepository.save(event3)
    eventRepository.save(event4)

    println("Saved event: $savedEvent")

    // Retrieve one event
    val loadedEvent = eventRepository.findById(savedEvent.id!!)
    println("Loaded event: $loadedEvent")

    // Load all events from DB
    println("\nAll events in DB:")
    eventRepository.findAll().forEach { println(it) }

    // Load all venues from DB
    println("\nAll venues in DB:")
    venueRepository.findAll().forEach { println(it) }

    try {
        val scalaClass = Class.forName("logic.SlotFinder$")
        val scalaObject = scalaClass.getField("MODULE$").get(null)

        // Load from DB
        val venuesList = venueRepository.findAll()
        val eventsList = eventRepository.findAll()

        val method = scalaClass.getMethod(
            "findFirstAvailableVenue",
            List::class.java,
            List::class.java,
            Int::class.javaPrimitiveType
        )

        val result = method.invoke(scalaObject, venuesList, eventsList, 40)

        println("\nEarliest suitable venue from SlotFinder: $result")

    } catch (e: Exception) {
        e.printStackTrace()
        println("Could not call Scala logic: ${e.message}")
    }
}
