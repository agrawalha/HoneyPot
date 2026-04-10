<<<<<<< HEAD
=======
/*package com.example.honeypot

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.honeypot.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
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
    }
    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {
                    val user = auth.currentUser

                    if (user != null && user.isEmailVerified) {
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(
                            this,
                            "Please verify your email before logging in",
                            Toast.LENGTH_LONG
                        ).show()

                        auth.signOut()
                    }
                } else {
                    Toast.makeText(
                        this,
                        "Invalid email or password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
    override fun onStart() {
        super.onStart()
        val user = auth.currentUser
        if (user != null && user.isEmailVerified) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}*/

>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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
<<<<<<< HEAD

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

=======
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.IOException
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private val database = FirebaseDatabase.getInstance().reference
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
        auth = FirebaseAuth.getInstance()
        binding.loginbutton.setOnClickListener {
            val email = binding.emailentry.text.toString().trim()
            val password = binding.passwordentry.text.toString().trim()
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter all credentials", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }
<<<<<<< HEAD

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

=======
        binding.signupbut.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null && user.isEmailVerified) {
                        val uid = user.uid
                        val currentFingerprint =
                            DeviceFingerprintUtil.getDeviceFingerprint(this)
                        checkDeviceFingerprint(uid, currentFingerprint)
                    } else {
                        Toast.makeText(
                            this,
                            "Please verify your email before logging in",
                            Toast.LENGTH_LONG
                        ).show()
                        auth.signOut()
                    }
                } else {
                    Toast.makeText(
                        this,
                        "Invalid email or password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }
    private fun generateEncryptionKey(): String {
        return (100000..999999).random().toString()
    }
    private fun saveEncryptionKey(uid: String, key: String) {
        val data = HashMap<String, Any>()
        data["encryptionKey"] = key
        data["verified"] = false
        data["keyExpiry"] = System.currentTimeMillis() + (5 * 60 * 1000)

        database.child("users")
            .child(uid)
            .child("security")
            .setValue(data)
    }
    private fun sendKeyToEmail(key: String) {
        val userEmail = FirebaseAuth.getInstance().currentUser?.email ?: return

        val json = JSONObject()
        json.put("service_id", "service_gsrbsrv")
        json.put("template_id", "template_fpuubu6")
        json.put("user_id", "Ok5sMVx2K0Thumr7N")

        val templateParams = JSONObject()
        templateParams.put("encryption_key", key) // Matches {{encryption_key}} in EmailJS
        templateParams.put("to_email", userEmail)

        json.put("template_params", templateParams)

        val body = RequestBody.create(
            "application/json; charset=utf-8".toMediaTypeOrNull(),
            json.toString()
        )

        val request = Request.Builder()
            .url("https://api.emailjs.com/api/v1.0/email/send")
            .post(body)
            .build()

        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, "Email failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    runOnUiThread {
                        Toast.makeText(this@LoginActivity, "6-digit code sent to your email!", Toast.LENGTH_LONG).show()
                    }
                }
            }
        })
    }
    private fun checkDeviceFingerprint(uid: String, currentFingerprint: String) {
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
        database.child("users").child(uid)
            .child("trustedDeviceFingerprint")
            .get()
            .addOnSuccessListener { snapshot ->
<<<<<<< HEAD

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

=======
                val storedFingerprint = snapshot.getValue(String::class.java)
                val sessionMode: String
                if (storedFingerprint == null) {
                    database.child("users").child(uid)
                        .child("trustedDeviceFingerprint")
                        .setValue(currentFingerprint)
                    sessionMode = "NORMAL"
                    saveSessionMode(sessionMode)
                    saveLoginSession(uid, currentFingerprint, sessionMode)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else if (storedFingerprint == currentFingerprint) {
                    sessionMode = "NORMAL"
                    saveSessionMode(sessionMode)
                    saveLoginSession(uid, currentFingerprint, sessionMode)
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    sessionMode = "DECOY"
                    val key = generateEncryptionKey()
                    saveEncryptionKey(uid, key)
                    sendKeyToEmail(key)
                    saveSessionMode(sessionMode)
                    saveLoginSession(uid, currentFingerprint, sessionMode)
                    // IMPORTANT: hacker goes ONLY to decoy MainActivity
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
            }
    }
    private fun saveLoginSession(
        uid: String,
        fingerprint: String,
        sessionMode: String
    ) {
        val deviceInfo = DeviceFingerprintUtil.getDeviceInfo()
        val sessionData = HashMap<String, Any>()
        sessionData["fingerprint"] = fingerprint
        sessionData["sessionMode"] = sessionMode
        sessionData["deviceModel"] = deviceInfo["deviceModel"]!!
        sessionData["manufacturer"] = deviceInfo["manufacturer"]!!
        sessionData["androidVersion"] = deviceInfo["androidVersion"]!!
        sessionData["timestamp"] = System.currentTimeMillis()
        database.child("users")
            .child(uid)
            .child("loginSessions")
            .push()
            .setValue(sessionData)
    }
    private fun saveSessionMode(mode: String) {
        val prefs = getSharedPreferences("session_prefs", MODE_PRIVATE)
        prefs.edit().putString("session_mode", mode).apply()
    }
    override fun onStart() {
        super.onStart()
        val user = auth.currentUser ?: return
        if (!user.isEmailVerified) return
        // Always go to MainActivity
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}