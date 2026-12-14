package io.github.alissonjr98.mylibrary.data.local

import androidx.room.TypeConverter
import io.github.alissonjr98.mylibrary.domain.model.BookGenre
import io.github.alissonjr98.mylibrary.domain.model.PriceSource
import io.github.alissonjr98.mylibrary.domain.model.ReadingStatus
import io.github.alissonjr98.mylibrary.domain.model.StoreType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(list: List<String>): String = json.encodeToString(list)

    @TypeConverter
    fun toStringList(raw: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())

    @TypeConverter
    fun fromGenre(value: BookGenre): String = value.name

    @TypeConverter
    fun toGenre(raw: String): BookGenre =
        runCatching { BookGenre.valueOf(raw) }.getOrDefault(BookGenre.OTHER)

    @TypeConverter
    fun fromReadingStatus(value: ReadingStatus): String = value.name

    @TypeConverter
    fun toReadingStatus(raw: String): ReadingStatus =
        runCatching { ReadingStatus.valueOf(raw) }.getOrDefault(ReadingStatus.WANT_TO_READ)

    @TypeConverter
    fun fromStoreType(value: StoreType): String = value.name

    @TypeConverter
    fun toStoreType(raw: String): StoreType =
        runCatching { StoreType.valueOf(raw) }.getOrDefault(StoreType.OTHER)

    @TypeConverter
    fun fromPriceSource(value: PriceSource): String = value.name

    @TypeConverter
    fun toPriceSource(raw: String): PriceSource =
        runCatching { PriceSource.valueOf(raw) }.getOrDefault(PriceSource.MANUAL)
}
