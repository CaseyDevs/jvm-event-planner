import domainclasses.Event
import domainclasses.Participant
import domainclasses.Venue
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.awt.GridLayout
import java.time.LocalDate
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

    // event form fields
    private lateinit var eventNameField: JTextField
    private lateinit var eventTypeField: JTextField
    private lateinit var eventDateField: JTextField
    private lateinit var eventCapacityField: JTextField
    private lateinit var venueCombo: JComboBox<Venue>

    // venue form fields
    private lateinit var venueNameField: JTextField
    private lateinit var venueAddressField: JTextField
    private lateinit var venueCapacityField: JTextField

    // participant form fields & combos
    private lateinit var participantNameField: JTextField
    private lateinit var eventCombo: JComboBox<Event>
    private lateinit var participantCombo: JComboBox<Participant>

    init {
        // GUI panel setup
        defaultCloseOperation = EXIT_ON_CLOSE
        setSize(950, 650)
        setLocationRelativeTo(null)

        val tabs = JTabbedPane()
        tabs.addTab("Events", buildEventsPanel())
        tabs.addTab("Venues", buildVenuesPanel())
        tabs.addTab("Participants", buildParticipantsPanel())

        contentPane.add(tabs, BorderLayout.CENTER)

        // load initial data from database
        refreshAll()
    }
    // Panels

    // creates events tab layout
    private fun buildEventsPanel(): JPanel {
        val panel = JPanel(BorderLayout(5, 5))

        // form part
        val formPanel = JPanel(GridLayout(0, 2, 5, 5))
        formPanel.border = BorderFactory.createTitledBorder("Create Event")

        eventNameField = JTextField(20)
        eventTypeField = JTextField(20)
        eventDateField = JTextField(10)
        eventCapacityField = JTextField(5)
        venueCombo = JComboBox()

        // add all components to event panel
        val findSlotButton = JButton("Find venue with SlotFinder")
        findSlotButton.addActionListener { runSlotFinderForCurrentEventFields() }

        val saveButton = JButton("Save Event")
        saveButton.addActionListener { saveEventFromForm() }

        formPanel.add(JLabel("Name:"))
        formPanel.add(eventNameField)

        formPanel.add(JLabel("Type:"))
        formPanel.add(eventTypeField)

        formPanel.add(JLabel("Date (yyyy-MM-dd):"))
        formPanel.add(eventDateField)

        formPanel.add(JLabel("Capacity:"))
        formPanel.add(eventCapacityField)

        formPanel.add(JLabel("Venue (optional):"))
        formPanel.add(venueCombo)

        val buttonRow = JPanel(FlowLayout(FlowLayout.LEFT))
        buttonRow.add(saveButton)
        buttonRow.add(findSlotButton)

        formPanel.add(JLabel())
        formPanel.add(buttonRow)

        panel.add(formPanel, BorderLayout.NORTH)

        // table part
        val scroll = JScrollPane(eventsTable)
        scroll.border = BorderFactory.createTitledBorder("Events in database")
        panel.add(scroll, BorderLayout.CENTER)

        // bottom controls: scheduler + manual assign
        val bottomPanel = JPanel(FlowLayout(FlowLayout.LEFT))

        val scheduleButton = JButton("Auto-schedule events without venue")
        scheduleButton.addActionListener { runScheduler() }
        bottomPanel.add(scheduleButton)

        // manual venue assignment button
        val assignButton = JButton("Assign selected venue to selected event")
        assignButton.addActionListener { assignVenueToSelectedEvent() }
        bottomPanel.add(assignButton)

        panel.add(bottomPanel, BorderLayout.SOUTH)

        return panel
    }

    // create venues tab layout, which is similar to events panel
    private fun buildVenuesPanel(): JPanel {
        val panel = JPanel(BorderLayout(5, 5))

        val formPanel = JPanel(GridLayout(0, 2, 5, 5))
        formPanel.border = BorderFactory.createTitledBorder("Create Venue")

        venueNameField = JTextField(20)
        venueAddressField = JTextField(20)
        venueCapacityField = JTextField(5)

        val saveButton = JButton("Save Venue")
        saveButton.addActionListener { saveVenueFromForm() }

        formPanel.add(JLabel("Name:"))
        formPanel.add(venueNameField)

        formPanel.add(JLabel("Address / Location:"))
        formPanel.add(venueAddressField)

        formPanel.add(JLabel("Capacity:"))
        formPanel.add(venueCapacityField)

        formPanel.add(JLabel())
        formPanel.add(saveButton)

        panel.add(formPanel, BorderLayout.NORTH)

        val scroll = JScrollPane(venuesTable)
        scroll.border = BorderFactory.createTitledBorder("Venues in database")
        panel.add(scroll, BorderLayout.CENTER)

        return panel
    }

    // create participants panel
    private fun buildParticipantsPanel(): JPanel {
        val panel = JPanel(BorderLayout(5, 5))

        // create participant
        val topPanel = JPanel(GridLayout(0, 2, 5, 5))
        topPanel.border = BorderFactory.createTitledBorder("Create Participant")

        participantNameField = JTextField(20)
        val saveButton = JButton("Save Participant")
        saveButton.addActionListener { saveParticipantFromForm() }

        topPanel.add(JLabel("Name:"))
        topPanel.add(participantNameField)

        topPanel.add(JLabel())
        topPanel.add(saveButton)

        panel.add(topPanel, BorderLayout.NORTH)

        // tables & registration controls
        val centerPanel = JPanel(BorderLayout(5, 5))

        val participantsScroll = JScrollPane(participantsTable)
        participantsScroll.border = BorderFactory.createTitledBorder("Participants in database")
        centerPanel.add(participantsScroll, BorderLayout.CENTER)

        // registration controls at bottom
        val registerPanel = JPanel(GridLayout(0, 2, 5, 5))
        registerPanel.border = BorderFactory.createTitledBorder("Register Participant to Event")

        eventCombo = JComboBox()
        participantCombo = JComboBox()

        val registerButton = JButton("Add to Event")
        registerButton.addActionListener { registerParticipantToEvent() }

        registerPanel.add(JLabel("Event:"))
        registerPanel.add(eventCombo)

        registerPanel.add(JLabel("Participant:"))
        registerPanel.add(participantCombo)

        registerPanel.add(JLabel())
        registerPanel.add(registerButton)

        centerPanel.add(registerPanel, BorderLayout.SOUTH)

        panel.add(centerPanel, BorderLayout.CENTER)

        return panel
    }

    // Refresh functions

    private fun refreshAll() {
        refreshVenues()
        refreshEvents()
        refreshParticipants()
    }

    private fun refreshVenues() {
        val venues = venueRepository.findAll() // gets venues from the database

        venuesModel.rowCount = 0 // resets row count

        // add all venue data to the GUI
        for (v in venues) {
            venuesModel.addRow(
                arrayOf(
                    v.id ?: "",
                    v.name,
                    v.address,
                    v.capacity
                )
            )
        }

        // update venue combo in event form (this part of the code was AI generated)
        if (this::venueCombo.isInitialized) {
            val comboModel = DefaultComboBoxModel<Venue>()
            venues.forEach { comboModel.addElement(it) }
            venueCombo.model = comboModel
        }
    }

    private fun refreshEvents() {
        val events = eventRepository.findAll()

        eventsModel.rowCount = 0
        for (e in events) {
            eventsModel.addRow(
                arrayOf(
                    e.id ?: "",
                    e.name,
                    e.eventType,
                    e.eventDate.toString(),
                    e.venue?.name ?: "UNASSIGNED",
                    e.capacity,
                    e.getParticipants().size
                )
            )
        }

        // update event combo in participants tab
        if (this::eventCombo.isInitialized) {
            val comboModel = DefaultComboBoxModel<Event>()
            events.forEach { comboModel.addElement(it) }
            eventCombo.model = comboModel
        }
    }

    private fun refreshParticipants() {
        val participants = participantRepository.findAll()

        participantsModel.rowCount = 0
        for (p in participants) {
            participantsModel.addRow(
                arrayOf(
                    p.id ?: "",
                    p.name
                )
            )
        }

        // update participant combo in participants tab
        if (this::participantCombo.isInitialized) {
            val comboModel = DefaultComboBoxModel<Participant>()
            participants.forEach { comboModel.addElement(it) }
            participantCombo.model = comboModel
        }
    }
    // Form actions

    // add user input venue data to database
    private fun saveVenueFromForm() {
        val name = venueNameField.text.trim()
        val address = venueAddressField.text.trim()
        val capacityStr = venueCapacityField.text.trim()

        // data validation for inputs
        if (name.isEmpty() || address.isEmpty() || capacityStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please fill all venue fields.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        // try cast capacity to number
        val capacity = try {
            capacityStr.toInt()

            // throw error if capacity is not a number
        } catch (e: NumberFormatException) {
            JOptionPane.showMessageDialog(
                this,
                "Capacity must be a number.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        // save venues to database
        try {
            val venue = Venue(name, address, capacity)
            venueRepository.save(venue)
            JOptionPane.showMessageDialog(this, "Venue saved.", "Success", JOptionPane.INFORMATION_MESSAGE)

            venueNameField.text = ""
            venueAddressField.text = ""
            venueCapacityField.text = ""

            refreshVenues()
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(this, "Error saving venue: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun saveEventFromForm() {
        val name = eventNameField.text.trim()
        val type = eventTypeField.text.trim()
        val dateStr = eventDateField.text.trim()
        val capacityStr = eventCapacityField.text.trim()

        // data validation
        if (name.isEmpty() || type.isEmpty() || dateStr.isEmpty() || capacityStr.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please fill all event fields.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        // check date is correct format
        val date = try {
            LocalDate.parse(dateStr)
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(
                this,
                "Invalid date format. Use yyyy-MM-dd.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        val capacity = try {
            capacityStr.toInt()
        } catch (e: NumberFormatException) {
            JOptionPane.showMessageDialog(
                this,
                "Capacity must be a number.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        val selectedVenue = venueCombo.selectedItem as? Venue

        // create new event
        try {
            val event = Event(
                name = name,
                eventType = type,
                eventDate = date,
                capacity = capacity,
                venue = selectedVenue
            )

            eventRepository.save(event)
            JOptionPane.showMessageDialog(this, "Event saved.", "Success", JOptionPane.INFORMATION_MESSAGE)

            eventNameField.text = ""
            eventTypeField.text = ""
            eventDateField.text = ""
            eventCapacityField.text = ""

            refreshEvents()
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(this, "Error saving event: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun saveParticipantFromForm() {
        val name = participantNameField.text.trim()
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter a participant name.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        try {
            val p = Participant(name)
            participantRepository.save(p)
            JOptionPane.showMessageDialog(this, "Participant saved.", "Success", JOptionPane.INFORMATION_MESSAGE)

            participantNameField.text = ""
            refreshParticipants()
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(this, "Error saving participant: ${e.message}", "Error", JOptionPane.ERROR_MESSAGE)
        }
    }

    private fun registerParticipantToEvent() {
        val event = eventCombo.selectedItem as? Event
        val participant = participantCombo.selectedItem as? Participant

        if (event == null || participant == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select both an event and a participant.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        try {
            val success = eventRepository.addParticipantToEvent(event.id!!, participant.id!!)
            if (success) {
                JOptionPane.showMessageDialog(this, "Participant added to event.", "Success", JOptionPane.INFORMATION_MESSAGE)
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Could not add participant. Event may be full.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
                )
            }
            refreshEvents()
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(
                this,
                "Error registering participant: ${e.message}",
                "Error",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }

    // Scala Integration

    /**
     * Uses SlotFinder.findFirstAvailableVenue to suggest a venue
     * based on the date + capacity entered in the event form.
     */
    private fun runSlotFinderForCurrentEventFields() {
        val dateStr = eventDateField.text.trim()
        val capacityStr = eventCapacityField.text.trim()

        val date = try {
            LocalDate.parse(dateStr)
        } catch (e: Exception) {
            JOptionPane.showMessageDialog(
                this,
                "Enter a valid date first (yyyy-MM-dd).",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        val capacity = try {
            capacityStr.toInt()
        } catch (e: NumberFormatException) {
            JOptionPane.showMessageDialog(
                this,
                "Enter a numeric capacity first.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        try {
            val venuesList = venueRepository.findAll()
            val eventsList = eventRepository.findAll()

            // get scala class and object as kotlin does not recognise it
            val scalaClass = Class.forName("logic.SlotFinder$")
            val scalaObject = scalaClass.getField("MODULE$").get(null)

            val method = scalaClass.getMethod(
                "findFirstAvailableVenue",
                java.util.List::class.java,
                java.util.List::class.java,
                LocalDate::class.java,
                Int::class.javaPrimitiveType
            )

            val result = method.invoke(scalaObject, venuesList, eventsList, date, capacity)
                ?: run {
                    JOptionPane.showMessageDialog(
                        this,
                        "No venue found.",
                        "Slot Finder",
                        JOptionPane.INFORMATION_MESSAGE
                    )
                    return
                }

            // result is scala.Option[Venue]
            val isEmpty = result.javaClass.getMethod("isEmpty").invoke(result) as Boolean
            if (isEmpty) {
                JOptionPane.showMessageDialog(
                    this,
                    "No available venue for this date and capacity.",
                    "Slot Finder",
                    JOptionPane.INFORMATION_MESSAGE
                )
            } else {
                val getMethod = result.javaClass.getMethod("get")
                val venue = getMethod.invoke(result) as Venue
                // select in combo if present
                venueCombo.selectedItem = venue
                JOptionPane.showMessageDialog(
                    this,
                    "Suggested venue: ${venue.name}",
                    "Slot Finder",
                    JOptionPane.INFORMATION_MESSAGE
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(
                this,
                "Error calling SlotFinder: ${e.message}",
                "Error",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }

    /**
     * Uses ScheduleOrganiser.scheduleOrginser to assign venues to
     * all events that currently have no venue.
     */
    private fun runScheduler() {
        try {
            val venuesList = venueRepository.findAll()
            val allEvents = eventRepository.findAll()

            val unscheduled = allEvents.filter { it.venue == null }
            val alreadyScheduled = allEvents.filter { it.venue != null }

            if (unscheduled.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "All events already have a venue.",
                    "Scheduler",
                    JOptionPane.INFORMATION_MESSAGE
                )
                return
            }

            val organiserClass = Class.forName("logic.ScheduleOrganiser$")
            val organiserObject = organiserClass.getField("MODULE$").get(null)

            val method = organiserClass.getMethod(
                "scheduleOrginser",
                java.util.List::class.java, // venues
                java.util.List::class.java, // events to schedule
                java.util.List::class.java  // existing events
            )

            val scheduledAny = method.invoke(
                organiserObject,
                venuesList,
                java.util.ArrayList(unscheduled),
                java.util.ArrayList(alreadyScheduled)
            )

            @Suppress("UNCHECKED_CAST")
            val scheduledEvents = scheduledAny as java.util.List<Event>

            // Compute events that could NOT be scheduled
            val notScheduledEvents: List<Event> =
                unscheduled.filter { it !in scheduledEvents }

            // Build a text summary like your println version
            val sb = StringBuilder()

            sb.append("SUGGESTED schedule (no changes saved to DB)\n\n")

            sb.append("Scheduled ${scheduledEvents.size} events (previously without venues):\n")
            for (e in scheduledEvents) {
                sb.append(" - ").append(e.toString()).append("\n")
            }

            sb.append("\nCould NOT schedule ${notScheduledEvents.size} events:\n")
            for (e in notScheduledEvents) {
                sb.append(" - ").append(e.toString()).append("\n")
            }

            // Show it in a scrollable dialog
            val textArea = JTextArea(sb.toString())
            textArea.isEditable = false
            textArea.lineWrap = true
            textArea.wrapStyleWord = true

            val scrollPane = JScrollPane(textArea)
            scrollPane.preferredSize = java.awt.Dimension(600, 300)

            JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Scheduler (preview only)",
                JOptionPane.INFORMATION_MESSAGE
            )

        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(
                this,
                "Error running scheduler: ${e.message}",
                "Error",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }

    private fun assignVenueToSelectedEvent() {
        // 1. Ensure an event row is selected
        val selectedRow = eventsTable.selectedRow
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an event in the table first.",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        // 2. Read event ID from column 0
        val idValue = eventsModel.getValueAt(selectedRow, 0)
        val eventId: Long = when (idValue) {
            is Long -> idValue
            is Int -> idValue.toLong()
            is String -> idValue.toLongOrNull() ?: run {
                JOptionPane.showMessageDialog(
                    this,
                    "Selected event has no valid ID.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                )
                return
            }
            else -> {
                JOptionPane.showMessageDialog(
                    this,
                    "Selected event has no valid ID.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                )
                return
            }
        }

        // 3. Get venue from combo
        val selectedVenue = venueCombo.selectedItem as? Venue
        if (selectedVenue == null || selectedVenue.id == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a venue in the Venue dropdown (and make sure it is saved).",
                "Validation",
                JOptionPane.WARNING_MESSAGE
            )
            return
        }

        try {
            // 4. Call repository method
            val success = eventRepository.assignVenueToEvent(eventId, selectedVenue.id!!)

            if (success) {
                JOptionPane.showMessageDialog(
                    this,
                    "Venue '${selectedVenue.name}' assigned to event (ID $eventId).",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                )
                // Refresh table so the updated venue name is visible
                refreshEvents()
            } else {
                // This is where capacity / clash rules in the repo method show up for the user
                JOptionPane.showMessageDialog(
                    this,
                    "Could not assign venue. It may be too small or already booked on that date.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            JOptionPane.showMessageDialog(
                this,
                "Error assigning venue: ${e.message}",
                "Error",
                JOptionPane.ERROR_MESSAGE
            )
        }
    }
}

