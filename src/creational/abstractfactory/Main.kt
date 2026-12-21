package creational.abstractfactory

import creational.abstractfactory.client.CheckoutService
import creational.abstractfactory.factory.ClickFactory
import creational.abstractfactory.factory.PaymeFactory
import java.math.BigDecimal

fun main() {
    val clickCheckout = CheckoutService(ClickFactory())
    clickCheckout.pay(BigDecimal(100))
    clickCheckout.refund(BigDecimal(40))

    val paymeCheckout = CheckoutService(PaymeFactory())
    paymeCheckout.pay(BigDecimal(100))
    paymeCheckout.refund(BigDecimal(40))
}
