package com.llabs.foodify_admin

import android.app.Application
import com.cloudinary.android.MediaManager

class FoodifyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val config = mutableMapOf<String, Any>()
        config["cloud_name"] = "dcnnkuqjx"
        config["api_key"] = "727985355783314"
        config["api_secret"] = "VscS7X-3UonlQ3r7mUre7-6A5yY"
        MediaManager.init(this, config)
    }
}
