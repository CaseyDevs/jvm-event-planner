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
                                requiredCapacity: Int
                             ): Option[Venue] = {

    val venueList = venues.asScala.toList
    val eventList = existingEvents.asScala.toList

    val searchStartDate = LocalDate.now()

    val availableVenues = venueList.filter { venue =>
      val hasConflict = eventList.exists { e =>
        e != null &&
          e.getVenue != null &&
          e.getEventDate != null &&
          e.getVenue == venue &&
          e.getEventDate.isEqual(searchStartDate)
      }
      !hasConflict
    }

    val suitableVenues = availableVenues.filter(v => v != null && v.getCapacity >= requiredCapacity)
    if (suitableVenues.isEmpty) return None

    suitableVenues.headOption
  }
  def testSlotFinder() = {
    println("SlotFinder is working!")
  }
}