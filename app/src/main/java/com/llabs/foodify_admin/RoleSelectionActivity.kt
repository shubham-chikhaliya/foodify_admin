package com.llabs.foodify_admin

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class RoleSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        val btnAdmin = findViewById<MaterialButton>(R.id.btnAdmin)

        btnAdmin.setOnClickListener {
            showAdminCodeDialog()
        }
    }

    private fun showAdminCodeDialog() {
        val editText = EditText(this)
        editText.hint = "Enter Admin Code"
        editText.setPadding(50, 40, 50, 40)

        AlertDialog.Builder(this)
            .setTitle("Enter Admin Code")
            .setView(editText)
            .setPositiveButton("Login") { _, _ ->
                val code = editText.text.toString()
                if (code == "admin123") {
                    Toast.makeText(this, "Access Granted", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this, "Wrong Code", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
