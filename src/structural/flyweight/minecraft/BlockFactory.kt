package structural.flyweight.minecraft

object BlockFactory {
    private val blockTypesCache = mutableMapOf<BlockCategory, BlockType>()

    val uniqueTypeCount: Int
        get() = blockTypesCache.size

    fun createBlockType(category: BlockCategory): BlockType {
        return blockTypesCache.getOrPut(category) {
            BlockType(category.name, category.texture, category.color)
        }
    }
}
