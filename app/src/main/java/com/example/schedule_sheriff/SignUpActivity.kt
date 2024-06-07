package com.example.schedule_sheriff

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.security.MessageDigest

class SignUpActivity : AppCompatActivity() {
    private lateinit var usernameEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var signUpButton: Button
    private lateinit var backButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        // Initialize views
        usernameEditText = findViewById(R.id.editTextUsername)
        passwordEditText = findViewById(R.id.editTextPassword)
        confirmPasswordEditText = findViewById(R.id.editTextConfirmPassword)
        signUpButton = findViewById(R.id.buttonSignUp)
        backButton = findViewById(R.id.Back_Button) // Add this line to initialize the back button

        // Set click listener for sign up button
        signUpButton.setOnClickListener {
            val username = usernameEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            // Perform validation checks
            if (validateInput(username, password, confirmPassword)) {
                // Hash the password before storing in Realtime Database
                val hashedPassword = hashPassword(password)

                // Save user details to Realtime Database
                val userId = username

                // User does not exist, write to database
                FirebaseHelper.databaseReference.child(userId).child("username").setValue(username)
                FirebaseHelper.databaseReference.child(userId).child("password").setValue(hashedPassword)
                FirebaseHelper.saveTotalTrophies(1){}

                Toast.makeText(
                    this, "Registration successful. Please login.",
                    Toast.LENGTH_SHORT
                ).show()
                navigateToLoginActivity() // Redirect to login activity
                finish() // Close registration activity
            }
        }

        backButton.setOnClickListener {
            navigateToLoginActivity() // Redirect to login activity
            finish() // Close sign up activity
        }
    }

    private fun hashPassword(password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val hashedBytes = md.digest(password.toByteArray())
        return hashedBytes.fold("") { str, it -> str + "%02x".format(it) }
    }

    private fun validateInput( username: String, password: String, confirmPassword: String ): Boolean {
        // Check if username is empty
        if (username.isEmpty()) {
            Toast.makeText(this, "Username cannot be empty.", Toast.LENGTH_SHORT).show()
            return false
        }

        // Check if password meets requirements
        val passwordPattern =
            "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=])(?=\\S+\$).{8,}".toRegex()
        if (!passwordPattern.matches(password)) {
            Toast.makeText(
                this,
                "Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one digit, and one special character.",
                Toast.LENGTH_LONG
            ).show()
            return false
        }

        // Check if passwords match
        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }


    private fun navigateToLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
    }
}