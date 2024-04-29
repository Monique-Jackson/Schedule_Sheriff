package com.example.schedule_sheriff

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

object FirebaseHelper {
    val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    val databaseReference: DatabaseReference =
        FirebaseDatabase.getInstance("https://opsc7311poe-aabc2-default-rtdb.europe-west1.firebasedatabase.app")
            .getReference("users")

    private var currentUser: String? = null // Store current user ID

    // Method to set current user
    fun setCurrentUser(userId: String?) {
        currentUser = userId
    }

    // Method to get current user
    fun getCurrentUser(): String? {
        return currentUser
    }
}


