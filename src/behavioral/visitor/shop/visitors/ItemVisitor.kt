package behavioral.visitor.shop.visitors

import behavioral.visitor.shop.items.Book
import behavioral.visitor.shop.items.Electronics
import behavioral.visitor.shop.items.Food

interface ItemVisitor<R> {
    fun visitBook(book: Book): R
    fun visitElectronics(electronics: Electronics): R
    fun visitFood(food: Food): R
}
