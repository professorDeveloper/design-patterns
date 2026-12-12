package behavoiral.mediator.chat.repo

import behavoiral.mediator.chat.model.GroupDto
import behavoiral.mediator.chat.model.MessageDto
import behavoiral.mediator.chat.model.StudentDto


interface ChatRepository {
    fun saveUser(user: StudentDto)
    fun getUsers(): List<StudentDto>
    fun createGroup(group: GroupDto)
    fun addUserToGroup(groupId: String, userId: String)
    fun getGroup(groupId: String): GroupDto?
    fun saveMessage(message: MessageDto)
    fun getMessages(groupId: String): List<MessageDto>
}