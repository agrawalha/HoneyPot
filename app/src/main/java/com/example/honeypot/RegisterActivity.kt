package com.example.honeypot

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.honeypot.databinding.ActivityRegisterBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference
        binding.registerloginbutton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        binding.createaccountbutton.setOnClickListener {
            val email = binding.registeremail.text.toString().trim()
            val password = binding.registerpassword.text.toString().trim()
            val confirmPass = binding.registerconfirmpassword.text.toString().trim()
            val phone = binding.registerphone.text.toString().trim()

            if (email.isEmpty() || password.isEmpty() || confirmPass.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Enter all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPass) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            createUser(email, password, phone)
        }
    }
    private fun createUser(email: String, password: String, phone: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = auth.currentUser
                    firebaseUser?.sendEmailVerification()
                        ?.addOnCompleteListener { verifyTask ->
                            if (verifyTask.isSuccessful) {
                                saveUserData(email, password, phone)
                                Toast.makeText(
                                    this,
                                    "Verification email sent. Verify and login.",
                                    Toast.LENGTH_LONG
                                ).show()
                                auth.signOut()
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            } else {
<<<<<<< HEAD
                                Toast.makeText(
                                    this,
                                    "Email verification failed",
                                    Toast.LENGTH_SHORT
                                ).show()
=======
                                Toast.makeText(this, "Email verification failed", Toast.LENGTH_SHORT).show()
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
                            }
                        }
                } else {
                    Toast.makeText(
                        this,
                        task.exception?.message ?: "Registration failed",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
    private fun saveUserData(email: String, password: String, phone: String) {
        val userId = auth.currentUser?.uid ?: return
        val user = usermodal(
            email = email,
            password = password,
            phone = phone
        )
        database.child("users").child(userId).setValue(user)
    }
}
