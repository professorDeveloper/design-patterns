package structural.flyweight.minecraft

fun main(args: Array<String>) {
    val world = World()
    world.addBlock(0, 0, 0, BlockCategory.GRASS)
    world.addBlock(1, 0, 0, BlockCategory.GRASS)
    world.addBlock(2, 0, 0, BlockCategory.STONE)
    world.addBlock(3, 0, 0, BlockCategory.GRASS)
    world.addBlock(4, 0, 0, BlockCategory.DIRT)

    world.render()

    val blocks = world.getBlocks()
    println("Grass #1 va Grass #2 bitta BlockType'mi: ${blocks[0].type === blocks[1].type}")
    println("Grass #1 va Grass #4 bitta BlockType'mi: ${blocks[0].type === blocks[3].type}")
    println("Grass va Stone bitta BlockType'mi: ${blocks[0].type === blocks[2].type}")
    println("Bloklar soni: ${blocks.size}, noyob BlockType soni: ${BlockFactory.uniqueTypeCount}")
}
