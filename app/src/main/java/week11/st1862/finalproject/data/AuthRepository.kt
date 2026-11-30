package week11.st1862.finalproject.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AuthRepository(private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()) {

    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (continuation.isActive) {
                        if (task.isSuccessful) {
                            val user = firebaseAuth.currentUser
                            if (user != null) {
                                continuation.resume(Result.success(user))
                            } else {
                                continuation.resume(Result.failure(Exception("User is null")))
                            }
                        } else {
                            continuation.resume(
                                Result.failure(
                                    task.exception ?: Exception("Sign in failed")
                                )
                            )
                        }
                    }
                }
        }

    suspend fun signUp(email: String, password: String): Result<FirebaseUser> =
        suspendCancellableCoroutine { continuation ->
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (continuation.isActive) {
                        if (task.isSuccessful) {
                            val user = firebaseAuth.currentUser
                            if (user != null) {
                                continuation.resume(Result.success(user))
                            } else {
                                continuation.resume(Result.failure(Exception("User is null")))
                            }
                        } else {
                            continuation.resume(
                                Result.failure(
                                    task.exception ?: Exception("Sign up failed")
                                )
                            )
                        }
                    }
                }
        }

    fun signOut() {
        firebaseAuth.signOut()
    }
}
