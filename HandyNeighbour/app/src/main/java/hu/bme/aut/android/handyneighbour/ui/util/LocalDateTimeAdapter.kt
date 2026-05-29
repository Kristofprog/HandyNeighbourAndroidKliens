package hu.bme.aut.android.handyneighbour.ui.util

import com.google.gson.*
import java.lang.reflect.Type
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class LocalDateTimeAdapter : JsonDeserializer<LocalDateTime?>, JsonSerializer<LocalDateTime?> {
    private val formatter = DateTimeFormatter.ISO_DATE_TIME

    override fun deserialize(json: JsonElement?, typeOfT: Type, context: JsonDeserializationContext): LocalDateTime? {
        if (json == null || json.isJsonNull || json.asString.isNullOrBlank()) {
            return null
        }
        return try {
            val offsetDateTime = OffsetDateTime.parse(json.asString, DateTimeFormatter.ISO_DATE_TIME)
            return offsetDateTime.toLocalDateTime()
        } catch (e: Exception) {
            null
        }
    }

    override fun serialize(src: LocalDateTime?, typeOfSrc: Type, context: JsonSerializationContext): JsonElement {
        return if (src == null) {
            JsonNull.INSTANCE
        } else {
            return JsonPrimitive(src.atOffset(ZoneOffset.UTC).format(DateTimeFormatter.ISO_DATE_TIME))
        }
    }
}
