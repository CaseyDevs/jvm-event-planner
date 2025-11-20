import DomainClasses.Event
import DomainClasses.Participant
import DomainClasses.Venue

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {

    val venue = Venue("Main Hall", "London", capacity = 50)

    val event = Event("party", "party", "london", "10.30", "11.30", venue )
    println(event.venue.name)


    println("Venue: $venue")

}