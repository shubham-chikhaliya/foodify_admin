package com.llabs.foodify_admin

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class MenuFood(
    var id: String? = null,
    var name: String? = null,
    var category: String? = null,
    var price: String? = null,
    var imageUrl: String? = null,
    var isAvailable: Boolean = true,
    var description: String? = null,
    var prepTime: String? = null,
    var portionSize: String? = null,
    var discountPrice: String? = null,
    var spiciness: String? = null,
    var likeCount: Int = 0,
    var averageRating: Float = 0f,
    var totalRatings: Int = 0
) {
    // Nullary constructor required for Firebase
    constructor() : this(null, null, null, null, null, true, null, null, null, null, null, 0, 0f, 0)
}
