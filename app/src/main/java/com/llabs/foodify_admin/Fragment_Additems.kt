package com.llabs.foodify_admin

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.llabs.foodify_admin.databinding.FragmentAdditemsBinding
import java.util.*

class Fragment_Additems : Fragment() {

    private var _binding: FragmentAdditemsBinding? = null
    private val binding get() = _binding!!
    
    private var database: DatabaseReference? = null
    private var storage: StorageReference? = null
    private var imageUri: Uri? = null

    // Permission Launcher
    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) openGallery()
        else Toast.makeText(context, "Permission denied to access gallery", Toast.LENGTH_SHORT).show()
    }

    // Image Picker Launcher
    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            try {
                if (_binding != null) binding.ivProductImage.setImageURI(imageUri)
                Log.d("ADD_ITEM_FLOW", "Image Selected: $imageUri")
            } catch (e: Exception) {
                Log.e("ADD_ITEM_FLOW", "Display Error: ${e.message}")
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdditemsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            database = FirebaseDatabase.getInstance("https://foodifydb-default-rtdb.firebaseio.com/").getReference("products")
            
            // Explicitly using bucket from google-services.json
            storage = FirebaseStorage.getInstance("gs://foodifydb.firebasestorage.app").getReference("product_images")
            
            setupSpinners()

            binding.cardProductImage.setOnClickListener { checkPermissionAndOpenGallery() }
            binding.btnClose.setOnClickListener { parentFragmentManager.popBackStack() }
            binding.btnSubmit.setOnClickListener { validateAndSubmit() }
            
        } catch (e: Exception) {
            Log.e("ADD_ITEM_FLOW", "Init Error: ${e.message}")
        }
    }

    private fun checkPermissionAndOpenGallery() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery()
        } else {
            requestPermissionLauncher.launch(permission)
        }
    }

    private fun openGallery() {
        try {
            val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
            pickImage.launch(intent)
        } catch (e: Exception) {
            Log.e("ADD_ITEM_FLOW", "Gallery Error: ${e.message}")
        }
    }

    private fun validateAndSubmit() {
        // DEBUG LOGGING AS REQUESTED
        try {
            Log.d("STEP", "Button clicked")
            Log.d("STEP", "URI: $imageUri")
            Log.d("STEP", "Scheme: ${imageUri?.scheme}")
        } catch (e: Exception) {
            Log.e("CRASH_FULL", "Before upload debug log crash", e)
        }

        val name = binding.edtFoodName.text.toString().trim()
        val price = binding.edtSellingPrice.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem?.toString() ?: "General"
        val desc = binding.edtDescription.text.toString().trim()
        val discount = binding.edtDiscountPrice.text.toString().trim()
        val spice = binding.spinnerSpiciness.selectedItem?.toString() ?: "Mild"
        val time = binding.edtPrepTime.text.toString().trim()
        val portion = binding.edtPortionSize.text.toString().trim()

        if (name.isEmpty() || price.isEmpty()) {
            Toast.makeText(context, "Name and Price are required", Toast.LENGTH_SHORT).show()
            return
        }

        if (imageUri == null) {
            Toast.makeText(context, "Please select an image", Toast.LENGTH_SHORT).show()
            return
        }

        uploadImageAndSaveProduct(name, price, category, desc, discount, spice, time, portion)
    }

    private fun uploadImageAndSaveProduct(
        name: String, price: String, cat: String, desc: String, 
        disc: String, spice: String, time: String, portion: String
    ) {
        val currentStorage = storage ?: return
        val uri = imageUri ?: return

        try {
            binding.btnSubmit.isEnabled = false
            Toast.makeText(context, "Uploading image...", Toast.LENGTH_SHORT).show()

            val imageRef = currentStorage.child("${UUID.randomUUID()}.jpg")

            // ADDED TRY-CATCH SPECIFICALLY AROUND PUTFILE TO PREVENT CRASH
            imageRef.putFile(uri)
                .addOnSuccessListener {
                    imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                        if (isAdded) saveToDb(name, price, cat, desc, disc, spice, time, portion, downloadUrl.toString())
                    }
                }
                .addOnFailureListener { e ->
                    if (isAdded && _binding != null) {
                        binding.btnSubmit.isEnabled = true
                        Log.e("ADD_ITEM_FLOW", "Upload Failed: ${e.message}")
                        Toast.makeText(context, "Upload Failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
        } catch (e: Exception) {
            Log.e("ADD_ITEM_FLOW", "Upload Crash: ${e.message}")
            e.printStackTrace()
            if (_binding != null) binding.btnSubmit.isEnabled = true
            Toast.makeText(context, "Fatal error during upload", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveToDb(n: String, p: String, c: String, d: String, dc: String, s: String, t: String, ps: String, url: String) {
        val currentDb = database ?: return
        try {
            val key = currentDb.push().key ?: UUID.randomUUID().toString()
            val product = MenuFood(key, n, c, p, url, true, d, t, ps, dc, s)

            currentDb.child(key).setValue(product).addOnSuccessListener {
                if (isAdded && _binding != null) {
                    Toast.makeText(context, "Item Added Successfully!", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            }.addOnFailureListener { e ->
                if (isAdded && _binding != null) {
                    binding.btnSubmit.isEnabled = true
                    Log.e("ADD_ITEM_FLOW", "Save Failed: ${e.message}")
                    Toast.makeText(context, "Save Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Log.e("ADD_ITEM_FLOW", "Save Crash: ${e.message}")
        }
    }

    private fun setupSpinners() {
        try {
            val cats = arrayOf("Main Course", "Starters", "Desserts", "Drinks")
            binding.spinnerCategory.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, cats).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            val spices = arrayOf("Mild", "Medium", "Hot", "Extra Hot")
            binding.spinnerSpiciness.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, spices).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
        } catch (e: Exception) { Log.e("ADD_ITEM_FLOW", "Spinner Error") }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
