package behavoiral.mediator.chat.repo.impl

import behavoiral.mediator.chat.constants.Constants.CHAT_PATH
import behavoiral.mediator.chat.constants.Constants.USER_PATH
import behavoiral.mediator.chat.model.ChatStorageDto
import behavoiral.mediator.chat.model.GroupDto
import behavoiral.mediator.chat.model.MessageDto
import behavoiral.mediator.chat.model.StudentDto
import behavoiral.mediator.chat.repo.ChatRepository
import readList
import readObject
import saveList
import saveObject

class ChatRepositoryImp : ChatRepository {

    override fun saveUser(user: StudentDto) {
        val users = readList<StudentDto>(USER_PATH).toMutableList()
        if (users.none { it.id == user.id }) {
            users.add(user)
            saveList(users, USER_PATH, replace = true)
        }
    }

    override fun getUsers(): List<StudentDto> = readList(USER_PATH)

    override fun createGroup(group: GroupDto) {
        val storage = readObject(CHAT_PATH, ChatStorageDto())
        if (storage.groups.none { it.id == group.id }) {
            storage.groups.add(group)
            saveObject(storage, CHAT_PATH)
        }
    }

    override fun addUserToGroup(groupId: String, userId: String) {
        val storage = readObject(CHAT_PATH, ChatStorageDto())
        val group = storage.groups.find { it.id == groupId } ?: return
        if (!group.memberIds.contains(userId)) {
            group.memberIds.add(userId)
            saveObject(storage, CHAT_PATH)
        }
    }

    override fun getGroup(groupId: String): GroupDto? {
        return readObject(CHAT_PATH, ChatStorageDto()).groups.find { it.id == groupId }
    }

    override fun saveMessage(message: MessageDto) {
        val storage = readObject(CHAT_PATH, ChatStorageDto())
        storage.messages.add(message)
        saveObject(storage, CHAT_PATH)
    }

    override fun getMessages(groupId: String): List<MessageDto> {
        return readObject(CHAT_PATH, ChatStorageDto()).messages.filter { it.groupId == groupId }
    }
}