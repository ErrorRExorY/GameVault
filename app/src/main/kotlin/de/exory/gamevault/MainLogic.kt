package de.exory.gamevault

fun main() {

    var person1 = Person("Till",29)
    var person2 = Person("Renan",35)
    var person3 = person1
    person1.introduce()
    person1.age += 1
    person3.name = "Test"
    person1.introduce()

    var user1 = User("Till",29,"Till@test.com","1234")
    var user2 = user1.copy()
    user2.userName = "Crazy Till"

    var richtung : Directions = Directions.NORTH
    var counter = 0
    for (direction in Directions.entries){
        counter++
        println("$counter: $direction")
    }

    println(user1)
    println(user2)

    var eni = Dog(2,true,"Eni","FoxRed")
    eni.age
    println("${eni.name} ist ${eni.age} jahre alt")
    eni.hasBirthday()
    println("${eni.name} ist ${eni.age} jahre alt")

    var tillsBike = Bike()
    var renansBike = Bike()
    var tillsScooter = Scooter()
    tillsBike.drive()
    tillsScooter.drive()
    var meinName : String = "Till"
    meinName.greet()
}

fun String.greet(){
    println("Hallo $this ! ")
}



interface Driveable{
    fun drive()
}
class Scooter():Driveable{
    override fun drive() {
        println("Der Scooter fährt")
    }

}

class Bike():Driveable{
    override fun drive() {
        println("Das Bike fährt")
    }

    init {
        Bike.addBikeToCounter()
    }

    companion object{
        var count : Int = 0
        fun addBikeToCounter(){
            count++
            println("Gerade haben wir $count Bikes in unserer App")
        }
    }
}

open class Animal(
    var age: Int,
    var sleeping: Boolean
){
    fun hasBirthday(){
        age++
    }
}

class Dog(
    age : Int,
    sleeping: Boolean,
    var name : String,
    var color : String
) : Animal(age,sleeping)



enum class Directions{
    NORTH,WEST,SOUTH,EAST
}

data class User(
    var userName: String,
    var age: Int,
    var email: String,
    var password: String,
)

class Person(
    var name: String,
    var age: Int
){
    init {
        println("Object created")
    }
    fun introduce(){
        println("Hey ich bin $name, und ich bin $age Jahre \"alt.\"")
    }
}

