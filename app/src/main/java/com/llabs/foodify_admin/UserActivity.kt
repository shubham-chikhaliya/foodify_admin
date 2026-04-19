package com.llabs.foodify_admin

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class UserActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Fixed: Changed from activity_user to fragment_user as activity_user does not exist
        setContentView(R.layout.fragment_user)
    }
}
