package com.example.nammahomestay

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class MenuUpdateActivity : AppCompatActivity() {

    // Initialize Firestore
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_update)

        // Find the button
        val btnSaveMenu = findViewById<Button>(R.id.btnSaveMenu)

        // Set the click listener
        btnSaveMenu.setOnClickListener {
            val menuInput = findViewById<EditText>(R.id.etMenuDetails).text.toString()

            if (menuInput.isNotEmpty()) {
                // 1. Disable button to prevent double-clicks
                btnSaveMenu.isEnabled = false
                Toast.makeText(this, "Updating...", Toast.LENGTH_SHORT).show()

                val menuData = hashMapOf(
                    "daily_special" to menuInput,
                    "timestamp" to Timestamp.now()
                )

                // 2. Database interaction (Real-time sync requirement)
                val db = FirebaseFirestore.getInstance()
                db.collection("homestays").document("my_property_id")
                    .set(menuData)
                    .addOnSuccessListener {
                        // SUCCESS: Unfreeze and close
                        Toast.makeText(this, "Success! Menu Updated.", Toast.LENGTH_SHORT).show()
                        btnSaveMenu.isEnabled = true
                        finish()
                    }
                    .addOnFailureListener { e ->
                        // FAILURE: Unfreeze and show error
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                        btnSaveMenu.isEnabled = true
                    }
            } else {
                Toast.makeText(this, "Please type a menu item first", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveMenuToFirestore(menu: String) {
        // Create a data map
        val menuData = hashMapOf(
            "daily_special" to menu,
            "timestamp" to com.google.firebase.Timestamp.now()
        )

        // Save to a collection named "homestays"
        db.collection("homestays").document("my_property_id")
            .set(menuData)
            .addOnSuccessListener {
                Toast.makeText(this, "Menu Updated Successfully!", Toast.LENGTH_SHORT).show()
                finish() // Go back to the dashboard
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}