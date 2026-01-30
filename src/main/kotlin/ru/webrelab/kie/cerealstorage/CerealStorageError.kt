package ru.webrelab.kie.cerealstorage

enum class CerealStorageError(val message: String) {
    NEGATIVE_CONTAINER_CAPACITY("Ёмкость контейнера не может быть отрицательной"),
    STORAGE_TOO_SMALL("Ёмкость хранилища не должна быть меньше ёмкости одного контейнера"),
    NEGATIVE_CEREAL_AMOUNT("Количество крупы не может быть отрицательным"),
    NO_SPACE_FOR_NEW_CONTAINER("Недостаточно места для нового контейнера"),
    CONTAINER_NOT_FOUND("Контейнер для данной крупы отсутствует")
}