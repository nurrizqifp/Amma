package id.amma.domain.model

data class Ayah(
    val id: Int,
    val text: String,
    val translation: String,
)

data class Surah(
    val index: Int,
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val translation: String,
    val totalVerses: Int,
    val verses: List<Ayah>,
)

enum class GameplayType(val key: String) {
    DRAG("drag"),
    UP("up"),
    FIND("find"),
    PAIR("pair"),
    TAP("tap"),
    MATCH("match"),
    ORDER("order"),
    SHAKE("shake"),
    SLIDE("slide"),
    ;

    companion object {
        fun fromKey(key: String): GameplayType =
            entries.firstOrNull { it.key == key } ?: DRAG
    }
}

data class Quest(
    val surahName: String,
    val hint: String,
    val icons: List<String>,
    val gameplayType: GameplayType,
    val ayah: Int,
)

data class World(
    val index: Int,
    val name: String,
    val surahRange: IntRange,
    val landResId: Int,
)

data class SurahCatalogItem(
    val index: Int,
    val worldIndex: Int,
    val quest: Quest,
    val story: String,
    val emblemDescription: String,
    val tokenResId: Int,
    val coverResId: Int,
)
