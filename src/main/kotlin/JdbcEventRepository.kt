import domainclasses.Event
import domainclasses.Participant
import domainclasses.Venue
import java.sql.Statement
import java.time.LocalDate

class JdbcEventRepository(
    private val participantRepository: ParticipantRepository,
    private val venueRepository: VenueRepository
) : EventRepository {

    // Save event (insert or update)
    override fun save(event: Event): Event {
        return if (event.id == null) {
            insert(event)
        } else {
            update(event)
        }
    }


    private fun insert(event: Event): Event {
        val sql = """
            INSERT INTO events (event_name, event_type, eventDate, venue_id, capacity)
            VALUES (?, ?, ?, ?, ?)
        """.trimIndent()

        val eventId: Long

        Database.getConnection().use { conn ->

            conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS).use { ps ->

                ps.setString(1, event.name)
                ps.setString(2, event.eventType)
                ps.setString(3, event.eventDate.toString())

                // Handle nullable venue
                if (event.venue?.id != null) {
                    ps.setLong(4, event.venue!!.id!!)
                } else {
                    ps.setNull(4, java.sql.Types.INTEGER)
                }

                ps.setInt(5, event.capacity)

                ps.executeUpdate()

                ps.generatedKeys.use { rs ->
                    if (rs.next()) {
                        eventId = rs.getLong(1)
                    } else {
                        error("Failed to retrieve generated event ID")
                    }
                }
            }

            // Insert participants links
            val linkSql = """
                INSERT INTO event_participants (event_id, participant_id)
                VALUES (?, ?)
            """.trimIndent()

            conn.prepareStatement(linkSql).use { ps ->
                for (participant in event.getParticipants()) {
                    val pid = participant.id
                        ?: error("Participant must be saved before being added")
                    ps.setLong(1, eventId)
                    ps.setLong(2, pid)
                    ps.addBatch()
                }
                ps.executeBatch()
            }
        }

        // Return event with ID and same participants
        val savedEvent = Event(
            name = event.name,
            eventType = event.eventType,
            eventDate = event.eventDate,
            venue = event.venue,   // may be null
            capacity = event.capacity,
            id = eventId
        )

        event.getParticipants().forEach { savedEvent.addParticipant(it) }
        return savedEvent
    }


    private fun update(event: Event): Event {
        val sql = """
            UPDATE events
            SET event_name = ?, event_type = ?, eventDate = ?, venue_id = ?, capacity = ?
            WHERE id = ?
        """.trimIndent()

        Database.getConnection().use { conn ->

            // Update event record
            conn.prepareStatement(sql).use { ps ->
                ps.setString(1, event.name)
                ps.setString(2, event.eventType)
                ps.setString(3, event.eventDate.toString())

                // Handle nullable venue
                if (event.venue?.id != null) {
                    ps.setLong(4, event.venue!!.id!!)
                } else {
                    ps.setNull(4, java.sql.Types.INTEGER)
                }

                ps.setLong(5, event.id!!)
                ps.setInt(6, event.capacity)
                ps.executeUpdate()
            }

            // Replace participant links
            conn.prepareStatement(
                "DELETE FROM event_participants WHERE event_id = ?"
            ).use { ps ->
                ps.setLong(1, event.id!!)
                ps.executeUpdate()
            }

            conn.prepareStatement(
                "INSERT INTO event_participants (event_id, participant_id) VALUES (?, ?)"
            ).use { ps ->
                for (participant in event.getParticipants()) {
                    val pid = participant.id
                        ?: error("Participant must be saved before adding")
                    ps.setLong(1, event.id!!)
                    ps.setLong(2, pid)
                    ps.addBatch()
                }
                ps.executeBatch()
            }
        }

        // Return updated event object
        val updatedEvent = Event(
            name = event.name,
            eventType = event.eventType,
            eventDate = event.eventDate,
            venue = event.venue,   // may be null
            id = event.id,
            capacity = event.capacity
        )
        event.getParticipants().forEach { updatedEvent.addParticipant(it) }

        return updatedEvent
    }

    fun addParticipantToEvent(eventId: Long, participantId: Long): Boolean {
        // 1. Event ve participant gerçekten var mı, kapasite dolu mu vs. kontrol edelim
        val event = findById(eventId) ?: return false
        val participant = participantRepository.findById(participantId) ?: return false

        // Domain logic'i kullanalım: kapasite doluysa ekleme.
        if (!event.addParticipant(participant)) {
            // capacity dolu -> eklemedik
            return false
        }

        // 2. DB'ye yaz: event_participants tablosuna kaydet
        val sql = """
            INSERT INTO event_participants (event_id, participant_id)
            VALUES (?, ?)
        """.trimIndent()

        Database.getConnection().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setLong(1, eventId)
                ps.setLong(2, participantId)
                ps.executeUpdate()
            }
        }

        return true
    }

    fun assignVenueToEvent(eventId: Long, venueId: Long): Boolean {
        val event = findById(eventId) ?: return false
        val venue = venueRepository.findById(venueId) ?: return false

        // Do not assign a venue that is too small for the event capacity
        if (event.capacity > venue.capacity) {
            return false
        }

        // Check if this venue is already booked on that date
        val clashSql = """
        SELECT COUNT(*) AS cnt
        FROM events
        WHERE venue_id = ?
          AND eventDate = ?
          AND id <> ?
    """.trimIndent()

        Database.getConnection().use { conn ->
            // Check for clashes
            conn.prepareStatement(clashSql).use { ps ->
                ps.setLong(1, venueId)
                ps.setString(2, event.eventDate.toString())
                ps.setLong(3, eventId)

                ps.executeQuery().use { rs ->
                    if (rs.next() && rs.getInt("cnt") > 0) {
                        return false
                    }
                }
            }

            val updateSql = """
            UPDATE events
            SET venue_id = ?
            WHERE id = ?
        """.trimIndent()

            conn.prepareStatement(updateSql).use { ps ->
                ps.setLong(1, venueId)
                ps.setLong(2, eventId)
                val updated = ps.executeUpdate()
                if (updated == 0) return false
            }
        }

        event.venue = venue

        return true
    }

    override fun findById(id: Long): Event? {
        val sql = """
            SELECT id, event_name, event_type, eventDate, venue_id, capacity
            FROM events
            WHERE id = ?
        """.trimIndent()

        Database.getConnection().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setLong(1, id)
                ps.executeQuery().use { rs ->
                    if (!rs.next()) return null

                    val eventId = rs.getLong("id")
                    val venueIdObj = rs.getObject("venue_id") // may be null

                    val venue =
                        if (venueIdObj != null)
                            venueRepository.findById((venueIdObj as Number).toLong())
                        else
                            null

                    val event = Event(
                        name = rs.getString("event_name"),
                        eventType = rs.getString("event_type"),
                        eventDate = LocalDate.parse(rs.getString("eventDate")),
                        venue = venue,
                        id = eventId,
                        capacity = rs.getInt("capacity")
                    )

                    // Load participants
                    val linkSql = """
                        SELECT participant_id
                        FROM event_participants
                        WHERE event_id = ?
                    """.trimIndent()

                    conn.prepareStatement(linkSql).use { linkPs ->
                        linkPs.setLong(1, eventId)
                        linkPs.executeQuery().use { linkRs ->
                            while (linkRs.next()) {
                                val pid = linkRs.getLong("participant_id")
                                participantRepository.findById(pid)?.let {
                                    event.addParticipant(it)
                                }
                            }
                        }
                    }

                    return event
                }
            }
        }
    }

    override fun findAll(): List<Event> {
        val sql = "SELECT id FROM events"
        val events = mutableListOf<Event>()

        Database.getConnection().use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery(sql).use { rs ->
                    while (rs.next()) {
                        val id = rs.getLong("id")
                        findById(id)?.let { events.add(it) }
                    }
                }
            }
        }

        return events
    }
}
