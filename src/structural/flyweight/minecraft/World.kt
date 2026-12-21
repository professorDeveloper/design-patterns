package structural.flyweight.minecraft

class World {
    private val blocks = arrayListOf<Block>()

    fun addBlock(x: Int, y: Int, z: Int, category: BlockCategory) {
        val block = Block(BlockFactory.createBlockType(category), x, y, z)
        blocks.add(block)
    }

    fun getBlocks(): List<Block> {
        return blocks
    }

    fun render() {
        for (block in blocks) {
            println("Rendering ${block.type.name} (${block.type.color}) at (${block.x}, ${block.y}, ${block.z})")
        }
    }
}
