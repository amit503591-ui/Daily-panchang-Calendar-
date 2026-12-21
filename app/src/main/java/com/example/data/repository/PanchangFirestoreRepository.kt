package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.CalendarSystem
import com.example.data.model.CityLocation
import com.example.data.model.MuhuratCategory
import com.example.data.model.OperationType
import com.example.data.model.Rashi
import com.example.data.model.SavedMuhurat
import com.example.data.model.UserPreferences
import com.example.data.model.VratEntry
import com.example.data.model.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PanchangFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun observeUserPreferences(userId: String): Flow<UserPreferences?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserPreferences::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun ensureDefaultPreferences(displayName: String): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().take(100)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "selectedRashi" to Rashi.MESHA.code,
                    "selectedCity" to CityLocation.DEFAULT.name,
                    "calendarSystem" to CalendarSystem.PURNIMANTA.name,
                    "dailyNotificationsEnabled" to true,
                    "notificationHour" to 7L,
                    "notificationMinute" to 0L,
                    "autoUpdateCheckEnabled" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        selectedRashi: Rashi? = null,
        selectedCity: CityLocation? = null,
        calendarSystem: CalendarSystem? = null,
        dailyNotificationsEnabled: Boolean? = null,
        notificationHour: Int? = null,
        notificationMinute: Int? = null,
        autoUpdateCheckEnabled: Boolean? = null
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            val ref = db.collection("users").document(uid)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            selectedRashi?.let { updates["selectedRashi"] = it.code }
            selectedCity?.let { updates["selectedCity"] = it.name.take(80) }
            calendarSystem?.let { updates["calendarSystem"] = it.name }
            dailyNotificationsEnabled?.let { updates["dailyNotificationsEnabled"] = it }
            notificationHour?.let { updates["notificationHour"] = it.coerceIn(0, 23).toLong() }
            notificationMinute?.let { updates["notificationMinute"] = it.coerceIn(0, 59).toLong() }
            autoUpdateCheckEnabled?.let { updates["autoUpdateCheckEnabled"] = it }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedMuhurats(userId: String): Flow<List<SavedMuhurat>> = flow {
        val path = "users/$userId/saved_muhurats"
        emitAll(
            db.collection("users").document(userId).collection("saved_muhurats")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedMuhurat::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.dateIso }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveMuhurat(
        userId: String,
        dateIso: String,
        title: String,
        category: MuhuratCategory,
        timingWindow: String,
        tithiName: String,
        nakshatraName: String,
        note: String,
        reminderEnabled: Boolean
    ): Result<Unit> {
        var docPath = "users/$userId/saved_muhurats"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val trimmedTitle = title.trim().take(120)
            val trimmedWindow = timingWindow.trim().take(60)
            require(dateIso.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$"))) { "Invalid date format." }
            require(trimmedTitle.isNotEmpty()) { "Title cannot be empty." }
            require(trimmedWindow.isNotEmpty()) { "Timing window cannot be empty." }

            val docRef = db.collection("users").document(uid).collection("saved_muhurats").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateIso" to dateIso,
                "title" to trimmedTitle,
                "category" to category.name,
                "timingWindow" to trimmedWindow,
                "tithiName" to tithiName.trim().take(80),
                "nakshatraName" to nakshatraName.trim().take(80),
                "note" to note.trim().take(400),
                "reminderEnabled" to reminderEnabled,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateMuhuratNote(
        userId: String,
        muhuratId: String,
        note: String,
        reminderEnabled: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/saved_muhurats/$muhuratId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(muhuratId.isNotBlank())
            db.collection("users").document(uid)
                .collection("saved_muhurats").document(muhuratId)
                .update(
                    mapOf(
                        "note" to note.trim().take(400),
                        "reminderEnabled" to reminderEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMuhurat(userId: String, muhuratId: String): Result<Unit> {
        val docPath = "users/$userId/saved_muhurats/$muhuratId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(muhuratId.isNotBlank())
            db.collection("users").document(uid)
                .collection("saved_muhurats").document(muhuratId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeVratEntries(userId: String): Flow<List<VratEntry>> = flow {
        val path = "users/$userId/vrat_entries"
        emitAll(
            db.collection("users").document(userId).collection("vrat_entries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VratEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.dateIso }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, userId, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun addVratEntry(
        userId: String,
        dateIso: String,
        vratTitle: String,
        sankalpa: String
    ): Result<Unit> {
        var docPath = "users/$userId/vrat_entries"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = vratTitle.trim().take(100)
            require(dateIso.matches(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")))
            require(safeTitle.isNotEmpty()) { "Please enter a vrat or sankalpa title." }
            val ref = db.collection("users").document(uid).collection("vrat_entries").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "dateIso" to dateIso,
                "vratTitle" to safeTitle,
                "sankalpa" to sankalpa.trim().take(500),
                "completed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleVratCompleted(
        userId: String,
        entryId: String,
        completed: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/vrat_entries/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(entryId.isNotBlank())
            db.collection("users").document(uid)
                .collection("vrat_entries").document(entryId)
                .update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteVratEntry(userId: String, entryId: String): Result<Unit> {
        val docPath = "users/$userId/vrat_entries/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(entryId.isNotBlank())
            db.collection("users").document(uid)
                .collection("vrat_entries").document(entryId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Deletes all user-owned Firestore documents to comply with Google Play Data Deletion Policy.
     */
    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val userRef = db.collection("users").document(uid)
            val muhurats = userRef.collection("saved_muhurats").get().await()
            muhurats.documents.forEach { it.reference.delete().await() }
            val vrats = userRef.collection("vrat_entries").get().await()
            vrats.documents.forEach { it.reference.delete().await() }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId")
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        expectedUid: String,
        op: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
