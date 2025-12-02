import domainclasses.Event
import domainclasses.Participant
import domainclasses.Venue
import java.awt.BorderLayout
import javax.swing.*
import javax.swing.table.DefaultTableModel

class EventPlannerFrame : JFrame("Event Planner") {

    private val venueRepository = JdbcVenueRepository()
    private val participantRepository = JdbcParticipantRepository()
    private val eventRepository = JdbcEventRepository(participantRepository, venueRepository)

    // events model
    private val eventsModel = DefaultTableModel(
        arrayOf("ID", "Name", "Type", "Date", "Venue", "Capacity", "Registered"),
        0
    )
    private val eventsTable = JTable(eventsModel)

    // venues model
    private val venuesModel = DefaultTableModel(
        arrayOf("ID", "Name", "Address", "Capacity"),
        0
    )
    private val venuesTable = JTable(venuesModel)

    // participant model
    private val participantsModel = DefaultTableModel(
        arrayOf("ID", "Name"),
        0
    )
    private val participantsTable = JTable(participantsModel)

    // Event form fields
    private lateinit var eventNameField: JTextField
    private lateinit var eventTypeField: JTextField
    private lateinit var eventDateField: JTextField
    private lateinit var eventCapacityField: JTextField
    private lateinit var venueCombo: JComboBox<Venue>

    // Venue form fields
    private lateinit var venueNameField: JTextField
    private lateinit var venueAddressField: JTextField
    private lateinit var venueCapacityField: JTextField

    // Participant form fields & combos
    private lateinit var participantNameField: JTextField
    private lateinit var eventCombo: JComboBox<Event>
    private lateinit var participantCombo: JComboBox<Participant>

    init {
        // GUI panel setup
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(950, 650)
        setLocationRelativeTo(null)

        val tabs = JTabbedPane()
        tabs.addTab("Events")
        tabs.addTab("Venues")
        tabs.addTab("Participants")

        contentPane.add(tabs, BorderLayout.CENTER)


    }
}
