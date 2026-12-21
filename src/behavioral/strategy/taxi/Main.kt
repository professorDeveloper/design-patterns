package behavioral.strategy.taxi

import behavioral.strategy.taxi.tariffs.BusinessFare
import behavioral.strategy.taxi.tariffs.ComfortFare
import behavioral.strategy.taxi.tariffs.EconomyFare
import kotlin.math.roundToLong

fun main() {
    val ride = Ride("Chilonzor", "Amir Temur xiyoboni", distanceKm = 9.5, durationMin = 22)

    val tariffs = linkedMapOf(
        "Economy" to EconomyFare(),
        "Comfort" to ComfortFare(),
        "Business" to BusinessFare(),
        "Night (Economy x1.25)" to FareStrategy { (EconomyFare().calculate(it) * 1.25).roundToLong() },
    )

    println("${ride.from} -> ${ride.to} | ${ride.distanceKm} km | ${ride.durationMin} min")
    val order = TaxiOrder(ride, EconomyFare())
    tariffs.forEach { (name, strategy) ->
        order.changeTariff(strategy)
        println("%-22s %s".format(name, order.price().toSom()))
    }

    println("----------------------------------------")

    val shortRide = Ride("Oybek", "Kosmonavtlar", distanceKm = 1.2, durationMin = 4)
    val shortOrder = TaxiOrder(shortRide, EconomyFare())
    println("${shortRide.from} -> ${shortRide.to} | ${shortRide.distanceKm} km | ${shortRide.durationMin} min")
    println("%-22s %s".format("Economy", shortOrder.price().toSom()))
    shortOrder.changeTariff(BusinessFare())
    println("%-22s %s".format("Business (min 40 000)", shortOrder.price().toSom()))
}
