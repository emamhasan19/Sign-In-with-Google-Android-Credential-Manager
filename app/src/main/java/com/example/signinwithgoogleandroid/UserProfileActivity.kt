package com.example.signinwithgoogleandroid

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.signinwithgoogleandroid.databinding.ActivityUserProfileBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class UserProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityUserProfileBinding
    
    companion object {
        private const val TAG = "UserProfileActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        setupUI()
        setupClickListeners()
    }
    
    private fun setupUI() {
        // Get user information from intent
        val userName = intent.getStringExtra("user_name") ?: "No name available"
        val userEmail = intent.getStringExtra("user_email") ?: "No email available"
        val userPhotoUrl = intent.getStringExtra("user_photo_url")
        
        // Display user information
        binding.nameText.text = userName
        binding.emailText.text = userEmail
        
        // Load profile picture if available
        userPhotoUrl?.let { photoUrl ->
            loadProfileImage(photoUrl)
        }
        
        Log.d(TAG, "User Name: $userName")
        Log.d(TAG, "User Email: $userEmail")
        Log.d(TAG, "User Photo URL: $userPhotoUrl")
    }
    
    private fun loadProfileImage(photoUrl: String) {
        try {
            Log.d(TAG, "Loading profile image from URL: $photoUrl")
            
            Glide.with(this)
                .load(photoUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .circleCrop()
                .into(binding.profileImage)
                
        } catch (e: Exception) {
            Log.e(TAG, "Error loading profile image: ${e.message}")
        }
    }
    
    private fun setupClickListeners() {
        binding.signOutButton.setOnClickListener {
            signOut()
        }
        
        binding.backButton.setOnClickListener {
            navigateBackToMain()
        }
    }
    
    private fun signOut() {
        lifecycleScope.launch {
            try {
                GoogleSignInManager.signOut(this@UserProfileActivity)
                showSnackBar("Signed out successfully")
                navigateBackToMain()
            } catch (e: Exception) {
                Log.e(TAG, "Error signing out: ${e.message}")
                showSnackBar("Error signing out: ${e.localizedMessage}")
            }
        }
    }
    
    private fun navigateBackToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            // Clear the task stack to prevent going back to this activity
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        finish()
    }
    
    private fun showSnackBar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}