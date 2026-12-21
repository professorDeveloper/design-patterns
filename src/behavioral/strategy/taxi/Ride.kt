package behavioral.strategy.taxi

data class Ride(
    val from: String,
    val to: String,
    val distanceKm: Double,
    val durationMin: Int,
)
