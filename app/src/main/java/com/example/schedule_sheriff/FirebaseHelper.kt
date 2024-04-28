package com.example.schedule_sheriff

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

object FirebaseHelper {
    val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    val databaseReference: DatabaseReference = FirebaseDatabase.getInstance("https://opsc7311poe-aabc2-default-rtdb.europe-west1.firebasedatabase.app").getReference("users")
}
