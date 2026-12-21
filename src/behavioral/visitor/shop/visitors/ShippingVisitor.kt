package behavioral.visitor.shop.visitors

import behavioral.visitor.shop.items.Book
import behavioral.visitor.shop.items.Electronics
import behavioral.visitor.shop.items.Food
import kotlin.math.roundToLong

class ShippingVisitor : ItemVisitor<Long> {
    override fun visitBook(book: Book): Long = 10_000

    override fun visitElectronics(electronics: Electronics): Long =
        20_000 + (electronics.weightKg * 5_000).roundToLong()

    override fun visitFood(food: Food): Long = if (food.isPerishable) 25_000 else 12_000
}
