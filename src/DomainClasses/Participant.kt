package DomainClasses

class Participant (){
    // ADD RANDOM NAME & MAKE SURE EACH ID IS UNIQUE?

    val id = (0..1000).random();

    fun getId(): Int {
        return id;
    }
}