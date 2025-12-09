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
   * @param date Date for which the slots are being searched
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


    // Filter out venues that do not have enough capacity
    val suitableVenues = venueList.filter(v => v != null && v.getCapacity >= requiredCapacity)

    // Filter out venues that have conflicts with existing events
    val availableVenues = suitableVenues.filter { venue =>
      val hasConflict = eventList.exists { e =>
        e != null &&
          e.getVenue != null &&
          e.getEventDate != null &&
          e.getVenue.getId == venue.getId &&
          e.getEventDate.isEqual(date)
      }
      !hasConflict
    }

    if (availableVenues.isEmpty) return None

    availableVenues.headOption
  }
}