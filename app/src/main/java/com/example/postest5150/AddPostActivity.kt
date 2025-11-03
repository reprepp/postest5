package com.example.postest5150

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AddPostActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etCaption: EditText
    private lateinit var ivPreview: ImageView
    private lateinit var btnAddImage: Button
    private lateinit var btnSave: Button

    private var imageUri: Uri? = null
    private var isEdit = false
    private var position = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_post)

        // Hubungkan komponen dari XML
        etUsername = findViewById(R.id.etUsername)
        etCaption = findViewById(R.id.etCaption)
        ivPreview = findViewById(R.id.ivPreview)
        btnAddImage = findViewById(R.id.btnAddImage)
        btnSave = findViewById(R.id.btnSave)

        // Cek apakah activity ini dalam mode edit
        isEdit = intent.getBooleanExtra("isEdit", false)
        if (isEdit) {
            position = intent.getIntExtra("position", -1)
            etUsername.setText(intent.getStringExtra("username"))
            etCaption.setText(intent.getStringExtra("caption"))
            val image = intent.getStringExtra("imageUri")
            if (!image.isNullOrEmpty()) {
                imageUri = Uri.parse(image)
                try {
                    ivPreview.setImageURI(imageUri)
                } catch (e: SecurityException) {
                    e.printStackTrace()
                    Toast.makeText(this, "Tidak dapat memuat gambar", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Tombol pilih gambar
        btnAddImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            }
            startActivityForResult(intent, 100)
        }

        // Tombol simpan postingan
        btnSave.setOnClickListener {
            val username = etUsername.text.toString()
            val caption = etCaption.text.toString()

            if (username.isEmpty() || caption.isEmpty() || imageUri == null) {
                Toast.makeText(this, "Isi semua data terlebih dahulu", Toast.LENGTH_SHORT).show()
            } else {
                val resultIntent = Intent().apply {
                    putExtra("username", username)
                    putExtra("caption", caption)
                    putExtra("imageUri", imageUri.toString())
                    putExtra("position", position)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }
    }

    // Menangani hasil pemilihan gambar
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data

            imageUri?.let { uri ->
                try {
                    // Simpan izin agar tetap bisa diakses setelah Activity ditutup
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    ivPreview.setImageURI(uri)
                } catch (e: SecurityException) {
                    e.printStackTrace()
                    Toast.makeText(this, "Gagal mengakses gambar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
