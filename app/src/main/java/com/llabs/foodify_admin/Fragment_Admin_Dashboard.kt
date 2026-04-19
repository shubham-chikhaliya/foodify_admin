package com.llabs.foodify_admin

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.*
import com.llabs.foodify_admin.databinding.FragmentAdminDashboardBinding

class Fragment_Admin_Dashboard : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = FirebaseDatabase.getInstance("https://foodifydb-default-rtdb.firebaseio.com/").reference

        fetchDashboardStats()

        binding.cardPendingOrders.setOnClickListener {
            navigateToFragment(Fragment_Admin_Order(), R.id.nav_orders)
        }

        binding.cardMenuItems.setOnClickListener {
            navigateToFragment(Fragment_Admin_Menu(), R.id.nav_menu)
        }

        binding.cardTotalCustomers.setOnClickListener {
            val fragment = Fragment_user().apply {
                arguments = Bundle().apply {
                    putString("type", "users")
                }
            }
            navigateToFragment(fragment, R.id.nav_users)
        }
    }

    private fun fetchDashboardStats() {
        // 1. Fetch Orders Node
        database.child("orders").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded || _binding == null) return
                
                var totalRevenue = 0.0
                var pendingCount = 0
                val totalOrders = snapshot.childrenCount

                for (snap in snapshot.children) {
                    val order = snap.getValue(Order::class.java)
                    if (order != null) {
                        val status = order.fetchSafeStatus()
                        // REVENUE LOGIC: Using Safe Fetchers
                        if (status == "Accepted" || status == "Preparing") {
                            totalRevenue += order.fetchSafePrice().toDoubleOrNull() ?: 0.0
                        }
                        
                        // PENDING LOGIC
                        if (status == "Pending") {
                            pendingCount++
                        }
                    }
                }

                binding.tvRevenueValue.text = "₹${totalRevenue.toInt()}"
                binding.tvOrderCount.text = "$totalOrders Orders"
                binding.tvPendingOrdersValue.text = pendingCount.toString()
                
                if (totalOrders > 0) {
                    val avg = totalRevenue / totalOrders
                    binding.tvAvgOrderValue.text = "₹${avg.toInt()}"
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // 2. Total Customers
        database.child("Users").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded || _binding == null) return
                binding.tvTotalCustomersValue.text = snapshot.childrenCount.toString()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // 3. Total Menu Items
        database.child("products").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded || _binding == null) return
                binding.tvMenuItemsValue.text = snapshot.childrenCount.toString()
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun navigateToFragment(fragment: Fragment, navItemId: Int) {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNav.selectedItemId = navItemId

        parentFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
