import java.time.LocalDate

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
        println(venuesList)
        println(eventsList)

    } catch (e: Exception) {
        e.printStackTrace()
        println("Could not call Scala logic: ${e.message}")
    }
}
