package behavioral.cor.support_system.handlers

import behavioral.cor.support_system.Ticket
import behavioral.cor.support_system.TicketLevel

class ChatBot : SupportHandler() {
    override fun canHandle(ticket: Ticket): Boolean = ticket.level == TicketLevel.LOW

    override fun processTicket(ticket: Ticket) {
        println("[Bot] Tiket #${ticket.id} hal qilindi: ${ticket.message}")
    }
}
