package com.llabs.foodify_admin

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Customer(
    var id: String? = null,
    var name: String? = null,
    var email: String? = null,
    var phone: String? = null,
    var password: String? = null,
    var username: String? = null,
    var joinedDate: String? = null,
    var address: String? = null,
    var orderCount: Int = 0
) {
    constructor() : this(null, null, null, null, null, null, null, null, 0)
}
