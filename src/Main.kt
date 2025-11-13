import DomainClasses.Event
import DomainClasses.Participant

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    val participent = Participant("siar")
    val array = arrayOf(participent)

    val event = Event("party", "party", "london", array, "10.30", "11.30")
    println(event.toString())

}