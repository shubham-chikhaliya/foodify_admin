package com.llabs.foodify_admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.llabs.foodify_admin.databinding.ItemCustomerBinding

class CustomerAdapter(private val customers: List<Customer>) :
    RecyclerView.Adapter<CustomerAdapter.CustomerViewHolder>() {

    class CustomerViewHolder(val binding: ItemCustomerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        val customer = customers[position]
        holder.binding.apply {
            // Priority: Username -> Name -> Anonymous
            val displayName = customer.username ?: customer.name ?: "Anonymous"
            
            customerName.text = displayName
            customerEmail.text = customer.email ?: "No Email"
            customerPhone.text = customer.phone ?: "No Phone"
            orderCount.text = customer.orderCount.toString()
            
            // Set first letter of displayName as avatar
            avatarText.text = displayName.trim().firstOrNull()?.uppercase()?.toString() ?: "?"
        }
    }

    override fun getItemCount(): Int = customers.size
}
