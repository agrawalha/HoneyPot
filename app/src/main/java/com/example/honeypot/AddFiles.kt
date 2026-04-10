package com.example.honeypot
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
<<<<<<< HEAD
import android.util.Log
=======
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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
<<<<<<< HEAD
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
class AddFiles : BaseActivity() {
=======
class AddFiles : AppCompatActivity() {
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
    private lateinit var binding: ActivityAddFilesBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private var selectedFileUri: Uri? = null
    override fun onCreate(savedInstanceState: Bundle?) {
<<<<<<< HEAD

=======
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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

<<<<<<< HEAD
    private fun uploadFileToCloudinary() {
        val uri = selectedFileUri ?: run {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = getFileName(uri)
        val extension = fileName.substringAfterLast('.', "").lowercase()

        if (extension.isEmpty()) {
            Toast.makeText(this, "Invalid file type", Toast.LENGTH_SHORT).show()
            return
        }

        // Create real file with proper extension
        val realFile = File(cacheDir, "real_${System.currentTimeMillis()}.$extension")

        try {
            // Copy the file content properly
            contentResolver.openInputStream(uri)?.use { input ->
                realFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            // Verify the file was created and has content
            if (!realFile.exists() || realFile.length() == 0L) {
                Toast.makeText(this, "Failed to prepare file", Toast.LENGTH_SHORT).show()
                return
            }

            Log.d("FILE_INFO", "Real file: ${realFile.name}, Size: ${realFile.length()} bytes")

        } catch (e: Exception) {
            Log.e("FILE_ERROR", "Error creating file: ${e.message}")
            Toast.makeText(this, "Error preparing file: ${e.message}", Toast.LENGTH_SHORT).show()
            return
        }

        val decoyFile = createGarbageFile(extension)

        // Upload real file first
        uploadSingleFile(realFile) { realUrl ->
            if (realUrl.isNotEmpty()) {
                // Only proceed if real upload worked
                uploadSingleFile(decoyFile) { decoyUrl ->
                    if (decoyUrl.isNotEmpty()) {
                        saveToFirebase(realUrl, decoyUrl)
                    } else {
                        Toast.makeText(this, "Decoy upload failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Real file upload failed", Toast.LENGTH_SHORT).show()
            }
        }
    }
 /*private fun uploadFileToCloudinary() {
=======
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
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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
<<<<<<< HEAD
 }*/
=======
 }
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d

  /*  private fun createGarbageFile(extension: String): File {
        val file = File.createTempFile("decoy_", ".$extension", cacheDir)
        val garbage = ByteArray(1024 * 40)
        Random().nextBytes(garbage)
        file.writeBytes(garbage)
        return file
    }*/
<<<<<<< HEAD
  /*private fun createGarbageFile(extension: String): File {
=======
  private fun createGarbageFile(extension: String): File {
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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
<<<<<<< HEAD
  }*/
  private fun createGarbageFile(extension: String): File {
      val file = File(cacheDir, "decoy_${System.currentTimeMillis()}.$extension")

      when (extension.lowercase()) {
          "pdf" -> {
              val validEmptyPdf = "%PDF-1.1\n1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] >> endobj\nxref\n0 4\n0000000000 65535 f\n0000000010 00000 n\n0000000060 00000 n\n0000000116 00000 n\ntrailer << /Size 4 /Root 1 0 R >>\nstartxref\n190\n%%EOF"
              file.writeText(validEmptyPdf)
          }
          "jpg", "jpeg", "png", "webp" -> {
              // This is a Base64 encoded 1x1 transparent pixel.
              // It is a VALID image file that Cloudinary will accept.
              val tinyPixelBase64 = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
              val imageBytes = android.util.Base64.decode(tinyPixelBase64, android.util.Base64.DEFAULT)
              file.writeBytes(imageBytes)
          }
          else -> {
              // For Video or Word docs, random bytes usually work as "corrupt" files
              val garbage = ByteArray(1024 * 10)
              Random().nextBytes(garbage)
              file.writeBytes(garbage)
          }
      }
      return file
=======
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
  }
    private fun uploadSingleFile(
        file: File,
        callback: (String) -> Unit
    ) {
<<<<<<< HEAD
        // Verify file exists and has content before uploading
        if (!file.exists()) {
            Log.e("UPLOAD_ERROR", "File does not exist: ${file.path}")
            runOnUiThread {
                Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show()
                callback("")
            }
            return
        }

        if (file.length() == 0L) {
            Log.e("UPLOAD_ERROR", "File is empty: ${file.path}")
            runOnUiThread {
                Toast.makeText(this, "File is empty", Toast.LENGTH_SHORT).show()
                callback("")
            }
            return
        }

        Log.d("UPLOAD_START", "Uploading file: ${file.name}, Size: ${file.length()} bytes")

        // 1. Determine resource_type
        val extension = file.extension.lowercase()
        val resourceType = when (extension) {
            "jpg", "jpeg", "png", "webp", "gif", "bmp" -> "image"
            "mp4", "mov", "avi", "mkv", "webm" -> "video"
            else -> "raw"
        }

        // 2. Determine MIME type
        val mimeType = when (extension) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "bmp" -> "image/bmp"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "avi" -> "video/x-msvideo"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            else -> "application/octet-stream"
        }.toMediaTypeOrNull()

        // 3. Build the request
=======
        // 1. Determine the correct MIME type so Cloudinary recognizes it
        val mimeType = when {
            file.name.endsWith(".pdf", true) -> "application/pdf"
            file.name.endsWith(".jpg", true) || file.name.endsWith(".png", true) -> "image/jpeg"
            else -> "application/octet-stream"
        }.toMediaTypeOrNull()

>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
<<<<<<< HEAD
                file.name,
                file.asRequestBody(mimeType)
            )
            .addFormDataPart("upload_preset", "honeypotfiles1")
            .build()

        // 4. Create request with resource type in URL path
        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/dzgp9qwca/$resourceType/upload")
=======
                file.name, // This already has the .pdf extension from your previous fix
                file.asRequestBody(mimeType)
            )
            .addFormDataPart("upload_preset", "honepotfiles")
            // REMOVED: .addFormDataPart("resource_type", "raw") -> Let it be "auto"
            .build()

        val request = Request.Builder()
            // Use the standard upload endpoint
            .url("https://api.cloudinary.com/v1_1/djpdnxjhk/upload")
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
            .post(requestBody)
            .build()

        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
<<<<<<< HEAD
                Log.e("UPLOAD_FAIL", "Network error: ${e.message}")
                runOnUiThread {
                    Toast.makeText(
                        this@AddFiles,
                        "Network Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    callback("")
=======
                runOnUiThread {
                    Toast.makeText(this@AddFiles, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
<<<<<<< HEAD
                Log.d("CLOUDINARY_RESPONSE", "Code: ${response.code}, Body: $responseData")

                if (response.isSuccessful && responseData != null) {
                    try {
                        val url = JSONObject(responseData).getString("secure_url")
                        Log.d("UPLOAD_SUCCESS", "File uploaded: $url")
                        runOnUiThread {
                            callback(url)
                        }
                    } catch (e: Exception) {
                        Log.e("PARSE_ERROR", "Failed to parse response: ${e.message}")
                        runOnUiThread {
                            Toast.makeText(
                                this@AddFiles,
                                "Error parsing response",
                                Toast.LENGTH_SHORT
                            ).show()
                            callback("")
                        }
                    }
                } else {
                    Log.e("CLOUDINARY_ERROR", "Upload failed: Code ${response.code}, Body: $responseData")
                    runOnUiThread {
                        Toast.makeText(
                            this@AddFiles,
                            "Cloudinary Error ${response.code}: ${responseData ?: "Unknown error"}",
                            Toast.LENGTH_LONG
                        ).show()
                        callback("")
=======
                if (response.isSuccessful && responseData != null) {
                    val url = JSONObject(responseData).getString("secure_url")
                    callback(url)
                } else {
                    runOnUiThread {
                        Toast.makeText(this@AddFiles, "Cloudinary Error: ${response.code}", Toast.LENGTH_SHORT).show()
>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
                    }
                }
            }
        })
    }
<<<<<<< HEAD
  /*  private fun uploadSingleFile(
        file: File,
        callback: (String) -> Unit
    ) {
        // 1. Determine resource_type
        val extension = file.extension.lowercase()
        val resourceType = when (extension) {
            "jpg", "jpeg", "png", "webp", "gif", "bmp" -> "image"
            "mp4", "mov", "avi", "mkv", "webm" -> "video"
            else -> "raw" // For PDF, Word, etc.
        }

        // 2. Determine MIME type
        val mimeType = when (extension) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "gif" -> "image/gif"
            "webp" -> "image/webp"
            "bmp" -> "image/bmp"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "avi" -> "video/x-msvideo"
            "mkv" -> "video/x-matroska"
            "webm" -> "video/webm"
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            else -> "application/octet-stream"
        }.toMediaTypeOrNull()

        // 3. Build the request - IMPORTANT: Use the correct URL path with resource_type
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart(
                "file",
                file.name,
                file.asRequestBody(mimeType)
            )
            .addFormDataPart("upload_preset", "honeypotfiles1")
            .build()

        // 4. Use the correct Cloudinary URL with resource_type in the path
        val request = Request.Builder()
            .url("https://api.cloudinary.com/v1_1/dzgp9qwca/$resourceType/upload")
            .post(requestBody)
            .build()

        OkHttpClient().newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("UPLOAD_FAIL", "Network error: ${e.message}")
                runOnUiThread {
                    Toast.makeText(
                        this@AddFiles,
                        "Network Error: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    callback("")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                Log.d("CLOUDINARY_RESPONSE", "Code: ${response.code}, Body: $responseData")

                if (response.isSuccessful && responseData != null) {
                    try {
                        val url = JSONObject(responseData).getString("secure_url")
                        runOnUiThread {
                            callback(url)
                        }
                    } catch (e: Exception) {
                        Log.e("PARSE_ERROR", "Failed to parse response: ${e.message}")
                        runOnUiThread {
                            Toast.makeText(
                                this@AddFiles,
                                "Error parsing response",
                                Toast.LENGTH_SHORT
                            ).show()
                            callback("")
                        }
                    }
                } else {
                    Log.e("CLOUDINARY_ERROR", "Upload failed: Code ${response.code}, Body: $responseData")
                    runOnUiThread {
                        Toast.makeText(
                            this@AddFiles,
                            "Cloudinary Error: ${response.code}",
                            Toast.LENGTH_SHORT
                        ).show()
                        callback("")
                    }
                }
            }
        })
    }*/
=======

>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
    private fun saveToFirebase(
        realUrl: String,
        decoyUrl: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val ref = database.reference.child("userFiles").child(uid)
        val key = ref.push().key ?: return
<<<<<<< HEAD
=======

>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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
<<<<<<< HEAD
=======


>>>>>>> 0a31e765241149812a206367fa88e1e8f30c6f1d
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
