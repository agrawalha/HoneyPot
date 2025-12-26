package com.example.honeypot

import AllFiles
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.honeypot.databinding.ListitemsBinding

class itemsadapter(
    private val items: ArrayList<AllFiles>,
    private val sessionMode: String,
    private val onDeleteClick: (Int) -> Unit
) : RecyclerView.Adapter<itemsadapter.FileViewHolder>() {

    class FileViewHolder(val binding: ListitemsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ListitemsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FileViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val item = items[position]

        // Bind Text Data
        holder.binding.txtFileName.text = item.name
        holder.binding.txtFileType.text = item.doctype
        holder.binding.txtFileSize.text = item.filesize
        holder.binding.txtUploadDate.text = item.datestored

        // Handle Click to Open File
        holder.binding.imgFileIcon.setOnClickListener {
            // FIX: Use item.fileUrl (the actual Cloudinary link) instead of item.key
            item.fileUrl?.let { url ->
                openfile(holder.itemView.context, url, item.doctype ?: "File")
            } ?: run {
                Toast.makeText(holder.itemView.context, "URL not found", Toast.LENGTH_SHORT).show()
            }
        }

        // Handle Security Status Display
        if (sessionMode == "NORMAL") {
            holder.binding.txtSecurityStatus.text = "NORMAL"
            holder.binding.txtSecurityStatus.setTextColor(
                holder.itemView.context.getColor(R.color.green)
            )
        } else {
            holder.binding.txtSecurityStatus.text = "DECOY"
            holder.binding.txtSecurityStatus.setTextColor(
                holder.itemView.context.getColor(R.color.red)
            )
        }

        // Set File Icon Based on Type
        val dttype = item.doctype?.trim() ?: ""
        when (dttype) {
            "PDF" -> holder.binding.imgFileIcon.setImageResource(R.drawable.pdf)
            "Word" -> holder.binding.imgFileIcon.setImageResource(R.drawable.doc)
            "Image" -> holder.binding.imgFileIcon.setImageResource(R.drawable.image)
            "Video" -> holder.binding.imgFileIcon.setImageResource(R.drawable.video)
            else -> holder.binding.imgFileIcon.setImageResource(R.drawable.pdf)
        }

        // Handle Delete Button
        holder.binding.deletebutton.setOnClickListener {
            onDeleteClick(position)
        }
    }

    /**
     * Opens the file using an Intent.
     * Uses the doctype to set the correct MimeType so the OS knows which app to use.
     */
    private fun openfile(context: Context, fileUrl: String, docType: String) {
        try {
            val uri = Uri.parse(fileUrl)

            // Map our internal doctype string to standard Mime Types
            val mimeType = when (docType) {
                "PDF" -> "application/pdf"
                "Word" -> "application/msword"
                "Image" -> "image/*"
                "Video" -> "video/*"
                else -> "*/*"
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                // Grant permission to external apps to read this URI
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(intent, "Open $docType with:")
            context.startActivity(chooser)

        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open this file type", Toast.LENGTH_SHORT).show()
        }
    }
}