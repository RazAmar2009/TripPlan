package com.example.tripplan.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

// "object" means there is only ONE AuthManager in the whole app.
// Every screen that needs Firebase talks to it.
object AuthManager {

    private val auth = FirebaseAuth.getInstance()       // Firebase Authentication (accounts)
    private val db = FirebaseFirestore.getInstance()    // Firestore (database)

    // Is someone logged in right now?
    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    // 1) Create the account in Firebase Authentication
    // 2) Save the user's info in Firestore under: users/{uid}
    fun signUp(
        username: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid
                if (uid == null) {
                    onError("Something went wrong. Please try again.")
                    return@addOnSuccessListener
                }

                // The data we save in the database.
                // We do NOT save the password - Firebase Authentication keeps it safely.
                val userData = hashMapOf(
                    "uid" to uid,
                    "username" to username,
                    "email" to email,
                    "createdAt" to FieldValue.serverTimestamp()
                )

                db.collection("users").document(uid).set(userData)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { e -> onError(e.message ?: "Could not save user data") }
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Sign up failed")
            }
    }

    // Log in with an existing account
    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.message ?: "Login failed") }
    }

    // Send a "reset your password" email
    fun resetPassword(
        email: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onError(e.message ?: "Could not send reset email") }
    }

    fun logout() {
        auth.signOut()
    }
}