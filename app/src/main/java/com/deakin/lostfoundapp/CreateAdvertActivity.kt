package com.deakin.lostfoundapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CreateAdvertActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etDescription: EditText
    private lateinit var etLocation: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var radioLost: RadioButton
    private lateinit var radioFound: RadioButton
    private lateinit var btnSelectImage: Button
    private lateinit var btnSave: Button
    private lateinit var imagePreview: ImageView

    private var selectedImageUri: Uri? = null
    private lateinit var databaseHelper: DatabaseHelper

    // ACTION_OPEN_DOCUMENT grants a persistable URI permission token.
    // This token survives activity restarts, so the image can still be
    // read later (e.g. in ItemListActivity) without a SecurityException.
    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                // Lock in read permission permanently for this URI.
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            } else {
                Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_advert)

        databaseHelper = DatabaseHelper(this)

        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etDescription = findViewById(R.id.etDescription)
        etLocation = findViewById(R.id.etLocation)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        radioLost = findViewById(R.id.radioLost)
        radioFound = findViewById(R.id.radioFound)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnSave = findViewById(R.id.btnSave)
        imagePreview = findViewById(R.id.imagePreview)

        setupSpinner()

        btnSelectImage.setOnClickListener {
            // OpenDocument requires an array of MIME types, not a single string.
            imagePickerLauncher.launch(arrayOf("image/*"))
        }

        btnSave.setOnClickListener {
            saveAdvert()
        }
    }

    private fun setupSpinner() {
        val categories = arrayOf(
            "Electronics",
            "Pets",
            "Wallet",
            "Keys",
            "Bags"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            categories
        )

        spinnerCategory.adapter = adapter
    }

    private fun saveAdvert() {
        val name = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val location = etLocation.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        val postType = when {
            radioLost.isChecked -> "Lost"
            radioFound.isChecked -> "Found"
            else -> ""
        }

        if (postType.isEmpty()) {
            Toast.makeText(this, "Please select Lost or Found", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.isEmpty() || phone.isEmpty() || description.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            return
        }

        val currentDateTime = SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        ).format(Date())

        val item = LostFoundItem(
            postType = postType,
            name = name,
            phone = phone,
            description = description,
            category = category,
            location = location,
            dateTime = currentDateTime,
            imageUri = selectedImageUri.toString()
        )

        val result = databaseHelper.insertItem(item)

        if (result != -1L) {
            Toast.makeText(this, "Advert saved successfully", Toast.LENGTH_SHORT).show()
            clearFields()
            finish()
        } else {
            Toast.makeText(this, "Failed to save advert", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearFields() {
        etName.text.clear()
        etPhone.text.clear()
        etDescription.text.clear()
        etLocation.text.clear()
        radioLost.isChecked = false
        radioFound.isChecked = false
        spinnerCategory.setSelection(0)
        selectedImageUri = null
        imagePreview.setImageDrawable(null)
    }
}