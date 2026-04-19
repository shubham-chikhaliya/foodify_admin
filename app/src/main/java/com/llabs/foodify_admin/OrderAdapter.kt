package com.llabs.foodify_admin

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.llabs.foodify_admin.databinding.ItemOrderBinding

class OrderAdapter(
    private val onAcceptClick: (Order) -> Unit,
    private val onAssignClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    private var ordersList: List<Order> = emptyList()

    class OrderViewHolder(val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        try {
            val order = ordersList.getOrNull(position) ?: return
            val context = holder.itemView.context
            
            // USE SAFE FETCHERS TO PREVENT CASTING CRASHES
            val status = order.fetchSafeStatus()
            val payment = order.fetchSafePayment()

            holder.binding.apply {
                tvOrderId.text = order.orderId ?: "N/A"
                tvCustomerName.text = order.fetchSafeName()
                tvPhone.text = order.fetchSafePhone()
                tvAddress.text = order.fetchSafeAddress()
                tvBillValue.text = "₹${order.fetchSafePrice()}"

                // Payment Method UI Logic
                when {
                    "COD".equals(payment, true) -> {
                        tvPaymentMethod.text = "Cash on Delivery"
                        badgePayment.setCardBackgroundColor(ContextCompat.getColor(context, R.color.status_preparing_bg))
                        tvPaymentMethod.setTextColor(ContextCompat.getColor(context, R.color.status_preparing_text))
                    }
                    "RUPAY".equals(payment, true) || "ONLINE".equals(payment, true) -> {
                        tvPaymentMethod.text = "Online Payment (RuPay)"
                        badgePayment.setCardBackgroundColor(ContextCompat.getColor(context, R.color.status_pending_bg))
                        tvPaymentMethod.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text))
                    }
                    else -> {
                        tvPaymentMethod.text = payment
                        badgePayment.setCardBackgroundColor(ContextCompat.getColor(context, R.color.background_grey))
                        tvPaymentMethod.setTextColor(ContextCompat.getColor(context, R.color.text_grey))
                    }
                }

                btnAction.isEnabled = true
                btnAction.visibility = View.VISIBLE
                tvAssignedInfo.visibility = View.GONE

                when {
                    "Pending".equals(status, true) -> {
                        tvStatusText.text = "Pending"
                        badgeStatus.setCardBackgroundColor(ContextCompat.getColor(context, R.color.status_pending_bg))
                        tvStatusText.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text))
                        btnAction.text = "Accept Order"
                        btnAction.setBackgroundColor(ContextCompat.getColor(context, R.color.food_tag_orange))
                        btnAction.setOnClickListener {
                            btnAction.isEnabled = false
                            onAcceptClick(order)
                        }
                    }
                    "Accepted".equals(status, true) -> {
                        tvStatusText.text = "Accepted"
                        badgeStatus.setCardBackgroundColor(ContextCompat.getColor(context, R.color.status_pending_bg))
                        tvStatusText.setTextColor(ContextCompat.getColor(context, R.color.status_pending_text))
                        btnAction.text = "Assign Driver"
                        btnAction.setBackgroundColor(ContextCompat.getColor(context, R.color.admin_blue))
                        btnAction.setOnClickListener {
                            btnAction.isEnabled = false
                            onAssignClick(order)
                        }
                    }
                    "Preparing".equals(status, true) -> {
                        tvStatusText.text = "Preparing"
                        badgeStatus.setCardBackgroundColor(ContextCompat.getColor(context, R.color.status_preparing_bg))
                        tvStatusText.setTextColor(ContextCompat.getColor(context, R.color.status_preparing_text))
                        btnAction.visibility = View.GONE
                        tvAssignedInfo.visibility = View.VISIBLE
                        val driver = order.fetchSafeDriver()
                        tvAssignedInfo.text = if (driver.isNotBlank()) "Assigned to $driver" else "In Preparation"
                    }
                    else -> {
                        tvStatusText.text = status
                        btnAction.visibility = View.GONE
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ORDER_LOG", "Binding Error: ${e.message}")
        }
    }

    override fun getItemCount(): Int = ordersList.size

    fun updateList(newList: List<Order>) {
        this.ordersList = ArrayList(newList)
        notifyDataSetChanged()
    }
}
