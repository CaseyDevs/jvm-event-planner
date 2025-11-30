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
    val v1 = venueRepo.save(Venue("Main Hall", "London", 10))
    val v2 = venueRepo.save(Venue("Second Hall", "London", 20))
    val v3 = venueRepo.save(Venue("Third Hall", "London", 25))
    val v4 = venueRepo.save(Venue("Fourth Hall", "London", 50))

    println("Venues saved.")

    // POPULATE PARTICIPANTS
    val p1 = participantRepo.save(Participant("Sukhi"))
    val p2 = participantRepo.save(Participant("Alex"))
    val p3 = participantRepo.save(Participant("Emily"))
    val p4 = participantRepo.save(Participant("John"))
    val p5 = participantRepo.save(Participant("Priya"))

    println("Participants saved.")

    // POPULATE EVENTS
    val e1 = Event("Launch Party", "Social", LocalDate.now(), v1)
    val e2 = Event("Tech Meetup", "Networking", LocalDate.now().plusDays(1), v2)
    val e3 = Event("Workshop", "Education", LocalDate.now().plusDays(2), v3)
    val e4 = Event("Conference", "Business", LocalDate.now().plusDays(5), v4)

    // Add some participants
    e1.addParticipant(p1)
    e1.addParticipant(p2)

    e2.addParticipant(p3)
    e2.addParticipant(p4)

    e3.addParticipant(p5)

    // Save events to DB
    eventRepo.save(e1)
    eventRepo.save(e2)
    eventRepo.save(e3)
    eventRepo.save(e4)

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
