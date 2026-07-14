package com.app.chatapp.core.database

import androidx.room.TypeConverter
import com.app.chatapp.domain.model.MessageStatus
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromMessageStatus(value: MessageStatus): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toMessageStatus(value: String): MessageStatus {
        return gson.fromJson(value, MessageStatus::class.java)
    }

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        if (value == null) return null
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
}
