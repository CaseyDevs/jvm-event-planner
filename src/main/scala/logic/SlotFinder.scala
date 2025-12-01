package logic

import domainclasses.Venue
import domainclasses.Event
import java.time.LocalDate

import scala.jdk.CollectionConverters._

object SlotFinder {

  /**
   *
   * @param venues List of all available venues
   * @param existingEvents List of all events
   * @param requiredCapacity Minimum capacity needed
   * @return Option containing the first available venue (None if not found)
   */
  def findFirstAvailableVenue(
                                venues: java.util.List[Venue],
                                existingEvents: java.util.List[Event],
                                date: LocalDate,
                                requiredCapacity: Int
                             ): Option[Venue] = {

    val venueList = venues.asScala.toList
    val eventList = existingEvents.asScala.toList

    val availableVenues = venueList.filter { venue =>
      val hasConflict = eventList.exists { e =>
        e != null &&
          e.getVenue != null &&
          e.getEventDate != null &&
          e.getVenue == venue &&
          e.getEventDate.isEqual(date)
      }
      !hasConflict
    }

    val suitableVenues = availableVenues.filter(v => v != null && v.getCapacity >= requiredCapacity)
    if (suitableVenues.isEmpty) return None

    suitableVenues.headOption
  }

  import scala.jdk.CollectionConverters._
  import scala.collection.mutable.ListBuffer

  def scheduleOrginser(
                        venues: java.util.List[Venue],
                        events: java.util.List[Event],
                        existingVenues: java.util.List[Venue], // kept for spec compatibility
                        existingEvents: java.util.List[Event]
                      ): java.util.List[Event] = {

    // Convert incoming Java lists to Scala lists
    val venueList         = venues.asScala.toList
    val eventList         = events.asScala.toList
    val existingEventList = existingEvents.asScala.toList

    // Track all events that are already scheduled + newly scheduled ones
    val scheduledEventsBuffer: ListBuffer[Event] =
      ListBuffer.from(existingEventList)

    // This will store only the events that we successfully schedule in this call
    val newlyScheduledEvents: ListBuffer[Event] =
      ListBuffer.empty[Event]

    // Iterate over the list of events to schedule
    for (event <- eventList) {
      if (event != null && event.getEventDate != null) {

        // Capacity requirement for this event
        val requiredCapacity: Int = event.getCapacity

        // Find a suitable and conflict-free venue
        val optionVenue =
          findFirstAvailableVenue(
            venueList.asJava,                // convert back to Java list
            scheduledEventsBuffer.asJava,    // use current scheduled list for conflict checking
            event.getEventDate,
            requiredCapacity
          )

        optionVenue.foreach { venue =>
          // Assign the selected venue to the event
          event.setVenue(venue)

          // Add this event to the global scheduled buffer so future events see the conflict
          scheduledEventsBuffer += event

          // Add to the list of events scheduled in this run
          newlyScheduledEvents += event
        }
      }
    }

    // Return only the events that we successfully scheduled (with venues assigned)
    newlyScheduledEvents.asJava
  }


}