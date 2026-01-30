package ru.webrelab.kie.cerealstorage

class CerealStorageImpl(
    override val containerCapacity: Float,
    override val storageCapacity: Float
) : CerealStorage {

    private val storage = mutableMapOf<Cereal, Float>()

    init {
        require(containerCapacity >= 0) {
            CerealStorageError.NEGATIVE_CONTAINER_CAPACITY.message
        }
        require(storageCapacity >= containerCapacity) {
            CerealStorageError.STORAGE_TOO_SMALL.message
        }
    }

    override fun addCereal(cereal: Cereal, amount: Float): Float {
        require(amount >= 0) {
            CerealStorageError.NEGATIVE_CEREAL_AMOUNT.message
        }
        if (amount == 0f) return 0f

        val currentAmount = storage[cereal] ?: run {
            ensureSpaceForNewContainer()
            storage[cereal] = 0f
            0f
        }

        val freeSpace = containerCapacity - currentAmount
        val added = minOf(amount, freeSpace)
        storage[cereal] = currentAmount + added

        return amount - added
    }

    override fun getCereal(cereal: Cereal, amount: Float): Float {
        require(amount >= 0) {
            CerealStorageError.NEGATIVE_CEREAL_AMOUNT.message
        }

        val current = storage[cereal] ?: return 0f
        val taken = minOf(amount, current)

        storage[cereal] = current - taken
        return taken
    }

    override fun removeContainer(cereal: Cereal): Boolean {
        val current = storage[cereal] ?: return false
        if (current > 0f) return false

        storage.remove(cereal)
        return true
    }

    override fun getAmount(cereal: Cereal): Float =
        storage[cereal] ?: 0f

    override fun getSpace(cereal: Cereal): Float {
        val current = storage[cereal]
            ?: throw IllegalStateException(
                CerealStorageError.CONTAINER_NOT_FOUND.message
            )

        return containerCapacity - current
    }

    override fun toString(): String =
        storage.entries.joinToString(
            prefix = "CerealStorage(",
            postfix = ")"
        ) { (cereal, amount) ->
            "${cereal.local}: ${"%.2f".format(amount)}"
        }

    private fun ensureSpaceForNewContainer() {
        val usedCapacity = storage.size * containerCapacity
        if (usedCapacity + containerCapacity > storageCapacity) {
            throw IllegalStateException(
                CerealStorageError.NO_SPACE_FOR_NEW_CONTAINER.message
            )
        }
    }
}
