package behavioral.cor.support_system.handlers

import behavioral.cor.support_system.Ticket
import behavioral.cor.support_system.TicketLevel

class Operator : SupportHandler() {
    override fun canHandle(ticket: Ticket): Boolean = ticket.level == TicketLevel.MEDIUM

    override fun processTicket(ticket: Ticket) {
        println("[Operator] Tiket #${ticket.id} hal qilindi: ${ticket.message}")
    }
}
