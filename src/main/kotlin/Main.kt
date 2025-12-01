import java.time.LocalDate
import domainclasses.Event

fun main() {

    // Initialise repositories
    val venueRepository = JdbcVenueRepository()
    val participantRepository = JdbcParticipantRepository()
    val eventRepository = JdbcEventRepository(participantRepository, venueRepository)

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
            LocalDate::class.java,
            Int::class.javaPrimitiveType
        )

        val result = method.invoke(scalaObject, venuesList, eventsList, LocalDate.now().plusDays(2), 99)

        println("\nEarliest suitable venue from SlotFinder: $result")

        // ---------- 2) Use existing DB events with no venue instead of generating 50 ----------

        // Convert to Kotlin list for filtering
        val allEventsKotlin: List<Event> = eventsList

        val unscheduledEvents: List<Event> =
            allEventsKotlin.filter { it.venue == null }

        val alreadyScheduledEvents: List<Event> =
            allEventsKotlin.filter { it.venue != null }

        // If you really want to enforce "exactly 50", you can check size here

        // ---------- 3) Call scheduleOrginser with those ----------

        val scheduleMethod = scalaClass.getMethod(
            "scheduleOrginser",
            List::class.java, // venues
            List::class.java, // events to schedule
            List::class.java, // existingVenues
            List::class.java  // existingEvents
        )

        val scheduledAny = scheduleMethod.invoke(
            scalaObject,
            venuesList,                       // all venues in DB
            java.util.ArrayList(unscheduledEvents),      // events without venue
            venuesList,                       // existingVenues (not used in Scala code)
            java.util.ArrayList(alreadyScheduledEvents)  // events that already have venues
        )

        @Suppress("UNCHECKED_CAST")
        val scheduledEvents = scheduledAny as java.util.List<Event>

        println("\nScheduled ${scheduledEvents.size} events from DB (previously without venues):")
        for (e in scheduledEvents) {
            println(e) // should show assigned venue in toString()
        }

        // ---------- 4) Show events that could NOT be scheduled ----------

        // These are the ones we tried to schedule (unscheduledEvents),
        // minus the ones the Scala code successfully scheduled (scheduledEvents).
        val notScheduledEvents: List<Event> =
            unscheduledEvents.filter { it !in scheduledEvents }

        println("\nCould NOT schedule ${notScheduledEvents.size} events:")
        for (e in notScheduledEvents) {
            println(e) // venue should still be null
        }

    } catch (e: Exception) {
        e.printStackTrace()
        println("Could not call Scala logic: ${e.message}")
    }
}
