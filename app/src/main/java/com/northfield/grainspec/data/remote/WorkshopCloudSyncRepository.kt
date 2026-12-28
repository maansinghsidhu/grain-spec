package com.northfield.grainspec.data.remote

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.grainspec.BuildConfig
import com.northfield.grainspec.domain.export.LumberLotRecordExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncStatus(
    val firebaseAvailable: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastResultMessage: String? = null,
)

class WorkshopCloudSyncRepository(private val context: Context) {
    private val _status = MutableStateFlow(CloudSyncStatus())
    val status: StateFlow<CloudSyncStatus> = _status.asStateFlow()

    fun refreshAuthState() {
        val app = runCatching {
            if (FirebaseApp.getApps(context.applicationContext).isNotEmpty()) {
                FirebaseApp.getInstance()
            } else {
                null
            }
        }.getOrNull()

        if (app == null) {
            _status.update {
                it.copy(
                    firebaseAvailable = false,
                    signedInEmail = null,
                    signedInUid = null,
                )
            }
            return
        }

        val auth = getTenantAuth()
        val user = auth?.currentUser
        _status.update {
            it.copy(
                firebaseAvailable = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
            )
        }
    }

    @SuppressLint("DiscouragedApi")
    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.Main) {
        val auth = getTenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Firebase is not configured in this build."))

        val clientIdRes = activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
        val webClientId = if (clientIdRes != 0) {
            runCatching { activity.getString(clientIdRes) }.getOrNull().orEmpty()
        } else {
            ""
        }

        if (webClientId.isBlank() || webClientId.startsWith("REPLACE")) {
            return@withContext Result.failure(IllegalStateException("Google OAuth client ID unavailable."))
        }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val email = authResult.user?.email ?: authResult.user?.uid ?: "Signed in"
            refreshAuthState()
            _status.update { it.copy(lastResultMessage = "Signed in as $email") }
            email
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        refreshAuthState()
        _status.update { it.copy(lastResultMessage = "Signed out of workshop cloud sync.") }
    }

    suspend fun syncLotsToFirestore(lots: List<LumberLotRecordExport>): Result<Int> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val uid = auth?.currentUser?.uid
        if (auth == null || uid == null) {
            return@withContext Result.failure(IllegalStateException("Sign in to sync workshop lots."))
        }

        _status.update { it.copy(isSyncing = true, lastResultMessage = null) }
        val result = runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val collectionRef = db.collection("users")
                .document(uid)
                .collection("records")
                .document("lumber_lots")
                .collection("items")

            lots.forEach { lot ->
                val payload = mapOf(
                    "id" to lot.id,
                    "lotCode" to lot.lotCode,
                    "speciesId" to lot.speciesId,
                    "speciesName" to lot.speciesName,
                    "boardFeet" to lot.boardFeet,
                    "moisturePct" to lot.moisturePct,
                    "thicknessMm" to lot.thicknessMm,
                    "widthMm" to lot.widthMm,
                    "defectTag" to lot.defectTag,
                    "kilnStatus" to lot.kilnStatus,
                    "notes" to lot.notes,
                    "updatedAtEpochMs" to lot.updatedAtEpochMs,
                )
                collectionRef.document(lot.id.toString()).set(payload).await()
            }
            lots.size
        }

        _status.update {
            it.copy(
                isSyncing = false,
                lastResultMessage = result.fold(
                    onSuccess = { count -> "Synced $count lumber lots to GrainSpec Cloud." },
                    onFailure = { err -> err.localizedMessage ?: "Cloud sync unavailable." },
                ),
            )
        }
        result
    }

    private fun getTenantAuth(): FirebaseAuth? {
        if (FirebaseApp.getApps(context.applicationContext).isEmpty()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }
}
