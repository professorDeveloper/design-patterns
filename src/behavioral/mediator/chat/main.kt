package behavioral.mediator.chat

import behavioral.mediator.chat.mediator.impl.Student
import behavioral.mediator.chat.mediator.impl.UniversityChat
import behavioral.mediator.chat.repo.impl.ChatRepositoryImp
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.time.Duration.Companion.milliseconds

fun main(args: Array<String>) {
    runBlocking {
        val repository = ChatRepositoryImp()
        val universityChat = UniversityChat(repository)

        val groupId = "group1"
        universityChat.createGroup(groupId, "Kotlin Learn")

        val student1 = Student(id = "s1", name = "Khusan", chat = universityChat, scope = this)
        val student2 = Student(id = "s2", name = "Azamov", chat = universityChat, scope = this)

        universityChat.addStudentToGroup(groupId, student1)
        universityChat.addStudentToGroup(groupId, student2)
        val job1 = student1.receiveMessage()
        val job2 = student2.receiveMessage()

        delay(2500.milliseconds)

        student1.sendMessage(groupId, "Salom Khusan, darsga tayyormisan?")
        delay(300.milliseconds)
        student2.sendMessage(groupId, "Salom Azamov! Ha, tayyorman.")
        delay(300.milliseconds)


        job1.cancel()
        job2.cancel()
    }
}