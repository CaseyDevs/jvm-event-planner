package DomainClasses

class Participant (val name: String){
    // ADD RANDOM NAME & MAKE SURE EACH ID IS UNIQUE?

    val id: Int = (0..1000).random()

    override fun toString(): String {
        return "$name (id=$id)"
    }
}