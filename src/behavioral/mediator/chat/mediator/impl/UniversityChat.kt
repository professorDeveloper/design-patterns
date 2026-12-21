package behavioral.mediator.chat.mediator.impl

import behavioral.mediator.chat.mediator.User
import behavioral.mediator.chat.mediator.Chat
import behavioral.mediator.chat.model.GroupDto
import behavioral.mediator.chat.model.MessageDto
import behavioral.mediator.chat.model.StudentDto
import behavioral.mediator.chat.repo.ChatRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class UniversityChat(
    private val repository: ChatRepository
) : Chat {

    private val _messagesFlow = MutableSharedFlow<MessageDto>(extraBufferCapacity = 64)

    override fun createGroup(groupId: String, groupName: String) {
        repository.createGroup(GroupDto(id = groupId, name = groupName))
    }

    override fun addStudentToGroup(groupId: String, user: User) {
        repository.saveUser(StudentDto(id = user.id, name = user.name))
        repository.addUserToGroup(groupId, user.id)
    }

    override fun sendMessage(groupId: String, message: String, sender: User) {
        if (!isMember(groupId, sender.id)) {
            println("[Xatolik] ${sender.name} '$groupId' guruhida emas!")
            return
        }
        val msg = MessageDto(
            groupId = groupId,
            senderId = sender.id,
            senderName = sender.name,
            text = message
        )
        repository.saveMessage(msg)
        _messagesFlow.tryEmit(msg)
    }

    override fun observeMessages(): SharedFlow<MessageDto> = _messagesFlow.asSharedFlow()

    override fun isMember(groupId: String, userId: String): Boolean {
        return repository.getGroup(groupId)?.memberIds?.contains(userId) == true
    }
}