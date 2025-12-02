import domainclasses.Event
import domainclasses.Participant
import domainclasses.Venue
import java.time.LocalDate

/**
 * We only need to run this file when we want to fill our database
 */

fun main() {

    val venueRepo = JdbcVenueRepository()
    val participantRepo = JdbcParticipantRepository()
    val eventRepo = JdbcEventRepository(participantRepo, venueRepo)

    println("=== Populating SQLite Database ===")

    // POPULATE VENUES
    val locations = listOf("London", "Liverpool", "Manchester", "Ashford")
    for (i in 1..10){
        // In this for loop, we create 10 random venues with random names and locations.
        venueRepo.save(Venue("Venue $i", locations.random(), (5..100).random()))
    }

    println("Venues saved.")

    // POPULATE PARTICIPANTS
    val names = listOf(
        "John", "Alex", "Sukhi", "Emily", "Priya",
        "Alex",
        "Mia",
        "Liam",
        "Sofia",
        "Ethan",
        "Ava",
        "Noah",
        "Isabella",
        "Lucas",
        "Chloe",
        "Mason",
        "Layla",
        "Elijah",
        "Amelia",
        "Jacob",
        "Zoe",
        "Henry",
        "Lily",
        "Oliver",
        "Emma"
    )

    val surnames = listOf(
        "Konyar", "Page", "Pramod", "Rohid", "Jones",
        "Johnson",
        "Carter",
        "Bennett",
        "Turner",
        "Anderson",
        "Mitchell",
        "Brooks",
        "Walker",
        "Hughes",
        "Morgan",
        "Parker",
        "Baker",
        "Reed",
        "Cooper",
        "Hayes",
        "Foster",
        "Butler",
        "Powell",
        "Ward",
        "Evans"
    )
    for (i in 1..1000){
        // In this for loop we create 1000 random participants with random names and surnames.
        participantRepo.save(Participant(names.random()+surnames.random()))
    }

    println("Participants saved.")

    // POPULATE EVENTS
    val eventNames = listOf("Launch Party", "Tech Meetup", "Workshop", "Conference")
    val eventTypes = listOf("Social", "Networking", "Education", "Business")
    for (i in 1..100){
        // In this for loop, we create 100 random events with random names, types, and dates. The dates ranges between today and 30 days from today.
        eventRepo.save(Event(
            eventNames.random(),
            eventTypes.random(),
            LocalDate.now().plusDays(((0..30).random()).toLong()),
            capacity = (10..100).random()
            )
        )
    }

    // Add some participants
    val allParticipants = participantRepo.findAll()
    val allEvents = eventRepo.findAll()
    val allVenues = venueRepo.findAll()

    // Select random subset: 800 participants & 35 events
    val selectedParticipants = allParticipants.shuffled().take(900)
    val selectedEvents = allEvents.shuffled().take(80)

    for (participant in selectedParticipants) {
        // This for loop randomly selects 800 participants and adds all of them to 35 random events.
        val randomEvent = selectedEvents.random()
        eventRepo.addParticipantToEvent(randomEvent.id!!, participant.id!!)
    }

    for (event in selectedEvents) {
        // Assigns a random venue to each of the 80 randomly selected events,
        // if the venue is big enough for the event capacity and not already booked.
        val randomVenue = allVenues.random()
        eventRepo.assignVenueToEvent(event.id!!, randomVenue.id!!)
    }

    println("Events saved.")

    // Output results
    println("\n=== DONE ===")
    println("Venues in DB: ")
    venueRepo.findAll().forEach { println("  $it") }

    println("\nParticipants in DB:")
    participantRepo.findAll().forEach { println("  $it") }

    println("\nEvents in DB:")
    eventRepo.findAll().forEach { println("  $it") }
}
