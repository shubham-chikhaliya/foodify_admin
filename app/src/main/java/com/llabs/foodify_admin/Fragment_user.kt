package com.llabs.foodify_admin

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.*
import com.llabs.foodify_admin.databinding.FragmentUserBinding

class Fragment_user : Fragment() {

    private var _binding: FragmentUserBinding? = null
    private val binding get() = _binding!!

    private val customers = mutableListOf<Customer>()
    private val drivers = mutableListOf<Driver>()
    
    private lateinit var customerAdapter: CustomerAdapter
    private lateinit var driverAdapter: DriverAdapter
    
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = FirebaseDatabase.getInstance("https://foodifydb-default-rtdb.firebaseio.com/").reference
        
        setupRecyclerViews()
        fetchData()

        binding.btnCustomers.setOnClickListener { selectCustomersTab() }
        binding.btnDeliveryTeam.setOnClickListener { selectDriversTab() }
    }

    private fun setupRecyclerViews() {
        customerAdapter = CustomerAdapter(customers)
        driverAdapter = DriverAdapter(drivers)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = customerAdapter
    }

    private fun fetchData() {
        // Step 1: Fetch all orders to build a count map
        database.child("orders").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(orderSnapshot: DataSnapshot) {
                val orderCountMap = mutableMapOf<String, Int>()
                
                for (snap in orderSnapshot.children) {
                    // DEBUG: Check the field name in your Firebase (is it userId or userID?)
                    val userIdFromOrder = snap.child("userId").getValue(String::class.java)
                    
                    if (userIdFromOrder != null) {
                        orderCountMap[userIdFromOrder] = orderCountMap.getOrDefault(userIdFromOrder, 0) + 1
                        Log.d("OrderCountDebug", "Order Found for User: $userIdFromOrder | Total so far: ${orderCountMap[userIdFromOrder]}")
                    } else {
                        Log.w("OrderCountDebug", "Order ${snap.key} has NO userId field!")
                    }
                }
                
                // Step 2: Fetch Users and merge with counts
                fetchUsers(orderCountMap)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Orders fetch failed: ${error.message}")
            }
        })
    }

    private fun fetchUsers(orderCountMap: Map<String, Int>) {
        database.child("Users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(userSnapshot: DataSnapshot) {
                customers.clear()
                for (snap in userSnapshot.children) {
                    val user = snap.getValue(Customer::class.java)
                    if (user != null) {
                        val actualUserId = snap.key ?: ""
                        user.id = actualUserId
                        
                        // MATCHING LOGIC: orders.userId == users.key
                        user.orderCount = orderCountMap[actualUserId] ?: 0
                        
                        Log.d("OrderCountDebug", "User: ${user.username} | ID: $actualUserId | Count matched: ${user.orderCount}")
                        customers.add(user)
                    }
                }
                customerAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseError", "Users fetch failed: ${error.message}")
            }
        })
    }

    private fun selectCustomersTab() {
        binding.btnCustomers.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_selected_red)
        binding.btnCustomers.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        binding.btnDeliveryTeam.background = null
        binding.btnDeliveryTeam.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_grey))
        binding.recyclerView.adapter = customerAdapter
    }

    private fun selectDriversTab() {
        binding.btnDeliveryTeam.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tab_selected_red)
        binding.btnDeliveryTeam.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        binding.btnCustomers.background = null
        binding.btnCustomers.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_grey))
        binding.recyclerView.adapter = driverAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
