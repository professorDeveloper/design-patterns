package behavioral.mediator.chat.model

data class GroupDto(
    val id: String,
    val name: String,
    val memberIds: MutableList<String> = mutableListOf()
)