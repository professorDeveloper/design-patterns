package behavoiral.mediator.chat.mediator

import behavoiral.mediator.chat.model.MessageDto
import kotlinx.coroutines.flow.SharedFlow


interface Chat {
    fun createGroup(groupId: String, groupName: String)
    fun addStudentToGroup(groupId: String, user: User)
    fun sendMessage(groupId: String, message: String, sender: User)
    fun observeMessages(): SharedFlow<MessageDto>
    fun isMember(groupId: String, userId: String): Boolean
}