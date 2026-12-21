package behavioral.strategy.taxi.tariffs

import behavioral.strategy.taxi.FareStrategy
import behavioral.strategy.taxi.Ride
import kotlin.math.roundToLong

class ComfortFare : FareStrategy {
    override fun calculate(ride: Ride): Long =
        BASE + (ride.distanceKm * PER_KM).roundToLong() + ride.durationMin * PER_MINUTE

    private companion object {
        const val BASE = 8_000L
        const val PER_KM = 2_800.0
        const val PER_MINUTE = 400L
    }
}
