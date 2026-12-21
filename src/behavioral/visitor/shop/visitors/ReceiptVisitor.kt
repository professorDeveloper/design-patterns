package behavioral.visitor.shop.visitors

import behavioral.visitor.shop.items.Book
import behavioral.visitor.shop.items.Electronics
import behavioral.visitor.shop.items.Food
import behavioral.visitor.shop.toSom

class ReceiptVisitor : ItemVisitor<String> {
    override fun visitBook(book: Book): String =
        "Kitob       | ${book.name} (${book.author})".padEnd(WIDTH) + book.price.toSom()

    override fun visitElectronics(electronics: Electronics): String =
        "Elektronika | ${electronics.name}, kafolat ${electronics.warrantyMonths} oy".padEnd(WIDTH) + electronics.price.toSom()

    override fun visitFood(food: Food): String =
        "Oziq-ovqat  | ${food.name}, ${food.expiresInDays} kun saqlanadi".padEnd(WIDTH) + food.price.toSom()

    private companion object {
        const val WIDTH = 50
    }
}
