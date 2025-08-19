package de.exory.gamevault

open class Vehicle(
    var brand : String,
    var model : String,
){
    open fun getDetails(): String{
        return "Marke: $brand Model: $model"
    }
}

class Car(
    var numberOfSeats : Int,
    brand: String,
    model: String,
): Vehicle(brand,model){
    override fun getDetails(): String {
        return "Marke: $brand Model: $model Sitze: $numberOfSeats"
    }
}

fun main(){
    var testVehicle = Vehicle("TillsBrand","TestModel")
    println(testVehicle.getDetails())
    var tillsAuto = Car(3,"TillsBrand","NeuesteModelVonTill")
    println(tillsAuto.getDetails())
}