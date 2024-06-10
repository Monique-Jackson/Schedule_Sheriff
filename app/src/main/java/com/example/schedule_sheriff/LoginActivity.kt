package com.example.schedule_sheriff

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import java.security.MessageDigest

//This is a test. Lord be with us.
class LoginActivity : AppCompatActivity() {

    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private  lateinit var signUpBtn:Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize views
        usernameEditText = findViewById(R.id.username)
        passwordEditText = findViewById(R.id.password)
        loginButton = findViewById(R.id.button)
        signUpBtn = findViewById(R.id.btnSignUp)

        //Click Listener for sign Up
        signUpBtn.setOnClickListener{
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
        }

        // Set click listener for login button
        loginButton.setOnClickListener {
            val username = usernameEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            // Check if username and password are not empty
            if (username.isNotEmpty() && password.isNotEmpty()) {
                // Retrieve hashed password from Firebase Realtime Database
                FirebaseHelper.databaseReference.child(username).child("password")
                    .addListenerForSingleValueEvent(object : ValueEventListener {
                        override fun onDataChange(snapshot: DataSnapshot) {
                            val hashedPassword = snapshot.getValue(String::class.java)

                            // Hash the entered password for comparison
                            val enteredHashedPassword = hashPassword(password)

                            // Check if the hashed passwords match
                            if (hashedPassword == enteredHashedPassword) {
                                // Passwords match, login successful
                                val userId = username
                                FirebaseHelper.setCurrentUser(userId)

                                Toast.makeText(
                                    this@LoginActivity,
                                    "Login successful",
                                    Toast.LENGTH_SHORT
                                ).show()
                                FirebaseHelper.saveTotalHours { success ->
                                    if (success) {

                                    } else { }
                                }
                                navigateToMainActivity()// Redirect to Dashboard
                                finish() // Close registration activity
                            } else {
                                // Passwords do not match, login failed
                                Toast.makeText(
                                    this@LoginActivity,
                                    "Invalid username or password",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                        override fun onCancelled(error: DatabaseError) {
                            // Handle database error
                            Toast.makeText(
                                this@LoginActivity,
                                "Database error",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    })
            } else {
                // Username or password is empty
                Toast.makeText(
                    this@LoginActivity,
                    "Please enter username and password",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun hashPassword(password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val hashedBytes = md.digest(password.toByteArray())
        return hashedBytes.fold("") { str, it -> str + "%02x".format(it) }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }
}