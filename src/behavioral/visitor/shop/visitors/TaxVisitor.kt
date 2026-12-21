package behavioral.visitor.shop.visitors

import behavioral.visitor.shop.items.Book
import behavioral.visitor.shop.items.Electronics
import behavioral.visitor.shop.items.Food

class TaxVisitor : ItemVisitor<Long> {
    override fun visitBook(book: Book): Long = 0

    override fun visitElectronics(electronics: Electronics): Long = electronics.price * VAT_PERCENT / 100

    override fun visitFood(food: Food): Long = food.price * VAT_PERCENT / 100

    private companion object {
        const val VAT_PERCENT = 12
    }
}
