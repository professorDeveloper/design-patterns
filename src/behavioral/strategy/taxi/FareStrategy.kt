package behavioral.strategy.taxi

fun interface FareStrategy {
    fun calculate(ride: Ride): Long
}
