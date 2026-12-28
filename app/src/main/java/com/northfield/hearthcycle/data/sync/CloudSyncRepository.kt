package com.northfield.hearthcycle.data.sync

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
import com.northfield.hearthcycle.BuildConfig
import com.northfield.hearthcycle.domain.model.HearthCycleBackupBundle
import com.northfield.hearthcycle.domain.model.NameplateScanResult
import com.northfield.hearthcycle.domain.model.SyncState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountInfo(
    val uid: String,
    val email: String?,
)

class CloudSyncRepository(
    private val context: Context,
) {
    private val appContext = context.applicationContext

    fun isConfigured(): Boolean = FirebaseApp.getApps(appContext).isNotEmpty()

    fun currentAccount(): CloudAccountInfo? {
        if (!isConfigured()) return null
        val auth = getTenantAuth() ?: return null
        val user = auth.currentUser ?: return null
        return CloudAccountInfo(uid = user.uid, email = user.email)
    }

    suspend fun signInWithGoogle(activity: Activity): Result<CloudAccountInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                check(isConfigured()) { "Cloud sync is disabled in offline preview build" }
                val webClientIdRes =
                    appContext.resources.getIdentifier(
                        "default_web_client_id",
                        "string",
                        appContext.packageName,
                    )
                check(webClientIdRes != 0) { "Google OAuth client ID not configured" }
                val serverClientId = appContext.getString(webClientIdRes)

                val googleIdOption =
                    GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(serverClientId)
                        .build()
                val request =
                    GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build()

                val credentialManager = CredentialManager.create(activity)
                val response = credentialManager.getCredential(activity, request)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(response.credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

                val auth = checkNotNull(getTenantAuth()) { "FirebaseAuth unavailable" }
                val authResult = auth.signInWithCredential(authCredential).await()
                val user = checkNotNull(authResult.user) { "Sign-in returned no user" }
                CloudAccountInfo(uid = user.uid, email = user.email)
            }
        }

    fun signOut() {
        if (!isConfigured()) return
        getTenantAuth()?.signOut()
    }

    suspend fun syncBundle(
        bundle: HearthCycleBackupBundle,
        recentScan: NameplateScanResult? = null,
    ): Result<Long> =
        withContext(Dispatchers.IO) {
            runCatching {
                check(isConfigured()) { "Cloud sync unavailable offline" }
                val auth = checkNotNull(getTenantAuth()) { "FirebaseAuth unavailable" }
                val user = checkNotNull(auth.currentUser) { "Sign in to sync household data" }
                val db =
                    FirebaseFirestore.getInstance(
                        FirebaseApp.getInstance(),
                        BuildConfig.FIRESTORE_DATABASE_ID,
                    )
                val userRoot = db.collection("users").document(user.uid)

                bundle.properties.forEach { prop ->
                    userRoot.collection("records").document("properties")
                        .collection("items").document(prop.id)
                        .set(
                            mapOf(
                                "id" to prop.id,
                                "name" to prop.name,
                                "addressLabel" to prop.addressLabel,
                                "yearBuilt" to prop.yearBuilt,
                                "createdEpochDay" to prop.createdEpochDay,
                            ),
                        ).await()
                }
                bundle.systems.forEach { sys ->
                    userRoot.collection("records").document("home_systems")
                        .collection("items").document(sys.id)
                        .set(
                            mapOf(
                                "id" to sys.id,
                                "propertyId" to sys.propertyId,
                                "name" to sys.name,
                                "zone" to sys.zone.name,
                                "manufacturer" to sys.manufacturer,
                                "modelNumber" to sys.modelNumber,
                                "serialNumber" to sys.serialNumber,
                                "consumableSpec" to sys.consumableSpec,
                                "installYear" to sys.installYear,
                                "expectedLifespanYears" to sys.expectedLifespanYears,
                                "replacementCostUsd" to sys.replacementCostUsd,
                            ),
                        ).await()
                }
                bundle.tasks.forEach { task ->
                    userRoot.collection("records").document("maintenance_tasks")
                        .collection("items").document(task.id)
                        .set(
                            mapOf(
                                "id" to task.id,
                                "propertyId" to task.propertyId,
                                "title" to task.title,
                                "zone" to task.zone.name,
                                "season" to task.season.name,
                                "consumableSpec" to task.consumableSpec,
                                "intervalMonths" to task.intervalMonths,
                                "nextDueEpochDay" to task.nextDueEpochDay,
                                "completedCount" to task.completedCount,
                            ),
                        ).await()
                }
                val nowMs = System.currentTimeMillis()
                userRoot.collection("backups").document("latest")
                    .set(
                        mapOf(
                            "exportedAtIso" to bundle.exportedAtIso,
                            "systemCount" to bundle.systems.size,
                            "taskCount" to bundle.tasks.size,
                            "updatedAtMs" to nowMs,
                        ),
                    ).await()
                userRoot.collection("preferences").document("app")
                    .set(
                        mapOf(
                            "tenantId" to BuildConfig.FIREBASE_TENANT_ID,
                            "updatedAtMs" to nowMs,
                        ),
                    ).await()
                if (recentScan != null) {
                    userRoot.collection("ai_history").document("scan-$nowMs")
                        .set(
                            mapOf(
                                "equipmentType" to recentScan.equipmentType,
                                "manufacturer" to recentScan.manufacturer,
                                "modelNumber" to recentScan.modelNumber,
                                "serialNumber" to recentScan.serialNumber,
                                "consumableSpec" to recentScan.consumableSpec,
                                "createdAtMs" to nowMs,
                            ),
                        ).await()
                }
                nowMs
            }
        }

    fun initialSyncState(): SyncState =
        when {
            !isConfigured() -> SyncState.OFFLINE_LOCAL
            currentAccount() == null -> SyncState.SIGNED_OUT
            else -> SyncState.SYNCED
        }

    private fun getTenantAuth(): FirebaseAuth? =
        runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
}
