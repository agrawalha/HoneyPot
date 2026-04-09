package com.example.honeypot

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.honeypot.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.loginbutton.setOnClickListener {
            val email = binding.emailentry.text.toString().trim()
            val password = binding.passwordentry.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter all credentials", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }

        binding.signupbut.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    private fun loginUser(email: String, password: String) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {

                val user = auth.currentUser ?: return@addOnSuccessListener

                if (!user.isEmailVerified) {
                    Toast.makeText(this, "Verify email first", Toast.LENGTH_SHORT).show()
                    auth.signOut()
                    return@addOnSuccessListener
                }

                checkDeviceFingerprint(user.uid)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()
            }
    }

    private fun checkDeviceFingerprint(uid: String) {

        val currentFingerprint =
            DeviceFingerprintUtil.getDeviceFingerprint(this)

        database.child("users").child(uid)
            .child("trustedDeviceFingerprint")
            .get()
            .addOnSuccessListener { snapshot ->

                val storedFingerprint =
                    snapshot.getValue(String::class.java)

                when {

                    // ✅ FIRST TIME LOGIN (SET ORIGINAL DEVICE)
                    storedFingerprint == null -> {

                        database.child("users").child(uid)
                            .updateChildren(
                                mapOf(
                                    "trustedDeviceFingerprint" to currentFingerprint,
                                    "session" to mapOf(
                                        "intruderMode" to "DECOY",
                                        "originalMode" to "NORMAL",
                                        "intruderFingerprint" to ""
                                    )
                                )
                            )

                        saveLoginSession(uid, currentFingerprint, "NORMAL")
                        openMain()
                    }

                    // ✅ TRUSTED DEVICE LOGIN
                    storedFingerprint == currentFingerprint -> {

                        database.child("users").child(uid)
                            .child("session")
                            .updateChildren(
                                mapOf(
                                    "originalMode" to "NORMAL"
                                )
                            )

                        saveLoginSession(uid, currentFingerprint, "NORMAL")
                        openMain()
                    }

                    // 🚨 INTRUDER DEVICE LOGIN
                    else -> {

                        database.child("users").child(uid)
                            .child("session")
                            .setValue(
                                mapOf(
                                    "intruderMode" to "DECOY",
                                    "originalMode" to "NORMAL",
                                    "intruderFingerprint" to currentFingerprint
                                )
                            )

                        val requestRef =
                            database.child("users").child(uid)
                                .child("accessRequest")

                        requestRef.get().addOnSuccessListener {
                            if (!it.exists()) {

                                val info =
                                    DeviceFingerprintUtil.getDeviceInfo()

                                requestRef.setValue(
                                    mapOf(
                                        "model" to info["deviceModel"],
                                        "manufacturer" to info["manufacturer"],
                                        "status" to "PENDING",
                                        "timestamp" to System.currentTimeMillis()
                                    )
                                )
                            }
                        }

                        saveLoginSession(uid, currentFingerprint, "DECOY")
                        openMain()
                    }
                }
            }
    }
    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun saveLoginSession(
        uid: String,
        fingerprint: String,
        mode: String
    ) {
        val info = DeviceFingerprintUtil.getDeviceInfo()
        database.child("users").child(uid)
            .child("loginSessions")
            .push()
            .setValue(
                mapOf(
                    "fingerprint" to fingerprint,
                    "sessionMode" to mode,
                    "deviceModel" to info["deviceModel"],
                    "manufacturer" to info["manufacturer"],
                    "androidVersion" to info["androidVersion"],
                    "timestamp" to System.currentTimeMillis()
                )
            )
    }
    override fun onStart() {
        super.onStart()

        val user = auth.currentUser ?: return
        if (!user.isEmailVerified) return

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}