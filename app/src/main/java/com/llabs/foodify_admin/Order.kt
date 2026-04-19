package com.llabs.foodify_admin

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Order(
    var orderId: String? = null,
    var customerName: Any? = null,
    var userName: Any? = null,
    var phone: Any? = null,
    var address: Any? = null,
    var totalPrice: Any? = null,
    var totalBill: Any? = null,
    var status: Any? = "Pending",
    var assignedDriver: Any? = null,
    var paymentMethod: Any? = null
) {
    // Required empty constructor for Firebase
    constructor() : this(null, null, null, null, null, null, null, "Pending", null, null)

    fun fetchSafeName(): String = (customerName ?: userName ?: "Unknown User").toString()
    fun fetchSafePrice(): String = (totalPrice ?: totalBill ?: "0").toString()
    fun fetchSafeStatus(): String = (status ?: "Pending").toString()
    fun fetchSafePayment(): String = (paymentMethod ?: "Unknown").toString()
    fun fetchSafePhone(): String = (phone ?: "N/A").toString()
    fun fetchSafeAddress(): String = (address ?: "N/A").toString()
    fun fetchSafeDriver(): String = (assignedDriver ?: "").toString()
}
