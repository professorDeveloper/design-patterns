package behavioral.visitor.shop.items

import behavioral.visitor.shop.visitors.ItemVisitor

data class Food(
    override val name: String,
    override val price: Long,
    val expiresInDays: Int,
) : Item {
    val isPerishable: Boolean
        get() = expiresInDays <= 3

    override fun <R> accept(visitor: ItemVisitor<R>): R = visitor.visitFood(this)
}
