package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HibroDao {
    // Chat messages
    @Query("SELECT * FROM chat_messages WHERE chatType = :chatType ORDER BY timestamp ASC")
    fun getChatMessages(chatType: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE chatType = :chatType")
    suspend fun clearChatHistory(chatType: String)

    // Notebook docs
    @Query("SELECT * FROM notebook_docs ORDER BY timestamp DESC")
    fun getAllDocs(): Flow<List<NotebookDocEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoc(doc: NotebookDocEntity)

    @Query("DELETE FROM notebook_docs WHERE id = :id")
    suspend fun deleteDocById(id: Int)

    // Schematic circuits
    @Query("SELECT * FROM schematic_circuits ORDER BY timestamp DESC")
    fun getAllCircuits(): Flow<List<SchematicCircuitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCircuit(circuit: SchematicCircuitEntity)

    @Query("DELETE FROM schematic_circuits WHERE id = :id")
    suspend fun deleteCircuitById(id: Int)

    // Calendar events
    @Query("SELECT * FROM calendar_events ORDER BY timestamp ASC")
    fun getAllEvents(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEventById(id: Int)
}
