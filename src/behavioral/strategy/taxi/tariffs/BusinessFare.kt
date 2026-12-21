package behavioral.strategy.taxi.tariffs

import behavioral.strategy.taxi.FareStrategy
import behavioral.strategy.taxi.Ride
import kotlin.math.roundToLong

class BusinessFare : FareStrategy {
    override fun calculate(ride: Ride): Long {
        val fare = BASE + (ride.distanceKm * PER_KM).roundToLong() + ride.durationMin * PER_MINUTE
        return maxOf(fare, MIN_FARE)
    }

    private companion object {
        const val BASE = 15_000L
        const val PER_KM = 4_500.0
        const val PER_MINUTE = 600L
        const val MIN_FARE = 40_000L
    }
}
