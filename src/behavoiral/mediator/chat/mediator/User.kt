package behavoiral.mediator.chat.mediator

import kotlinx.coroutines.Job

interface User {
    val id: String
    val name: String
    fun sendMessage(groupId: String, message: String)
    fun receiveMessage(): Job
}