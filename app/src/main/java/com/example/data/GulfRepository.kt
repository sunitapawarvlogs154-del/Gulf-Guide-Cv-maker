package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChecklistProgress
import com.example.model.SavedBookmark
import com.example.model.UserProfile
import com.example.model.WorkerCv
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GulfRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user mismatch; refusing cross-user access." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
            .catch { error ->
                logStreamErrorIfActive(error, OperationType.GET, "users/$userId", userId)
                throw error
            }

    suspend fun syncUserProfile(
        userId: String,
        languageCode: String,
        displayName: String,
        email: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUid(userId)
            val safeLang = if (languageCode in listOf("en", "hi", "mr")) languageCode else "en"
            val safeName = displayName.take(100)
            val safeEmail = email?.take(160)
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "languageCode" to safeLang,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "languageCode" to safeLang,
                    "displayName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeEmail != null) updates["email"] = safeEmail
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeCvs(userId: String): Flow<List<WorkerCv>> =
        db.collection("users").document(userId).collection("cvs")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(WorkerCv::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logStreamErrorIfActive(error, OperationType.LIST, "users/$userId/cvs", userId)
                throw error
            }

    suspend fun saveCv(userId: String, cv: WorkerCv): Result<String> {
        val collectionRef = db.collection("users").document(userId).collection("cvs")
        val targetDoc = if (cv.id.isNotBlank()) collectionRef.document(cv.id) else collectionRef.document()
        return try {
            val uid = requireUid(userId)
            val fullName = cv.fullName.trim().take(100)
            val phone = cv.phone.trim().take(30)
            val jobRole = cv.jobRole.trim().take(80)
            require(fullName.isNotEmpty()) { "Full name is required." }
            require(phone.isNotEmpty()) { "Phone number is required." }
            require(jobRole.isNotEmpty()) { "Job role is required." }

            if (cv.id.isBlank()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to fullName,
                    "phone" to phone,
                    "email" to cv.email.trim().take(120),
                    "jobRole" to jobRole,
                    "experienceYears" to cv.experienceYears.trim().take(40),
                    "education" to cv.education.trim().take(120),
                    "passportReady" to cv.passportReady,
                    "languagesSpoken" to cv.languagesSpoken.trim().take(120),
                    "skills" to cv.skills.trim().take(500),
                    "preferredCountry" to cv.preferredCountry.trim().take(60),
                    "summary" to cv.summary.trim().take(600),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                targetDoc.set(payload).await()
            } else {
                val updates = mapOf(
                    "fullName" to fullName,
                    "phone" to phone,
                    "email" to cv.email.trim().take(120),
                    "jobRole" to jobRole,
                    "experienceYears" to cv.experienceYears.trim().take(40),
                    "education" to cv.education.trim().take(120),
                    "passportReady" to cv.passportReady,
                    "languagesSpoken" to cv.languagesSpoken.trim().take(120),
                    "skills" to cv.skills.trim().take(500),
                    "preferredCountry" to cv.preferredCountry.trim().take(60),
                    "summary" to cv.summary.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                targetDoc.update(updates).await()
            }
            Result.success(targetDoc.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (cv.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, targetDoc.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCv(userId: String, cvId: String): Result<Unit> {
        val docRef = db.collection("users").document(userId).collection("cvs").document(cvId)
        return try {
            requireUid(userId)
            require(cvId.isNotBlank())
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeChecklist(userId: String): Flow<List<ChecklistProgress>> =
        db.collection("users").document(userId).collection("checklist_items")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ChecklistProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                logStreamErrorIfActive(error, OperationType.LIST, "users/$userId/checklist_items", userId)
                throw error
            }

    suspend fun setChecklistItem(userId: String, itemKey: String, checked: Boolean): Result<Unit> {
        val safeId = itemKey.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(60)
        if (safeId.isEmpty()) {
            return Result.failure(IllegalArgumentException("Checklist item key must not be empty."))
        }
        val docRef = db.collection("users").document(userId).collection("checklist_items").document(safeId)
        return try {
            val uid = requireUid(userId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "itemKey" to safeId,
                    "checked" to checked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "checked" to checked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<SavedBookmark>> =
        db.collection("users").document(userId).collection("bookmarks")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(SavedBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logStreamErrorIfActive(error, OperationType.LIST, "users/$userId/bookmarks", userId)
                throw error
            }

    suspend fun toggleBookmark(
        userId: String,
        itemType: String,
        refId: String,
        title: String,
        subtitle: String
    ): Result<Boolean> {
        val validType = if (itemType in listOf("guide", "country", "trade", "scam_tip")) itemType else "guide"
        val cleanRefId = refId.trim().take(80)
        if (cleanRefId.isEmpty() || title.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("Bookmark reference and title are required."))
        }
        val safeDocId = "${validType}_${cleanRefId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        val docRef = db.collection("users").document(userId).collection("bookmarks").document(safeDocId)
        return try {
            val uid = requireUid(userId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "itemType" to itemType,
                    "refId" to refId.take(80),
                    "title" to title.take(140),
                    "subtitle" to subtitle.take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        userId: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
