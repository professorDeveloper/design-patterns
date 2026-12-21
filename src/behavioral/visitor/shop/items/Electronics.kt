package behavioral.visitor.shop.items

import behavioral.visitor.shop.visitors.ItemVisitor

data class Electronics(
    override val name: String,
    override val price: Long,
    val weightKg: Double,
    val warrantyMonths: Int,
) : Item {
    override fun <R> accept(visitor: ItemVisitor<R>): R = visitor.visitElectronics(this)
}
