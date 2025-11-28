import DomainClasses.Event
import DomainClasses.Participant
import DomainClasses.Venue

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {

    val venue = Venue("Main Hall", "London", capacity = 2)

    val event = Event("party", "social", "london", "10.30", "11.30", venue )

    val p1 = Participant("Sukhi")
    val p2 = Participant("Alex")
    val p3 = Participant("Third Person")

    println("Adding p1: ${event.addParticipant(p1)}")  // true
    println("Adding p2: ${event.addParticipant(p2)}")  // true
    println("Adding p3: ${event.addParticipant(p3)}")  // false, full

    println(event.toString())
    println("Participants: ${event.getParticipants()}")


}