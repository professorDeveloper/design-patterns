package behavioral.visitor.shop

import behavioral.visitor.shop.items.Book
import behavioral.visitor.shop.items.Electronics
import behavioral.visitor.shop.items.Food
import behavioral.visitor.shop.visitors.ReceiptVisitor
import behavioral.visitor.shop.visitors.ShippingVisitor
import behavioral.visitor.shop.visitors.TaxVisitor

fun main() {
    val cart = Cart().apply {
        add(Book("Clean Code", 180_000, author = "Robert C. Martin"))
        add(Electronics("AirPods Pro", 2_900_000, weightKg = 0.3, warrantyMonths = 12))
        add(Food("Qatiq", 12_000, expiresInDays = 3))
        add(Electronics("Monitor 27\"", 3_500_000, weightKg = 6.0, warrantyMonths = 24))
    }

    cart.accept(ReceiptVisitor()).forEach(::println)

    val tax = cart.accept(TaxVisitor()).sum()
    val shipping = cart.accept(ShippingVisitor()).sum()

    println("-".repeat(62))
    println("Mahsulotlar:".padEnd(50) + cart.subtotal.toSom())
    println("QQS (12%):".padEnd(50) + tax.toSom())
    println("Yetkazib berish:".padEnd(50) + shipping.toSom())
    println("Jami:".padEnd(50) + (cart.subtotal + tax + shipping).toSom())
}
