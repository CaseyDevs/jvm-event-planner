import java.time.LocalDate
import domainclasses.Event
import javax.swing.SwingUtilities

fun main() {

    // Initialise repositories
    val venueRepository = JdbcVenueRepository()
    val participantRepository = JdbcParticipantRepository()
    val eventRepository = JdbcEventRepository(participantRepository, venueRepository)

    try {
        val slotFinderScalaClass = Class.forName("logic.SlotFinder$")
        val slotFinderScalaObject = slotFinderScalaClass.getField("MODULE$").get(null)

        // Load from DB
        val venuesList = venueRepository.findAll()
        val eventsList = eventRepository.findAll()

        val firstAvailableVenueMethod = slotFinderScalaClass.getMethod(
            "findFirstAvailableVenue",
            List::class.java,
            List::class.java,
            LocalDate::class.java,
            Int::class.javaPrimitiveType
        )

        val result = firstAvailableVenueMethod.invoke(slotFinderScalaObject, venuesList, eventsList, LocalDate.of(2025, 12, 18), 10)

        println("\nEarliest suitable venue from SlotFinder: $result")

        // Convert to Kotlin list for filtering
        val allEventsKotlin: List<Event> = eventsList

        val unscheduledEvents: List<Event> =
            allEventsKotlin.filter { it.venue == null }

        val alreadyScheduledEvents: List<Event> =
            allEventsKotlin.filter { it.venue != null }

        val organiserClass = Class.forName("logic.ScheduleOrganiser$")
        val organiserObject = organiserClass.getField("MODULE$").get(null)

        val scheduleMethod = organiserClass.getMethod(
            "scheduleOrginser",
            List::class.java, // venues
            List::class.java, // events to schedule
            List::class.java  // existingEvents
        )

        val scheduledAny = scheduleMethod.invoke(
            organiserObject,
            venuesList,
            java.util.ArrayList(unscheduledEvents),
            java.util.ArrayList(alreadyScheduledEvents)
        )

        @Suppress("UNCHECKED_CAST")
        val scheduledEvents = scheduledAny as java.util.List<Event>

        println("\nScheduled ${scheduledEvents.size} events from DB (previously without venues):")
        for (e in scheduledEvents) {
            println(e) // should show assigned venue in toString()
        }


        // These are the ones we tried to schedule (unscheduledEvents),
        // minus the ones the Scala code successfully scheduled (scheduledEvents).
        val notScheduledEvents: List<Event> =
            unscheduledEvents.filter { it !in scheduledEvents }

        println("\nCould NOT schedule ${notScheduledEvents.size} events:")
        for (e in notScheduledEvents) {
            println(e)
        }

    } catch (e: Exception) {
        e.printStackTrace()
        println("Could not call Scala logic: ${e.message}")
    }

    SwingUtilities.invokeLater {
        EventPlannerFrame().isVisible = true
    }
}
