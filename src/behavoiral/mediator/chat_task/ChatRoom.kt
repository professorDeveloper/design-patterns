package behavoiral.mediator.chat_task

class ChatRoom {
    private val users = mutableListOf<Student>()

    fun join(student: Student) {
        users.add(student)
    }

    fun send(message: String, sender: Student) {
        users.filter { it != sender }.forEach { receiver ->
            receiver.receive(message, from = sender.name)
        }
    }
}

class Student(val name: String, private val chat: ChatRoom) {
    fun send(text: String) {
        println("$name  : $text")
        chat.send(text, sender = this)
    }

    fun receive(text: String, from: String) {
        println("   -> $name listened ($from from): $text")
    }
}

fun main() {
    val chat = ChatRoom()
    val azamov = Student("Azamov", chat)
    val khan = Student("Khan", chat)
    val genisys = Student("Genisys", chat)

    chat.join(azamov)
    chat.join(khan)
    chat.join(genisys)

    azamov.send("Salom hammaga!")
}