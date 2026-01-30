package ru.webrelab.kie.cerealstorage

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

private const val DELTA = 0.01f

class CerealStorageImplTest {

    private lateinit var storage: CerealStorage

    @BeforeEach
    fun setUp() {
        storage = CerealStorageImpl(
            containerCapacity = 10f,
            storageCapacity = 20f
        )
    }

    // ----------------- addCereal success -----------------
    @Test
    fun `addCereal creates container and adds cereal`() {
        val remainder = storage.addCereal(Cereal.RICE, 5f)
        assertEquals(0f, remainder, DELTA)
        assertEquals(5f, storage.getAmount(Cereal.RICE), DELTA)
    }

    @Test
    fun `addCereal fills container and returns remainder`() {
        val remainder = storage.addCereal(Cereal.RICE, 15f)
        assertEquals(5f, remainder, DELTA)
        assertEquals(10f, storage.getAmount(Cereal.RICE), DELTA)
    }

    @Test
    fun `addCereal adds to existing container`() {
        storage.addCereal(Cereal.RICE, 4f)
        storage.addCereal(Cereal.RICE, 3f)
        assertEquals(7f, storage.getAmount(Cereal.RICE), DELTA)
    }

    // ----------------- addCereal errors (parameterized) -----------------
    @ParameterizedTest(name = "addCereal({0}, {1}) throws {2}")
    @MethodSource("addCerealNegativeAmountCases")
    fun `addCereal throws for negative amount`(
        cereal: Cereal,
        amount: Float,
        expectedError: CerealStorageError
    ) {
        val exception = assertThrows<IllegalArgumentException> {
            storage.addCereal(cereal, amount)
        }
        assertEquals(expectedError.message, exception.message)
    }

    @ParameterizedTest(name = "addCereal({0}) throws NO_SPACE_FOR_NEW_CONTAINER")
    @MethodSource("addCerealNoSpaceCases")
    fun `addCereal throws when no space for new container`(
        cereal: Cereal
    ) {
        // Заполняем хранилище двумя контейнерами
        storage.addCereal(Cereal.RICE, 1f)
        storage.addCereal(Cereal.BUCKWHEAT, 1f)

        val exception = assertThrows<IllegalStateException> {
            storage.addCereal(cereal, 1f)
        }
        assertEquals(CerealStorageError.NO_SPACE_FOR_NEW_CONTAINER.message, exception.message)
    }

    // ----------------- getCereal success -----------------
    @Test
    fun `getCereal returns requested amount`() {
        storage.addCereal(Cereal.RICE, 8f)
        val taken = storage.getCereal(Cereal.RICE, 5f)
        assertEquals(5f, taken, DELTA)
        assertEquals(3f, storage.getAmount(Cereal.RICE), DELTA)
    }

    @Test
    fun `getCereal returns all if requested more than exists`() {
        storage.addCereal(Cereal.RICE, 4f)
        val taken = storage.getCereal(Cereal.RICE, 10f)
        assertEquals(4f, taken, DELTA)
        assertEquals(0f, storage.getAmount(Cereal.RICE), DELTA)
    }

    // ----------------- getCereal errors (parameterized) -----------------
    @ParameterizedTest(name = "getCereal({0}, {1}) throws NEGATIVE_CEREAL_AMOUNT")
    @MethodSource("negativeAmountCases")
    fun `getCereal throws for negative amount`(cereal: Cereal, amount: Float) {
        val exception = assertThrows<IllegalArgumentException> {
            storage.getCereal(cereal, amount)
        }
        assertEquals(CerealStorageError.NEGATIVE_CEREAL_AMOUNT.message, exception.message)
    }

    // ----------------- getSpace success -----------------
    @Test
    fun `getSpace returns available space`() {
        storage.addCereal(Cereal.RICE, 6f)
        assertEquals(4f, storage.getSpace(Cereal.RICE), DELTA)
    }

    // ----------------- getSpace errors (parameterized) -----------------
    @ParameterizedTest(name = "getSpace({0}) throws CONTAINER_NOT_FOUND")
    @MethodSource("getSpaceErrorCases")
    fun `getSpace throws if container not found`(cereal: Cereal) {
        val exception = assertThrows<IllegalStateException> {
            storage.getSpace(cereal)
        }
        assertEquals(CerealStorageError.CONTAINER_NOT_FOUND.message, exception.message)
    }

    // ----------------- removeContainer -----------------
    @Test
    fun `removeContainer removes empty container`() {
        storage.addCereal(Cereal.RICE, 3f)
        storage.getCereal(Cereal.RICE, 3f)
        assertTrue(storage.removeContainer(Cereal.RICE))
        assertEquals(0f, storage.getAmount(Cereal.RICE), DELTA)
    }

    @Test
    fun `removeContainer returns false if container not empty`() {
        storage.addCereal(Cereal.RICE, 2f)
        assertFalse(storage.removeContainer(Cereal.RICE))
    }

    @Test
    fun `removeContainer returns false if container does not exist`() {
        assertFalse(storage.removeContainer(Cereal.RICE))
    }

    // ----------------- getAmount -----------------
    @Test
    fun `getAmount returns zero if container does not exist`() {
        assertEquals(0f, storage.getAmount(Cereal.RICE), DELTA)
    }

    // ----------------- MethodSources -----------------
    companion object {

        @JvmStatic
        fun addCerealNegativeAmountCases() = listOf(
            Arguments.of(Cereal.RICE, -1f, CerealStorageError.NEGATIVE_CEREAL_AMOUNT),
            Arguments.of(Cereal.BUCKWHEAT, -10f, CerealStorageError.NEGATIVE_CEREAL_AMOUNT)
        )

        @JvmStatic
        fun addCerealNoSpaceCases() = listOf(
            Cereal.MILLET,
            Cereal.PEAS,
            Cereal.BULGUR
        )

        @JvmStatic
        fun negativeAmountCases() = listOf(
            Arguments.of(Cereal.RICE, -5f)
        )

        @JvmStatic
        fun getSpaceErrorCases() = listOf(
            Cereal.RICE,
            Cereal.MILLET,
            Cereal.PEAS
        )
    }
}
