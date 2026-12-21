package behavioral.visitor.shop.items

import behavioral.visitor.shop.visitors.ItemVisitor

data class Book(
    override val name: String,
    override val price: Long,
    val author: String,
) : Item {
    override fun <R> accept(visitor: ItemVisitor<R>): R = visitor.visitBook(this)
}
