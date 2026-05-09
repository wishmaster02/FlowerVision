package com.example.flowervision.presentation

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.example.flowervision.R
import com.example.flowervision.SettingsActivity
import com.example.flowervision.databinding.ActivityMainBinding
import com.example.flowervision.presentation.auth.AuthenticationActivity
import com.google.firebase.FirebaseException
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        binding.lifecycleOwner = this
        setContentView(binding.root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED){
                viewModel.authState.collect { user ->
                    if (user == null){
                        startAuthenticationActivity()
                    } else {
                        try {
                            user.reload().await()
                        } catch (ex: FirebaseException) {
                            Log.e("MainActivity", ex.toString())
                            viewModel.signOut()
                        }
                    }
                }
            }
        }

        val navHostFragment = binding.navHostFragment.getFragment<NavHostFragment>()
        val navController = navHostFragment.navController
        val toolbar = binding.toolbar
        val bottomNavigation = binding.bottomNav
        bottomNavigation.isItemHorizontalTranslationEnabled = false

        viewModel.isIncognitoModeEnabled.observe(this, Observer { value ->
            when (value) {
                true -> {
                    navController.setGraph(R.navigation.incognito_nav_graph)
                    bottomNavigation.inflateMenu(R.menu.incognito_main_menu)
                }
                false -> {
                    navController.setGraph(R.navigation.default_nav_graph)
                    bottomNavigation.inflateMenu(R.menu.default_main_menu)
                }
            }
            val appBarConfiguration = AppBarConfiguration.Builder(navController.graph).build()
            setSupportActionBar(toolbar)
            toolbar.setupWithNavController(navController, appBarConfiguration)
            bottomNavigation.setupWithNavController(navController)
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                item.isEnabled = false
                viewModel.deleteAccount { error ->
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                    item.isEnabled = true
                }
                true
            }
            R.id.action_settings -> {
                startSettingsActivity()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun startAuthenticationActivity() {
        val intent = Intent(this, AuthenticationActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun startSettingsActivity(){
        val intent = Intent(this, SettingsActivity::class.java)
        startActivity(intent)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater: MenuInflater = menuInflater
        if (viewModel.isIncognitoModeEnabled.value == true) {
            inflater.inflate(R.menu.incognito_toolbar_menu, menu)
        }
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}