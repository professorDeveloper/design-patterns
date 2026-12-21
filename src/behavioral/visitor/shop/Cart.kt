package behavioral.visitor.shop

import behavioral.visitor.shop.items.Item
import behavioral.visitor.shop.visitors.ItemVisitor

class Cart {
    private val items = mutableListOf<Item>()

    fun add(item: Item) {
        items.add(item)
    }

    val subtotal: Long
        get() = items.sumOf { it.price }

    fun <R> accept(visitor: ItemVisitor<R>): List<R> = items.map { it.accept(visitor) }
}
