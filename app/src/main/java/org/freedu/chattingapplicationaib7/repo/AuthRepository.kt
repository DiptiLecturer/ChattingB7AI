package org.freedu.chattingapplicationaib7.repo


import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import org.freedu.chattingapplicationaib7.model.User

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().reference

    val currentUser: FirebaseUser? get() = auth.currentUser

    // ── Register ──────────────────────────────────────────────
    suspend fun register(
        name: String,
        bio: String,
        email: String,
        password: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            // Save user profile to Realtime DB
            val user = User(
                uid = firebaseUser.uid,
                name = name,
                bio = bio,
                online = true,
                lastSeen = System.currentTimeMillis()
            )
            db.child("users").child(firebaseUser.uid).setValue(user).await()

            Result.success(firebaseUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Login ─────────────────────────────────────────────────
    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user!!

            // Mark user online
            db.child("users").child(firebaseUser.uid).child("online").setValue(true).await()
            db.child("users").child(firebaseUser.uid).child("lastSeen")
                .setValue(System.currentTimeMillis()).await()

            Result.success(firebaseUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Logout ────────────────────────────────────────────────
    suspend fun logout() {
        currentUser?.let { user ->
            db.child("users").child(user.uid).child("online").setValue(false).await()
            db.child("users").child(user.uid).child("lastSeen")
                .setValue(System.currentTimeMillis()).await()
        }
        auth.signOut()
    }

    // ── Check if logged in ────────────────────────────────────
    fun isLoggedIn(): Boolean = auth.currentUser != null
}