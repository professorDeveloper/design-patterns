package behavioral.cor.support_system.handlers

import behavioral.cor.support_system.Ticket
import behavioral.cor.support_system.TicketLevel

class Manager : SupportHandler() {
    override fun canHandle(ticket: Ticket): Boolean = ticket.level == TicketLevel.HIGH

    override fun processTicket(ticket: Ticket) {
        println("[Menejer] Tiket #${ticket.id} hal qilindi: ${ticket.message}")
    }
}
