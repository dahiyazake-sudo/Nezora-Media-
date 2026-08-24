package com.example.data.auth

import android.content.Context
import android.net.Uri
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.data.model.User
import com.example.data.model.UserRole
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Service to handle Firebase Authentication and Google Sign-In via Credential Manager.
 */
class AuthService(
  private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {

  val currentFirebaseUser: FirebaseUser?
    get() = firebaseAuth.currentUser

  val isAuthenticated: Boolean
    get() = firebaseAuth.currentUser != null

  /**
   * Flow of FirebaseUser state changes.
   */
  val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      trySend(auth.currentUser)
    }
    firebaseAuth.addAuthStateListener(listener)
    trySend(firebaseAuth.currentUser)
    awaitClose {
      firebaseAuth.removeAuthStateListener(listener)
    }
  }

  /**
   * Register a new user with Email and Password.
   */
  suspend fun registerWithEmail(
    name: String,
    email: String,
    password: String
  ): Result<FirebaseUser> {
    return try {
      val authResult = firebaseAuth.createUserWithEmailAndPassword(email.trim(), password).await()
      val user = authResult.user ?: throw IllegalStateException("User creation failed: null user")

      // Update display name
      val profileUpdates = UserProfileChangeRequest.Builder()
        .setDisplayName(name.trim())
        .build()
      user.updateProfile(profileUpdates).await()

      Result.success(user)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Sign in an existing user with Email and Password.
   */
  suspend fun signInWithEmail(
    email: String,
    password: String
  ): Result<FirebaseUser> {
    return try {
      val authResult = firebaseAuth.signInWithEmailAndPassword(email.trim(), password).await()
      val user = authResult.user ?: throw IllegalStateException("Login failed: null user")
      Result.success(user)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Sign in using Google Sign-In via Credential Manager.
   *
   * @param context Application/Activity context
   * @param serverClientId The Web Client ID from Google Cloud Console / Firebase Console
   */
  suspend fun signInWithGoogle(
    context: Context,
    serverClientId: String
  ): Result<FirebaseUser> {
    return try {
      val credentialManager = CredentialManager.create(context)

      val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(serverClientId)
        .setAutoSelectEnabled(false)
        .build()

      val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

      val result = credentialManager.getCredential(context = context, request = request)
      val credential = result.credential

      if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
        val idToken = googleIdTokenCredential.idToken

        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()
        val user = authResult.user ?: throw IllegalStateException("Google sign-in failed: null user")

        Result.success(user)
      } else {
        Result.failure(IllegalArgumentException("Unexpected credential type: ${credential.type}"))
      }
    } catch (e: GoogleIdTokenParsingException) {
      Result.failure(e)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Send a password reset email to the specified address.
   */
  suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
    return try {
      firebaseAuth.sendPasswordResetEmail(email.trim()).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Update the current user's profile information.
   */
  suspend fun updateProfile(displayName: String?, photoUri: Uri?): Result<Unit> {
    return try {
      val user = firebaseAuth.currentUser ?: throw IllegalStateException("No authenticated user")
      val builder = UserProfileChangeRequest.Builder()
      if (displayName != null) {
        builder.setDisplayName(displayName)
      }
      if (photoUri != null) {
        builder.setPhotoUri(photoUri)
      }
      user.updateProfile(builder.build()).await()
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /**
   * Sign out from Firebase and clear Credential Manager state.
   */
  suspend fun signOut(context: Context? = null) {
    try {
      firebaseAuth.signOut()
      if (context != null) {
        val credentialManager = CredentialManager.create(context)
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      }
    } catch (_: Exception) {
      // Ignore sign-out cleanup errors
    }
  }

  /**
   * Maps a FirebaseUser to the app's User domain model.
   */
  fun mapToDomainUser(firebaseUser: FirebaseUser, role: UserRole = UserRole.USER): User {
    return User(
      id = firebaseUser.uid,
      name = firebaseUser.displayName?.ifBlank { "Nezora Reader" } ?: "Nezora Reader",
      email = firebaseUser.email ?: "",
      avatarUrl = firebaseUser.photoUrl?.toString() ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400&q=80",
      role = role,
      bio = "Nezora Media Reader & Enthusiast"
    )
  }
}

/**
 * Extension function to await the completion of a Google Play Services / Firebase Task safely.
 */
private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
  addOnSuccessListener { result ->
    continuation.resume(result)
  }
  addOnFailureListener { exception ->
    continuation.resumeWithException(exception)
  }
  addOnCanceledListener {
    continuation.cancel()
  }
}
