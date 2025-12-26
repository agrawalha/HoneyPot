package com.example.honeypot
import AllFiles
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.honeypot.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var database: FirebaseDatabase
    private var sessionMode = "DECOY"
    private lateinit var databaseReference: DatabaseReference
    private val docitems = ArrayList<AllFiles>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance()
        databaseReference = database.reference

        binding.plusbutton.setOnClickListener {
            startActivity(Intent(this, AddFiles::class.java))
        }
        detectSessionMode {
            if (sessionMode == "NORMAL") {
                checkEncryptionVerification()
            } else {
                retrieveDocItems() // decoy gets fake data directly
            }
        }


        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private fun checkEncryptionVerification() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val currentFp = DeviceFingerprintUtil.getDeviceFingerprint(this)

        val ref = FirebaseDatabase.getInstance().reference

        ref.child("users").child(uid).child("trustedDeviceFingerprint")
            .get()
            .addOnSuccessListener { snap ->
                val trustedFp = snap.getValue(String::class.java)

                // ONLY trusted device can verify
                if (trustedFp != currentFp) {
                    retrieveDocItems()
                    return@addOnSuccessListener
                }

                ref.child("users").child(uid).child("security")
                    .get()
                    .addOnSuccessListener { sec ->
                        val verified = sec.child("verified")
                            .getValue(Boolean::class.java) ?: true
                        val expiry = sec.child("keyExpiry")
                            .getValue(Long::class.java) ?: 0L

                        if (!verified && System.currentTimeMillis() <= expiry) {
                            startActivity(
                                Intent(this, EnterEncryptionActivity::class.java)
                            )
                            finish()
                        } else {
                            retrieveDocItems()
                        }
                    }
            }
    }



    private fun detectSessionMode(callback: () -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        val currentFp = DeviceFingerprintUtil.getDeviceFingerprint(this)

        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(uid)
            .child("trustedDeviceFingerprint")
            .get()
            .addOnSuccessListener {
                sessionMode =
                    if (it.getValue(String::class.java) == currentFp) "NORMAL"
                    else "DECOY"
                callback()
            }
    }
    private fun retrieveDocItems() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val docRef = database.reference.child("userFiles").child(uid)
        docRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                docitems.clear()
                for (data in snapshot.children) {
                    val item = data.getValue(AllFiles::class.java) ?: continue
                    val finalItem =
                        if (sessionMode == "NORMAL") {
                            item.copy(
                                key = data.key,
                                fileUrl = item.realFileUrl
                            )
                        } else {
                            item.copy(
                                key = data.key,
                                fileUrl = item.decoyFileUrl
                            )
                        }
                    docitems.add(finalItem)
                }
                setAdapter()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }
    private fun setAdapter() {
        val adapter = itemsadapter(docitems,sessionMode) { position ->
            deleteItem(position)
        }
        binding.mainrecyclerview.layoutManager = LinearLayoutManager(this)
        binding.mainrecyclerview.adapter = adapter
    }
    private fun deleteItem(position: Int) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val itemKey = docitems[position].key ?: return
        database.reference
            .child("userFiles")
            .child(uid)
            .child(itemKey)
            .removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
            }
    }
}