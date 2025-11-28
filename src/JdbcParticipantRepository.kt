import DomainClasses.Event
import DomainClasses.Participant
import java.sql.Statement

class JdbcParticipantRepository : ParticipantRepository {

    // Save participant to db, polymorphic method
    override fun save(participant: Participant): Participant {
        return if (participant.id == null) {
            insert(participant)
        } else {
            update(participant)
        }
    }

    private fun insert(participant: Participant): Participant {
        // I'll add SQL queries here
    }

    private fun update(participant: Participant): Participant {
        // I'll add SQL queries here
    }

    override fun findById(id: Long): Participant {
        // I'll add SQL queries here
    }

    override fun findAll(): List<Participant> {
        // I'll add SQL queries here
    }
}