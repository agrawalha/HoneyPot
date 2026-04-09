package com.example.honeypot

import AllFiles
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.honeypot.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var database: FirebaseDatabase
    private lateinit var fileRef: DatabaseReference
    private lateinit var sessionRef: DatabaseReference
    private lateinit var requestRef: DatabaseReference
    private var isOriginalDevice = false
    private var sessionMode = "DECOY"

    private val docitems = ArrayList<AllFiles>()
    private var fileListener: ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)


        database = FirebaseDatabase.getInstance()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            database.reference.child("users")
                .child(uid)
                .child("fcmToken")
                .setValue(token)
        }
        createNotificationChannel()
        fileRef = database.reference.child("userFiles").child(uid)
        sessionRef = database.reference.child("users").child(uid).child("session")
        requestRef = database.reference.child("users").child(uid).child("accessRequest")

        val currentFp = DeviceFingerprintUtil.getDeviceFingerprint(this)

        database.reference.child("users").child(uid)
            .child("trustedDeviceFingerprint")
            .get()
            .addOnSuccessListener {
                val trusted = it.getValue(String::class.java)
                isOriginalDevice = trusted == currentFp

                observeSessionMode()
                listenForAccessRequests()
                observeSecurityLock()
            }

        binding.plusbutton.setOnClickListener {
            startActivity(Intent(this, AddFiles::class.java))
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    // ---------------- SESSION OBSERVER ----------------

    private fun observeSessionMode() {
        sessionRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val intruderMode =
                    snapshot.child("intruderMode")
                        .getValue(String::class.java) ?: "DECOY"
                val originalMode =
                    snapshot.child("originalMode")
                        .getValue(String::class.java) ?: "NORMAL"
                sessionMode =
                    if (isOriginalDevice) originalMode
                    else intruderMode
                if(sessionMode == "NORMAL"){
                    binding.plusbutton.visibility = android.view.View.VISIBLE
                }else{
                    binding.plusbutton.visibility = android.view.View.GONE
                }
                attachFileListener()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // ---------------- ACCESS REQUEST LISTENER ----------------

    private fun listenForAccessRequests() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        requestRef.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                if (!isOriginalDevice) return
                if (!snapshot.exists()) return

                val status =
                    snapshot.child("status")
                        .getValue(String::class.java) ?: return

                if (status != "PENDING") return

                val model =
                    snapshot.child("model")
                        .getValue(String::class.java) ?: "Unknown"

                givenotificationtouser()

                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Access Request")
                    .setMessage("Device ($model) is requesting access for 5 minutes.")
                    .setCancelable(false)
                    .setPositiveButton("Allow") { _, _ ->
                        requestRef.child("status").setValue("APPROVED")
                        approveAccess()
                    }
                    .setNegativeButton("Deny") { _, _ ->
                        generateAndSendKey(uid)
                        requestRef.removeValue()
                    }
                    .show()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // ---------------- APPROVE LOGIC ----------------

    private fun approveAccess() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        sessionRef.updateChildren(
            mapOf(
                "intruderMode" to "NORMAL",
                "originalMode" to "DECOY"
            )
        )

        Handler(Looper.getMainLooper()).postDelayed({

            sessionRef.updateChildren(
                mapOf(
                    "intruderMode" to "DECOY",
                    "originalMode" to "DECOY"
                )
            )

            generateAndSendKey(uid)
            requestRef.removeValue()

        }, 300000) // 5 minutes
    }

    // ---------------- KEY GENERATION ----------------

    private fun generateAndSendKey(uid: String) {

        val key = (100000..999999).random().toString()
        val expiry = System.currentTimeMillis() + 300000

        database.reference.child("users")
            .child(uid)
            .child("security")
            .setValue(
                mapOf(
                    "encryptionKey" to key,
                    "keyExpiry" to expiry,
                    "verified" to false
                )
            )

        sendKeyNotification(key)
    }

    private fun sendKeyNotification(key: String) {
        val builder =
            androidx.core.app.NotificationCompat.Builder(this, "SECURITY_CHANNEL")
                .setSmallIcon(R.drawable.securityalert)
                .setContentTitle("Encryption Key")
                .setContentText("Your 6-digit key: $key")
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)

        getSystemService(android.app.NotificationManager::class.java)
            .notify(2001, builder.build())
    }

    // ---------------- SECURITY LOCK OBSERVER ----------------

    private fun observeSecurityLock() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        database.reference.child("users")
            .child(uid)
            .child("security")
            .addValueEventListener(object : ValueEventListener {

                override fun onDataChange(snapshot: DataSnapshot) {

                    if (!isOriginalDevice) return
                    if (!snapshot.exists()) return

                    val verified =
                        snapshot.child("verified")
                            .getValue(Boolean::class.java) ?: true

                    if (!verified) {
                        startActivity(
                            Intent(this@MainActivity, EnterEncryptionActivity::class.java)
                        )
                        finish()
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // ---------------- FILE LISTENER ----------------

    private fun attachFileListener() {

        fileListener?.let { fileRef.removeEventListener(it) }

        fileListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                docitems.clear()

                for (data in snapshot.children) {
                    val item =
                        data.getValue(AllFiles::class.java) ?: continue

                    docitems.add(
                        item.copy(
                            key = data.key,
                            fileUrl =
                                if (sessionMode == "NORMAL")
                                    item.realFileUrl
                                else
                                    item.decoyFileUrl
                        )
                    )
                }

                setAdapter()
            }

            override fun onCancelled(error: DatabaseError) {}
        }

        fileRef.addValueEventListener(fileListener!!)
    }

    private fun setAdapter() {
        binding.mainrecyclerview.layoutManager =
            LinearLayoutManager(this)

        binding.mainrecyclerview.adapter =
            itemsadapter(docitems, sessionMode) { pos ->
                deleteItem(pos)
            }
    }

    private fun deleteItem(position: Int) {

        val uid =
            FirebaseAuth.getInstance().currentUser?.uid ?: return

        val key = docitems[position].key ?: return

        database.reference.child("userFiles")
            .child(uid)
            .child(key)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            }
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >=
            android.os.Build.VERSION_CODES.O
        ) {
            val channel =
                android.app.NotificationChannel(
                    "SECURITY_CHANNEL",
                    "Security Alerts",
                    android.app.NotificationManager.IMPORTANCE_HIGH
                )

            getSystemService(android.app.NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }
    private fun givenotificationtouser() {
        val builder =
            androidx.core.app.NotificationCompat.Builder(this, "SECURITY_CHANNEL")
                .setSmallIcon(R.drawable.securityalert)
                .setContentTitle("Security Alert")
                .setContentText("A new device is attempting to access your account.")
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
        getSystemService(android.app.NotificationManager::class.java)
            .notify(1001, builder.build())
    }

}
