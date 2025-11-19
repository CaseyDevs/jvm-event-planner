import DomainClasses.Event
import DomainClasses.Participant
import DomainClasses.Venue

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val participent = Participant("siar")
    val array = arrayOf(participent)

    val event = Event("party", "party", "london", array, "10.30", "11.30")
    println(event.toString())

    val venue = Venue("Main Hall", "London", capacity = 50)

    println("Venue: $venue")
    println("Number of participants: ${array.size}")
    println("Within capacity: ${array.size <= venue.capacity}")

}