package behavoiral.state

import kotlin.math.sqrt


class Sleeping : Activity {
    override fun justDoIt() {
        println("Sleeping...")
    }
}

fun main(args: Array<String>) {
    val a = 8.0
    val x = 10.0
    val y = (4 * x) + sqrt(x + a)
          println(y)
}