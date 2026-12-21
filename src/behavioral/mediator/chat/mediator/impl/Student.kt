package behavioral.mediator.chat.mediator.impl

import behavioral.mediator.chat.mediator.Chat
import behavioral.mediator.chat.mediator.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class Student(
    override val id: String,
    override val name: String,
    private val chat: Chat,
    private val scope: CoroutineScope
) : User {

    override fun sendMessage(groupId: String, message: String) {
        chat.sendMessage(groupId, message, this)
    }

    override fun receiveMessage(): Job {
        return scope.launch {
            chat.observeMessages().collect { msg ->
                val isForMe = chat.isMember(msg.groupId, id) && msg.senderId != id
                if (isForMe) {
                    println("[${msg.groupId}] ${msg.senderName}: ${msg.text}")
                }
            }
        }
    }
}