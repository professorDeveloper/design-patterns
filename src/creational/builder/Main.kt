package creational.builder

fun main(args: Array<String>) {
    val director = Director()

    director.setWebsite(SimpleWebsiteBuilder())
    println(director.buildWebsite())

    director.setWebsite(EnterpriseWebsiteBuilder())
    println(director.buildWebsite())
}
