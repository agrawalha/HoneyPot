package com.example.honeypot

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.honeypot.databinding.ActivityEnterEncryptionBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EnterEncryptionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEnterEncryptionBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEnterEncryptionBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.verifyButton.setOnClickListener {
            val enteredKey = binding.keyEditText.text.toString().trim()
            if (enteredKey.length != 6) {
                Toast.makeText(this, "Enter valid 6-digit key", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            verifyKey(enteredKey)
        }
    }
    private fun verifyKey(enteredKey: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(uid)
            .child("security")
            .get()
            .addOnSuccessListener { snapshot ->
                val storedKey = snapshot.child("encryptionKey").getValue(String::class.java)
                val expiry = snapshot.child("keyExpiry").getValue(Long::class.java) ?: 0L
                if (System.currentTimeMillis() > expiry) {
                    Toast.makeText(this, "Key expired", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }
                if (enteredKey == storedKey) {
                    FirebaseDatabase.getInstance().reference
                        .child("users")
                        .child(uid)
                        .child("session")
                        .updateChildren(
                            mapOf(
                                "originalMode" to "NORMAL",
                                "intruderMode" to "DECOY"
                            )
                        )
                    snapshot.ref.child("verified").setValue(true)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(this, "Invalid key", Toast.LENGTH_SHORT).show()
                }
            }
    }
}