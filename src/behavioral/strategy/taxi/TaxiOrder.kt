package behavioral.strategy.taxi

class TaxiOrder(
    private val ride: Ride,
    private var fareStrategy: FareStrategy,
) {
    fun changeTariff(strategy: FareStrategy) {
        fareStrategy = strategy
    }

    fun price(): Long = fareStrategy.calculate(ride)
}
