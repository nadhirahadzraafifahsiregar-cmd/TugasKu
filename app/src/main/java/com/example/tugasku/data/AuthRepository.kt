package com.example.tugasku.data

import com.google.firebase.auth.FirebaseAuth

class AuthRepository(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {

    fun isLoggedIn() = auth.currentUser != null
    fun currentEmail(): String = auth.currentUser?.email ?: ""

    fun login(email: String, password: String, onDone: (Exception?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { onDone(it.exception) }
    }

    fun register(email: String, password: String, onDone: (Exception?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { onDone(it.exception) }
    }

    fun logout() = auth.signOut()
}
