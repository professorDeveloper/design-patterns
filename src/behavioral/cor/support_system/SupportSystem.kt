package behavioral.cor.support_system

import behavioral.cor.support_system.handlers.ChatBot
import behavioral.cor.support_system.handlers.Manager
import behavioral.cor.support_system.handlers.Operator
import behavioral.cor.support_system.handlers.SupportHandler

class SupportSystem {
    private val chain: SupportHandler = ChatBot().apply {
        setNext(Operator()).setNext(Manager())
    }

    fun submit(ticket: Ticket) {
        chain.handleTicket(ticket)
    }
}