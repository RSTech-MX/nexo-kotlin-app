package com.rstech.inventory.data.repository

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.rstech.inventory.data.remote.dto.NoteDto
import com.rstech.inventory.data.remote.dto.toDomain
import com.rstech.inventory.data.session.ActiveBusinessProvider
import com.rstech.inventory.domain.model.Note
import com.rstech.inventory.domain.repository.NoteRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val TAG = "NoteRepo"

class NoteRepositoryImpl @Inject constructor(
    private val activeBusinessProvider: ActiveBusinessProvider,
    private val firestore: FirebaseFirestore
) : NoteRepository {

    override fun getNotesStream(): Flow<List<Note>> = callbackFlow {
        var listenerRegistration: ListenerRegistration? = null
        var isClosed = false

        val setupJob = launch {
            try {
                val ownerId = activeBusinessProvider.getOwnerId().getOrThrow()
                if (isClosed) return@launch

                val ref = firestore.collection("usuarios")
                    .document(ownerId)
                    .collection("notas")
                    .orderBy("titulo", Query.Direction.ASCENDING)

                listenerRegistration = ref.addSnapshotListener { snapshot, error ->
                    if (isClosed) return@addSnapshotListener

                    if (error != null) {
                        Log.e(TAG, "Error en listener de notas: ${error.message}", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    val notes = snapshot?.documents?.mapNotNull { doc ->
                        try {
                            val dto = doc.toObject(NoteDto::class.java)
                            dto?.id = doc.id
                            dto?.toDomain()
                        } catch (e: Exception) {
                            Log.w(TAG, "Error mapeando nota ${doc.id}: ${e.message}")
                            null
                        }
                    }.orEmpty()

                    trySend(notes)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error inicializando getNotesStream: ${e.message}", e)
                if (!isClosed) {
                    trySend(emptyList())
                }
            }
        }

        awaitClose {
            isClosed = true
            setupJob.cancel()
            listenerRegistration?.remove()
        }
    }

    override suspend fun addNote(note: Note): Result<Unit> = runCatching {
        val context = activeBusinessProvider.getContext().getOrThrow()
        val now = Timestamp.now()
        val noteData = hashMapOf<String, Any>(
            "titulo" to note.title,
            "contenido" to note.content,
            "color" to note.color,
            "creado_por_id" to context.currentUserId,
            "creado_por_nombre" to context.currentUserName,
            "fecha_creacion" to now,
            "fecha_actualizacion" to now
        )
        firestore.collection("usuarios")
            .document(context.ownerId)
            .collection("notas")
            .add(noteData)
            .await()
    }

    override suspend fun updateNote(note: Note): Result<Unit> = runCatching {
        val context = activeBusinessProvider.getContext().getOrThrow()
        val updateData = hashMapOf<String, Any>(
            "titulo" to note.title,
            "contenido" to note.content,
            "color" to note.color,
            "actualizado_por_id" to context.currentUserId,
            "fecha_actualizacion" to Timestamp.now()
        )
        firestore.collection("usuarios")
            .document(context.ownerId)
            .collection("notas")
            .document(note.id)
            .update(updateData)
            .await()
    }

    override suspend fun deleteNote(id: String): Result<Unit> = runCatching {
        val ownerId = activeBusinessProvider.getOwnerId().getOrThrow()
        firestore.collection("usuarios")
            .document(ownerId)
            .collection("notas")
            .document(id)
            .delete()
            .await()
    }
}