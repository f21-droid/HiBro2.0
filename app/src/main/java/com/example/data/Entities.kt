package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatType: String, // "therapy", "normal", "notebooklm"
    val role: String, // "user", "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notebook_docs")
data class NotebookDocEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "schematic_circuits")
data class SchematicCircuitEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val componentsJson: String,
    val linesJson: String,
    val sketchCode: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val time: String,
    val timestamp: Long = System.currentTimeMillis()
)
