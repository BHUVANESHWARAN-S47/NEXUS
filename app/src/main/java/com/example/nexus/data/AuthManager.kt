package com.example.nexus.data

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.nexus.data.model.User
import com.example.nexus.data.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object AuthManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private const val WEB_CLIENT_ID = "539156647515-csfqee41palnv4h2hlb15r73128oma7v.apps.googleusercontent.com"

    /** Currently signed-in Firebase user (null if not signed in). */
    val currentFirebaseUser: FirebaseUser?
        get() = auth.currentUser

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    /**
     * Register a new user with email & password, then store their profile
     * (including role) in Firestore under "users/{uid}".
     */
    suspend fun signUp(
        name: String,
        email: String,
        password: String,
        role: UserRole,
        jobTitle: String = ""
    ): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
                ?: return Result.failure(Exception("Registration failed. Please try again."))

            val uid = firebaseUser.uid
            val rolePrefix = if (role == UserRole.SUPERVISOR) "SUP" else "WRK"
            val shortId = uid.take(6).uppercase()

            val user = User(
                uid = uid,
                id = "$rolePrefix-$shortId",
                name = name,
                email = email,
                role = role,
                jobTitle = jobTitle.ifBlank {
                    if (role == UserRole.SUPERVISOR) "Safety Manager" else "Site Worker"
                },
                department = "Safety Operations",
                isActive = true
            )

            // Store profile in Firestore (don't block on failure — profile can be re-saved later)
            try {
                db.collection("users").document(uid).set(user.toMap()).await()
            } catch (_: Exception) {
                // Firestore write failed (e.g. no internet, rules) — user is still created in Auth
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sign in an existing user, then fetch their profile from Firestore.
     */
    suspend fun signIn(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
                ?: return Result.failure(Exception("Login failed. Please try again."))

            // Fetch user profile from Firestore; fall back to minimal user if unavailable
            val user = fetchUserProfile(firebaseUser.uid)
                ?: User(
                    uid = firebaseUser.uid,
                    id = firebaseUser.uid.take(6).uppercase(),
                    name = firebaseUser.displayName ?: email.substringBefore("@"),
                    email = email,
                    role = UserRole.WORKER,
                    jobTitle = "Site Worker",
                    isActive = true
                )

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetch a user profile from Firestore by UID.
     */
    suspend fun fetchUserProfile(uid: String): User? {
        return try {
            val doc = db.collection("users").document(uid).get().await()
            if (doc.exists()) {
                User.fromMap(doc.data ?: return null)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Fetch all workers from Firestore.
     */
    suspend fun fetchWorkers(): List<User> {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("role", UserRole.WORKER.name)
                .get()
                .await()
            snapshot.documents.mapNotNull { doc ->
                doc.data?.let { User.fromMap(it) }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Fetch all users from Firestore.
     */
    suspend fun fetchAllUsers(): List<User> {
        return try {
            val snapshot = db.collection("users").get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.data?.let { User.fromMap(it) }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Update the current user's password in Firebase Auth.
     */
    suspend fun changePassword(newPassword: String): Result<Unit> {
        return try {
            val user = auth.currentUser
                ?: return Result.failure(Exception("Not logged in"))
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Result of Google authentication. If [existingUser] is non-null, the user
     * already has a Firestore profile. Otherwise [firebaseUser] is set and a
     * role must be chosen before creating the profile.
     */
    data class GoogleSignInResult(
        val existingUser: User? = null,
        val firebaseUser: FirebaseUser? = null
    )

    /**
     * Authenticate with Google using Credential Manager.
     * Returns existing user profile or a FirebaseUser that needs role selection.
     */
    suspend fun signInWithGoogle(context: Context): Result<GoogleSignInResult> {
        return try {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(WEB_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val idToken = googleIdTokenCredential.idToken

            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Google sign-in failed."))

            // Check if user profile exists in Firestore
            val existingUser = fetchUserProfile(firebaseUser.uid)
            if (existingUser != null) {
                Result.success(GoogleSignInResult(existingUser = existingUser))
            } else {
                Result.success(GoogleSignInResult(firebaseUser = firebaseUser))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Create a Firestore profile for a Google-authenticated user with the chosen role.
     */
    suspend fun createGoogleUserProfile(firebaseUser: FirebaseUser, role: UserRole): Result<User> {
        return try {
            val uid = firebaseUser.uid
            val rolePrefix = if (role == UserRole.SUPERVISOR) "SUP" else "WRK"
            val user = User(
                uid = uid,
                id = "$rolePrefix-${uid.take(6).uppercase()}",
                name = firebaseUser.displayName ?: "User",
                email = firebaseUser.email ?: "",
                role = role,
                jobTitle = if (role == UserRole.SUPERVISOR) "Safety Manager" else "Site Worker",
                department = "Safety Operations",
                isActive = true
            )

            try {
                db.collection("users").document(uid).set(user.toMap()).await()
            } catch (_: Exception) { }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Sign out the current user. */
    fun signOut() {
        auth.signOut()
    }
}
