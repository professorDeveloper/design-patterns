package behavioral.visitor.shop.items

import behavioral.visitor.shop.visitors.ItemVisitor

sealed interface Item {
    val name: String
    val price: Long
    fun <R> accept(visitor: ItemVisitor<R>): R
}
