import DomainClasses.Venue
import java.sql.Statement

class JdbcVenueRepository : VenueRepository {

    // Save participant to db
    override fun save(venue: Venue): Venue {
        return if (venue.id == null) {
            insert(venue)
        } else {
            update(venue)
        }
    }

    private fun insert(venue: Venue): Venue {
        // I'll add SQL queries here
    }

    private fun update(venue: Venue): Venue {
        // I'll add SQL queries here
    }

    override fun findById(id: Long): Venue {
        // I'll add SQL queries here
    }

    override fun findAll(): List<Venue> {
        // I'll add SQL queries here
    }
}