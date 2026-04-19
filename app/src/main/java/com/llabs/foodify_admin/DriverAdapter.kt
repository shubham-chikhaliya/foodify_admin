package com.llabs.foodify_admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.llabs.foodify_admin.databinding.ItemDriverBinding

class DriverAdapter(private val drivers: List<Driver>) :
    RecyclerView.Adapter<DriverAdapter.DriverViewHolder>() {

    class DriverViewHolder(val binding: ItemDriverBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DriverViewHolder {
        val binding = ItemDriverBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DriverViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DriverViewHolder, position: Int) {
        val driver = drivers[position]
        val context = holder.itemView.context
        
        holder.binding.apply {
            tvDriverName.text = driver.name
            tvSalary.text = "Salary: ₹${driver.salary}"
            tvRides.text = "Rides: ${driver.rides}"
            tvJoined.text = "Joined: ${driver.joinedDate}"
            tvRating.text = driver.rating.toString()
            tvStatus.text = driver.status
            
            if (driver.status == "Available") {
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_green))
            } else {
                tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_red))
            }
        }
    }

    override fun getItemCount(): Int = drivers.size
}
