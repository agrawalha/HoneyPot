package com.example.honeypot
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.honeypot.databinding.ActivityAddFilesBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
class AddFiles : AppCompatActivity() {
    private lateinit var binding: ActivityAddFilesBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private var selectedFileUri: Uri? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddFilesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        binding.adddocumentsbutton.setOnClickListener {
            pickFile.launch("*/*")
        }
        binding.adddocbutton.setOnClickListener {
            uploadFileToCloudinary()
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private val pickFile =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedFileUri = uri
                val name = getFileName(uri)
                binding.documenttypeautofetched.text = fetchDocumentType(name)
                val dttype = fetchDocumentType(name)
                if(dttype=="PDF") {
                    binding.doctypeimage.setImageResource(R.drawable.pdf)
                } else if(dttype=="Video") {
                    binding.doctypeimage.setImageResource(R.drawable.video)
                } else if(dttype=="Word") {
                    binding.doctypeimage.setImageResource(R.drawable.doc)
                } else if(dttype=="Image") {
                    binding.doctypeimage.setImageResource(R.drawable.image)
                } else {
                    binding.doctypeimage.setImageResource(R.drawable.doc)
                }
                binding.FetchedSize.text = fetchFileSize(uri)
                binding.dateautofetched.text = fetchCurrentDate()
            }
        }

 /*   private fun uploadFileToCloudinary() {
        val uri = selectedFileUri ?: return

        val realFile = File.createTempFile("real_", null, cacheDir)
        contentResolver.openInputStream(uri)?.use { input ->
            realFile.outputStream().use { input.copyTo(it) }
        }

        val fileName = getFileName(uri)
        val extension = fileName.substringAfterLast('.', "dat")

        val decoyFile = createGarbageFile(extension)

        uploadSingleFile(realFile) { realUrl ->
            uploadSingleFile(decoyFile) { decoyUrl ->
                saveToFirebase(realUrl, decoyUrl)
            }
        }
    }*/
 private fun uploadFileToCloudinary() {
     val uri = selectedFileUri ?: return

     val fileName = getFileName(uri)
     val extension = fileName.substringAfterLast('.', "dat")

     // Use a unique filename with the correct extension directly in cacheDir
     // This is more reliable for Cloudinary than createTempFile with null suffixes
     val realFile = File(cacheDir, "real_${System.currentTimeMillis()}.$extension")

     try {
         contentResolver.openInputStream(uri)?.use { input ->
             realFile.outputStream().use { output ->
                 input.copyTo(output)
                 output.flush() // Ensure all data is written to disk
             }
         }
     } catch (e: Exception) {
         Toast.makeText(this, "Error preparing file", Toast.LENGTH_SHORT).show()
         return
     }

     val decoyFile = createGarbageFile(extension)

     uploadSingleFile(realFile) { realUrl ->
         uploadSingleFile(decoyFile) { decoyUrl ->
             saveToFirebase(realUrl, decoyUrl)
         }
     }
 }

  /*  private fun createGarbageFile(extension: String): File {
        val file = File.createTempFile("decoy_", ".$extension", cacheDir)
        val garbage = ByteArray(1024 * 40)
        Random().nextBytes(garbage)
        file.writeBytes(garbage)
        return file
    }*/
  private fun createGarbageFile(extension: String): File {
      val file = File(cacheDir, "decoy_${System.currentTimeMillis()}.$extension")

      if (extension.equals("pdf", ignoreCase = true)) {
          // A more complete minimal PDF structure that viewers will accept as valid
          val validEmptyPdf = "%PDF-1.1\n" +
                  "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n" +
                  "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n" +
                  "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] >> endobj\n" +
                  "xref\n0 4\n0000000000 65535 f\n0000000010 00000 n\n0000000060 00000 n\n0000000116 00000 n\n" +
                  "trailer << /Size 4 /Root 1 0 R >>\n" +
                  "startxref\n190\n%%EOF"
          file.writeText(validEmptyPdf)
      } else {
          // Random bytes work fine for images/videos because they just show as "corrupt"
          // but PDF viewers are much stricter about headers.
          val garbage = ByteArray(1024 * 20)
          Random().nextBytes(garbage)
          file.writeBytes(garbage)
      }
      return file
  }
    private fun uploadSingleFile(
        file: File,
        callback: (String) -> Unit
    ) {
        // 1. Determine the correct MIME type so Cloudinary recognizes it
        val mimeType = when {
            file.name.endsWith(".pdf", true) -> "application/pdf"
            file.name.endsWith(".jpg", true) || file.name.endsWith(".png", true) -> "image/jpeg"
            else -> "application/octet-stream"
        }.toMediaTypeOrNull()

        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                file.name, // This already has the .pdf extension from your previous fix
                file.asRequestBody(mimeType)
            )
            .addFormDataPart("upload_preset", "honepotfiles")
            // REMOVED: .addFormDataPart("resource_type", "raw") -> Let it be "auto"
            .build()

        val request = Request.Builder()
            // Use the standard upload endpoint
            .url("https://api.cloudinary.com/v1_1/djpdnxjhk/upload")
            .post(requestBody)
            .build()

        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@AddFiles, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                if (response.isSuccessful && responseData != null) {
                    val url = JSONObject(responseData).getString("secure_url")
                    callback(url)
                } else {
                    runOnUiThread {
                        Toast.makeText(this@AddFiles, "Cloudinary Error: ${response.code}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }

    private fun saveToFirebase(
        realUrl: String,
        decoyUrl: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val ref = database.reference.child("userFiles").child(uid)
        val key = ref.push().key ?: return

        val data = mapOf(
            "key" to key,
            "name" to binding.adddocname.text.toString(),
            "doctype" to binding.documenttypeautofetched.text.toString(),
            "filesize" to binding.FetchedSize.text.toString(),
            "datestored" to binding.dateautofetched.text.toString(),
            "realFileUrl" to realUrl,
            "decoyFileUrl" to decoyUrl
        )

        ref.child(key).setValue(data).addOnSuccessListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }


    private fun fetchFileSize(uri: Uri): String {
        var size = 0L

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndexOrThrow(OpenableColumns.SIZE)
                size = cursor.getLong(index)
            }
        }

        return if (size >= 1024 * 1024)
            "${size / (1024 * 1024)} MB"
        else
            "${size / 1024} KB"
    }


    private fun fetchDocumentType(name: String): String =
        when {
            name.endsWith(".pdf", true) -> "PDF"
            name.endsWith(".doc", true) || name.endsWith(".docx", true) -> "Word"
            name.endsWith(".jpg", true) || name.endsWith(".png", true) -> "Image"
            name.endsWith(".mp4", true) -> "Video"
            else -> "File"
        }

    private fun fetchCurrentDate(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

    private fun getFileName(uri: Uri): String {
        var name = "file"

        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                name = cursor.getString(index)
            }
        }

        return name
    }
}
