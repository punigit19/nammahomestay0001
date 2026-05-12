package com.example.nammahomestay

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find the "Daily Menu" card by its ID
        // Find the Menu elements
        val menuCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.menuCard)
        val btnUpdateMenu = findViewById<android.widget.Button>(R.id.btnUpdateMenu)

// Set the click listener to open your MenuUpdateActivity
        btnUpdateMenu.setOnClickListener {
            val intent = android.content.Intent(this, MenuUpdateActivity::class.java)
            startActivity(intent)
        }

        // Find the "Inquiry Box" card by its ID
        // Find the Inquiry Card by the ID we just added in XML
        val inquiryCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardInquiry)

// If you want it to be clickable to open a new page later:
        inquiryCard.setOnClickListener {
            // Add navigation logic here
        }
        val tvInquiry = findViewById<android.widget.TextView>(R.id.tvLatestInquiry)
        val inquiryDb = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("inquiries")

// This listens for the most recent entry in the "inquiries" folder
        inquiryDb.limitToLast(1).addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    // This will pop up if the path "inquiries" is wrong or empty
                    android.widget.Toast.makeText(this@MainActivity, "Path 'inquiries' not found!", android.widget.Toast.LENGTH_LONG).show()
                    return
                }

                for (data in snapshot.children) {
                    val message = data.child("message").getValue(String::class.java)
                    val guestName = data.child("name").getValue(String::class.java)

                    if (message != null && guestName != null) {
                        tvInquiry.text = "$guestName: $message"
                    } else {
                        android.widget.Toast.makeText(this@MainActivity, "Found data, but 'name' or 'message' is missing", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
        })
        // 1. Initialize Firestore inside MainActivity
        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

// 2. Reference your Menu Card's text (You'll need to add an ID to your XML for this)
// For now, let's just make sure the data is being fetched correctly
        db.collection("homestays").document("my_property_id")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val liveMenu = snapshot.getString("daily_special")
                    // This will show a toast every time you update the menu!
                    android.widget.Toast.makeText(this, "Live Menu: $liveMenu", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

        // Action for the Daily Menu (Requirement: Update in < 60 seconds)
        menuCard.setOnClickListener {
            val intent = Intent(this, MenuUpdateActivity::class.java)
            startActivity(intent)
        }

        // Action for the Inquiry Box (Requirement: Immediate host-guest connection)
        inquiryCard.setOnClickListener {
            android.widget.Toast.makeText(this, "Opening Inquiry Box...", android.widget.Toast.LENGTH_SHORT).show()
        }
        // 1. Initialize the Realtime Database reference
        val database = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("host_profile")
        val ivProfile = findViewById<android.widget.ImageView>(R.id.ivProfilePicture)
        val etUrl = findViewById<android.widget.EditText>(R.id.etProfileImageUrl)

// 2. Button Logic: Save the URL to the cloud
        findViewById<android.widget.Button>(R.id.btnSaveProfileImage).setOnClickListener {
            val urlString = etUrl.text.toString()
            if (urlString.isNotEmpty()) {
                database.child("profileUrl").setValue(urlString).addOnSuccessListener {
                    android.widget.Toast.makeText(this, "Photo Updated!", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }

// 3. Real-time Listener: Show the photo instantly when the URL changes
        database.child("profileUrl").addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val url = snapshot.getValue(String::class.java)
                if (!url.isNullOrEmpty()) {
                    Glide.with(this@MainActivity)
                        .load(url)
                        .circleCrop() // Optional: makes it a circular profile pic
                        .into(ivProfile)
                }
            }
            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                // Handle error if needed
            }
        })
    }
}