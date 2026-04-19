package com.llabs.foodify_admin

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.database.*
import com.llabs.foodify_admin.databinding.FragmentAdminMenuBinding

class Fragment_Admin_Menu : Fragment() {

    private var _binding: FragmentAdminMenuBinding? = null
    private val binding get() = _binding!!
    private lateinit var menuAdapter: MenuAdapter
    private lateinit var database: DatabaseReference
    private val menuList = mutableListOf<MenuFood>()
    
    private var selectedImageUri: Uri? = null

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            selectedImageUri = result.data?.data
            binding.ivOverlayImage.setImageURI(selectedImageUri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        try {
            database = FirebaseDatabase.getInstance("https://foodifydb-default-rtdb.firebaseio.com/").getReference("products")
            setupRecyclerView()
            fetchMenuItems()
            setupCategorySpinner()
        } catch (e: Exception) {
            Log.e("FirebaseError", "Initialization failed", e)
        }

        binding.btnAdd.setOnClickListener {
            binding.overlayDialog.visibility = View.VISIBLE
        }

        binding.btnCloseOverlay.setOnClickListener {
            binding.overlayDialog.visibility = View.GONE
        }

        binding.cardSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            imagePickerLauncher.launch(intent)
        }

        binding.btnSubmitOverlay.setOnClickListener {
            val name = binding.etOverlayDishName.text.toString().trim()
            val priceText = binding.etOverlayPrice.text.toString().trim()
            
            if (name.isEmpty() || priceText.isEmpty()) {
                Toast.makeText(requireContext(), "Name and Price are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedImageUri != null) {
                uploadImageToCloudinary(selectedImageUri!!)
            } else {
                saveProductToFirebase(null)
            }
        }
    }

    private fun setupCategorySpinner() {
        val categories = arrayOf("Main Course", "Starters", "Desserts", "Drinks", "Fast Food")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerOverlayCategory.adapter = adapter
    }

    private fun uploadImageToCloudinary(uri: Uri) {
        binding.btnSubmitOverlay.isEnabled = false
        Toast.makeText(requireContext(), "Uploading image...", Toast.LENGTH_SHORT).show()

        MediaManager.get().upload(uri)
            .unsigned("foodify_admin")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: Map<*, *>) {
                    val imageUrl = resultData["secure_url"] as String
                    saveProductToFirebase(imageUrl)
                }
                override fun onError(requestId: String?, error: ErrorInfo?) {
                    binding.btnSubmitOverlay.isEnabled = true
                    Toast.makeText(requireContext(), "Upload failed: ${error?.description}", Toast.LENGTH_SHORT).show()
                }
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
            }).dispatch()
    }

    private fun saveProductToFirebase(imageUrl: String?) {
        val productId = database.push().key ?: return
        val selectedCategory = binding.spinnerOverlayCategory.selectedItem.toString()
        
        val newItem = MenuFood(
            id = productId,
            name = binding.etOverlayDishName.text.toString().trim(),
            category = selectedCategory,
            price = binding.etOverlayPrice.text.toString().trim(),
            description = binding.etOverlayDescription.text.toString().trim(),
            prepTime = binding.etOverlayPrepTime.text.toString().trim(),
            portionSize = binding.etOverlayPortion.text.toString().trim(),
            imageUrl = imageUrl,
            isAvailable = true
        )

        database.child(productId).setValue(newItem)
            .addOnSuccessListener {
                binding.btnSubmitOverlay.isEnabled = true
                resetForm()
                Toast.makeText(requireContext(), "Item Added Successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                binding.btnSubmitOverlay.isEnabled = true
                Toast.makeText(requireContext(), "Firebase Error", Toast.LENGTH_SHORT).show()
            }
    }

    private fun resetForm() {
        binding.etOverlayDishName.text.clear()
        binding.etOverlayPrice.text.clear()
        binding.etOverlayDescription.text.clear()
        binding.etOverlayPrepTime.text.clear()
        binding.etOverlayPortion.text.clear()
        binding.ivOverlayImage.setImageResource(R.drawable.ic_upload)
        selectedImageUri = null
        binding.overlayDialog.visibility = View.GONE
    }

    private fun setupRecyclerView() {
        menuAdapter = MenuAdapter(menuList) { item ->
            item.id?.let { id -> database.child(id).removeValue() }
        }
        binding.rvMenu.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = menuAdapter
        }
    }

    private fun fetchMenuItems() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                menuList.clear()
                for (postSnapshot in snapshot.children) {
                    postSnapshot.getValue(MenuFood::class.java)?.let { menuList.add(it) }
                }
                menuAdapter.updateList(menuList)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
