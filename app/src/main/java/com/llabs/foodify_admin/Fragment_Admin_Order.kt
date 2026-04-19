package com.llabs.foodify_admin

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.*
import com.llabs.foodify_admin.databinding.FragmentAdminOrderBinding

class Fragment_Admin_Order : Fragment() {

    private var _binding: FragmentAdminOrderBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: DatabaseReference
    private lateinit var adapter: OrderAdapter
    private val ordersList = mutableListOf<Order>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            Log.d("ADMIN_FLOW", "Fragment_Admin_Order: onViewCreated started")
            database = FirebaseDatabase.getInstance("https://foodifydb-default-rtdb.firebaseio.com/").reference
            setupRecyclerView()
            fetchOrders()
        } catch (e: Exception) {
            Log.e("ADMIN_FLOW", "Critical initialization error: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter(
            onAcceptClick = { order ->
                handleButtonClick(order, "Accepted")
            },
            onAssignClick = { order ->
                handleButtonClick(order, "Preparing")
            }
        )
        binding.rvOrders.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOrders.adapter = adapter
    }

    private fun handleButtonClick(order: Order, newStatus: String) {
        // Step 1: Wrap in try-catch to prevent "app closed" crash
        try {
            val orderId = order.orderId
            
            // Step 2: Validate Data
            if (orderId.isNullOrEmpty()) {
                Log.e("ADMIN_FLOW", "Cannot update order: Order ID is NULL")
                Toast.makeText(context, "Error: Invalid Order Data", Toast.LENGTH_SHORT).show()
                return
            }

            Log.d("ADMIN_FLOW", "Updating Order $orderId to $newStatus")
            updateOrderStatus(orderId, newStatus)

        } catch (e: Exception) {
            Log.e("ADMIN_FLOW", "Button click error: ${e.message}")
            Toast.makeText(context, "Unexpected Error occurred", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateOrderStatus(orderId: String, newStatus: String) {
        val updates = mutableMapOf<String, Any>("status" to newStatus)
        
        if (newStatus == "Preparing") {
            updates["assignedDriver"] = "Driver Assigned" 
        }

        database.child("orders").child(orderId).updateChildren(updates)
            .addOnSuccessListener {
                // Step 3: Check Fragment lifecycle before UI updates
                if (isAdded && activity != null) {
                    Log.d("ADMIN_FLOW", "Order $orderId update SUCCESS")
                    Toast.makeText(requireContext(), "Order $newStatus Successfully!", Toast.LENGTH_SHORT).show()
                    
                    if (newStatus == "Preparing") {
                        navigateToDashboard()
                    }
                }
            }
            .addOnFailureListener { e ->
                if (isAdded && activity != null) {
                    Log.e("ADMIN_FLOW", "Order update FAILED: ${e.message}")
                    Toast.makeText(context, "Update Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun navigateToDashboard() {
        try {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
            bottomNav.selectedItemId = R.id.nav_home

            parentFragmentManager.beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragment_container, Fragment_Admin_Dashboard())
                .commit()
            Log.d("ADMIN_FLOW", "Successfully navigated to Dashboard")
        } catch (e: Exception) {
            Log.e("ADMIN_FLOW", "Navigation error: ${e.message}")
        }
    }

    private fun fetchOrders() {
        database.child("orders").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded || _binding == null) return
                ordersList.clear()
                for (orderSnapshot in snapshot.children) {
                    val order = orderSnapshot.getValue(Order::class.java)
                    if (order != null) {
                        order.orderId = orderSnapshot.key
                        ordersList.add(order)
                    }
                }
                adapter.updateList(ordersList.reversed())
            }
            override fun onCancelled(error: DatabaseError) {
                Log.e("ADMIN_FLOW", "Firebase fetch error: ${error.message}")
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
