package behavoiral.mediator.chat.model

data class ChatStorageDto(
    val groups: MutableList<GroupDto> = mutableListOf(),
    val messages: MutableList<MessageDto> = mutableListOf()
)