package logic

import domainclasses.Event
import domainclasses.Venue
import logic.SlotFinder.findFirstAvailableVenue

import scala.jdk.CollectionConverters._
import scala.collection.mutable.ListBuffer

object ScheduleOrganiser {
  /**
   *
   * @param venues List of all available venues
   * @param events List of events to be scheduled
   * @param existingEvents List of all events
   * @return Option containing the first available venue (None if not found)
   */
  def scheduleOrginser(
                        venues: java.util.List[Venue],
                        events: java.util.List[Event],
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
            venueList.asJava,
            scheduledEventsBuffer.asJava,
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
