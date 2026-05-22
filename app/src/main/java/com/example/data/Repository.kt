package com.example.data

import kotlinx.coroutines.flow.Flow

class HibroRepository(private val dao: HibroDao) {
    fun getChatMessages(chatType: String): Flow<List<ChatMessageEntity>> = dao.getChatMessages(chatType)
    suspend fun insertChatMessage(message: ChatMessageEntity) = dao.insertChatMessage(message)
    suspend fun clearChatHistory(chatType: String) = dao.clearChatHistory(chatType)

    fun getAllDocs(): Flow<List<NotebookDocEntity>> = dao.getAllDocs()
    suspend fun insertDoc(doc: NotebookDocEntity) = dao.insertDoc(doc)
    suspend fun deleteDocById(id: Int) = dao.deleteDocById(id)

    fun getAllCircuits(): Flow<List<SchematicCircuitEntity>> = dao.getAllCircuits()
    suspend fun insertCircuit(circuit: SchematicCircuitEntity) = dao.insertCircuit(circuit)
    suspend fun deleteCircuitById(id: Int) = dao.deleteCircuitById(id)

    fun getAllEvents(): Flow<List<CalendarEventEntity>> = dao.getAllEvents()
    suspend fun insertEvent(event: CalendarEventEntity) = dao.insertEvent(event)
    suspend fun deleteEventById(id: Int) = dao.deleteEventById(id)
}
