package DomainClasses

class Venue(
    val name: String,
    val address: String,
    val capacity: Int
) {
    override fun toString(): String {
        return "name: $name, address: $address, capacity: $capacity"
    }
}
