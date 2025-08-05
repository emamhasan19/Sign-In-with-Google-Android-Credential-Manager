package com.example.signinwithgoogleandroid

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.signinwithgoogleandroid.databinding.ActivityMainBinding
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private var googleIdTokenCredential: GoogleIdTokenCredential? = null
    
    // Client ID from the Google Developer Console
    private val clientId = "588203523939-jq83sdsmsn31svurlh6viar1gm86lsul.apps.googleusercontent.com"
    
    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        setupClickListeners()
    }
    
    private fun setupClickListeners() {
        binding.signInButton.setOnClickListener {
            initiateGoogleSignIn()
        }
    }
    
    private fun initiateGoogleSignIn() {
        lifecycleScope.launch {
            binding.progressCircular.visibility = View.VISIBLE
            binding.signInButton.isEnabled = false
            
            GoogleSignInManager.googleSignIn(
                context = this@MainActivity,
                clientId = clientId,
                doOnSuccess = { credential ->
                    binding.progressCircular.visibility = View.GONE
                    binding.signInButton.isEnabled = true
                    googleIdTokenCredential = credential
                    
                    // Navigate to user profile activity
                    navigateToUserProfile(credential)
                },
                doOnError = { exception ->
                    binding.progressCircular.visibility = View.GONE
                    binding.signInButton.isEnabled = true
                    Log.d(TAG, "${exception.localizedMessage}")
                    showSnackBar("${exception.localizedMessage}")
                }
            )
        }
    }
    
    private fun navigateToUserProfile(credential: GoogleIdTokenCredential) {
        val intent = Intent(this, UserProfileActivity::class.java).apply {
            putExtra("user_name", credential.displayName ?: "No name")
            putExtra("user_email", credential.id)
            putExtra("user_photo_url", credential.profilePictureUri?.toString())
        }
        startActivity(intent)
    }
    
    private fun showSnackBar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
}