package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.ConversationEntry

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val phoneIdentity: String = "",
    val timestamp: String,
    val speaker: String,
    val question: String,
    val chosenReply: String,
    val reply1: String = "",
    val reply2: String = "",
    val reply3: String = "",
    val reply4: String = "",
    val reply5: String = "",
    val isFollowup: Boolean,
    val thinking: String,
    val genTime: Float,
    val isCustom: Boolean,
    val isSyncedToSheet: Boolean = false,
    val retryCount: Int = 0
) {
    fun toEntry(): ConversationEntry {
        val list = listOfNotNull(reply1, reply2, reply3, reply4, reply5).filter { it.isNotBlank() }
        return ConversationEntry(
            id = id,
            phoneIdentity = phoneIdentity,
            timestamp = timestamp,
            speaker = speaker,
            question = question,
            chosenReply = chosenReply,
            allReplies = list,
            isFollowup = isFollowup,
            thinking = thinking,
            genTime = genTime,
            isCustom = isCustom,
            isSyncedToSheet = isSyncedToSheet,
            retryCount = retryCount
        )
    }

    companion object {
        fun fromEntry(entry: ConversationEntry): ConversationEntity {
            val r = entry.allReplies
            return ConversationEntity(
                id = entry.id,
                phoneIdentity = entry.phoneIdentity,
                timestamp = entry.timestamp,
                speaker = entry.speaker,
                question = entry.question,
                chosenReply = entry.chosenReply,
                reply1 = r.getOrElse(0) { "" },
                reply2 = r.getOrElse(1) { "" },
                reply3 = r.getOrElse(2) { "" },
                reply4 = r.getOrElse(3) { "" },
                reply5 = r.getOrElse(4) { "" },
                isFollowup = entry.isFollowup,
                thinking = entry.thinking,
                genTime = entry.genTime,
                isCustom = entry.isCustom,
                isSyncedToSheet = entry.isSyncedToSheet,
                retryCount = entry.retryCount
            )
        }
    }
}
