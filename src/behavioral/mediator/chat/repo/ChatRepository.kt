package behavioral.mediator.chat.repo

import behavioral.mediator.chat.model.GroupDto
import behavioral.mediator.chat.model.MessageDto
import behavioral.mediator.chat.model.StudentDto


interface ChatRepository {
    fun saveUser(user: StudentDto)
    fun getUsers(): List<StudentDto>
    fun createGroup(group: GroupDto)
    fun addUserToGroup(groupId: String, userId: String)
    fun getGroup(groupId: String): GroupDto?
    fun saveMessage(message: MessageDto)
    fun getMessages(groupId: String): List<MessageDto>
}