package com.sudarshan.foodwasteapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.auth.FirebaseAuth
import com.sudarshan.foodwasteapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (auth.currentUser != null) {
            showMainContent()
        } else {
            showAuthContent()
        }
    }

    fun showMainContent() {
        binding.authNavHostFragment.visibility = View.GONE
        binding.mainNavHostFragment.visibility = View.VISIBLE
        binding.bottomNavigation.visibility = View.VISIBLE

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.mainNavHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        // Show/hide bottom nav based on destination
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.nav_home, R.id.nav_inventory, R.id.nav_recipes,
                R.id.nav_donate, R.id.nav_analytics -> {
                    binding.bottomNavigation.visibility = View.VISIBLE
                }
                else -> {
                    binding.bottomNavigation.visibility = View.GONE
                }
            }
        }
    }

    fun showAuthContent() {
        binding.authNavHostFragment.visibility = View.VISIBLE
        binding.mainNavHostFragment.visibility = View.GONE
        binding.bottomNavigation.visibility = View.GONE
    }
}
