package com.gtavi.companion.core.auth

import android.app.Activity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Abstracts Firebase Auth away from ViewModels so the entire auth layer
 * can be swapped for a no-network fake when USE_FAKE_DATA = true.
 */
interface AuthHelper {
    /** UID of the currently signed-in user, or null if not signed in. */
    val currentUid: String?

    /** Whether the current user is anonymous (guest). */
    val isAnonymous: Boolean

    /** Display name of the current user, or null. */
    val displayName: String?

    /** Email of the current user, or null. */
    val email: String?

    /** Phone number of the current user, or null. */
    val phoneNumber: String?

    /**
     * Ensures a user is signed in (anonymous sign-in as fallback).
     * Returns the UID, or null if sign-in fails.
     */
    suspend fun ensureSignedIn(): String?

    /**
     * Sign in with a Google ID token (from Google Sign-In).
     * Links the credential to an existing anonymous account if possible.
     * Returns the UID on success.
     */
    suspend fun signInWithGoogle(idToken: String): Result<String>

    /**
     * Start phone number verification. Returns a flow that emits:
     * - PhoneAuthEvent.CodeSent when SMS is dispatched
     * - PhoneAuthEvent.AutoVerified when auto-verification completes
     * - PhoneAuthEvent.Error on failure
     */
    fun startPhoneVerification(phoneNumber: String, activity: Activity): Flow<PhoneAuthEvent>

    /**
     * Complete phone sign-in with the SMS code.
     * Links the credential to an existing anonymous account if possible.
     */
    suspend fun verifyPhoneCode(verificationId: String, smsCode: String): Result<String>

    /** Sign out the current user. */
    fun signOut()
}

/** Events emitted during phone verification flow. */
sealed class PhoneAuthEvent {
    data class CodeSent(val verificationId: String) : PhoneAuthEvent()
    data class AutoVerified(val credential: PhoneAuthCredential) : PhoneAuthEvent()
    data class Error(val message: String) : PhoneAuthEvent()
}

// ── Real implementation ────────────────────────────────────────────────────────

@Singleton
class RealAuthHelper @Inject constructor(
    private val auth: FirebaseAuth
) : AuthHelper {

    override val currentUid: String?
        get() = auth.currentUser?.uid

    override val isAnonymous: Boolean
        get() = auth.currentUser?.isAnonymous ?: true

    override val displayName: String?
        get() = auth.currentUser?.displayName

    override val email: String?
        get() = auth.currentUser?.email

    override val phoneNumber: String?
        get() = auth.currentUser?.phoneNumber

    override suspend fun ensureSignedIn(): String? {
        if (auth.currentUser == null) {
            runCatching { auth.signInAnonymously().await() }
        }
        return auth.currentUser?.uid
    }

    override suspend fun signInWithGoogle(idToken: String): Result<String> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val currentUser = auth.currentUser

        // If user is anonymous, link Google credential to preserve data
        val result = if (currentUser != null && currentUser.isAnonymous) {
            try {
                currentUser.linkWithCredential(credential).await()
            } catch (e: FirebaseAuthUserCollisionException) {
                // Account already exists with this credential — sign in directly
                auth.signInWithCredential(credential).await()
            }
        } else {
            auth.signInWithCredential(credential).await()
        }

        result.user?.uid ?: throw Exception("Google sign-in returned null user")
    }

    override fun startPhoneVerification(phoneNumber: String, activity: Activity): Flow<PhoneAuthEvent> = callbackFlow {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                trySend(PhoneAuthEvent.AutoVerified(credential))
            }

            override fun onVerificationFailed(e: FirebaseException) {
                trySend(PhoneAuthEvent.Error(e.message ?: "Verification failed"))
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                trySend(PhoneAuthEvent.CodeSent(verificationId))
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)

        awaitClose { /* no-op: Firebase manages its own lifecycle */ }
    }

    override suspend fun verifyPhoneCode(verificationId: String, smsCode: String): Result<String> = runCatching {
        val credential = PhoneAuthProvider.getCredential(verificationId, smsCode)
        val currentUser = auth.currentUser

        val result = if (currentUser != null && currentUser.isAnonymous) {
            try {
                currentUser.linkWithCredential(credential).await()
            } catch (e: FirebaseAuthUserCollisionException) {
                auth.signInWithCredential(credential).await()
            }
        } else {
            auth.signInWithCredential(credential).await()
        }

        result.user?.uid ?: throw Exception("Phone sign-in returned null user")
    }

    override fun signOut() {
        auth.signOut()
    }
}

// ── Fake implementation (USE_FAKE_DATA = true) ────────────────────────────────

@Singleton
class FakeAuthHelper @Inject constructor() : AuthHelper {

    companion object {
        const val FAKE_UID = "fake-user-001"
    }

    private var _isSignedIn = true
    private var _isAnonymous = true
    private var _displayName: String? = "Demo Agent"
    private var _email: String? = null
    private var _phone: String? = null

    override val currentUid: String
        get() = if (_isSignedIn) FAKE_UID else FAKE_UID

    override val isAnonymous: Boolean
        get() = _isAnonymous

    override val displayName: String?
        get() = _displayName

    override val email: String?
        get() = _email

    override val phoneNumber: String?
        get() = _phone

    override suspend fun ensureSignedIn(): String {
        _isSignedIn = true
        return FAKE_UID
    }

    override suspend fun signInWithGoogle(idToken: String): Result<String> {
        _isAnonymous = false
        _displayName = "Demo User"
        _email = "demo@gtavi.app"
        return Result.success(FAKE_UID)
    }

    override fun startPhoneVerification(phoneNumber: String, activity: Activity): Flow<PhoneAuthEvent> = callbackFlow {
        // Simulate sending code after a brief delay
        kotlinx.coroutines.delay(1000)
        trySend(PhoneAuthEvent.CodeSent("fake-verification-id"))
        awaitClose { }
    }

    override suspend fun verifyPhoneCode(verificationId: String, smsCode: String): Result<String> {
        _isAnonymous = false
        _phone = "+1234567890"
        _displayName = "Phone User"
        return Result.success(FAKE_UID)
    }

    override fun signOut() {
        _isSignedIn = false
        _isAnonymous = true
        _displayName = null
        _email = null
        _phone = null
    }
}
