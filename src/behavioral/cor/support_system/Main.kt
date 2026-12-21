package behavioral.cor.support_system

fun main() {
    val supportSystem = SupportSystem()
    val tickets = listOf(
        Ticket(1, "Parolni qanday o'zgartiraman?", TicketLevel.LOW),
        Ticket(2, "To'lov o'tmadi", TicketLevel.MEDIUM),
        Ticket(3, "Pulni qaytarish", TicketLevel.HIGH),
        Ticket(4, "Ma'lumotlar sizib chiqdi", TicketLevel.CRITICAL)
    )

    tickets.forEach {
        supportSystem.submit(it)
    }
}
