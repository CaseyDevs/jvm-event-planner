import DomainClasses.Event
import DomainClasses.Venue
import java.sql.Statement

class JdbcEventRepository (
    // Pass other repositories as args
    private val participantRepository: ParticipantRepository,
    private val venueRepository: VenueRepository
) : EventRepository {

    // Save participant to db
    override fun save(event: Event): Event {
        return if (event.id == null) {
            insert(event)
        } else {
            update(event)
        }
    }

    private fun insert(event: Event): Event {
        // I'll add SQL queries here
    }

    private fun update(event: Event): Event {
        // I'll add SQL queries here
    }

    override fun findById(id: Long): Event {
        // I'll add SQL queries here
    }

    override fun findAll(): List<Event> {
        // I'll add SQL queries here
    }
}