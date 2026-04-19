package com.llabs.foodify_admin

data class Driver(
    val name: String,
    val salary: Int,
    val rides: Int,
    val joinedDate: String,
    val rating: Double,
    val status: String // "Available", "Busy"
)
