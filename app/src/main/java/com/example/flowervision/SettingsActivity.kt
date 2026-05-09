package com.example.flowervision

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceScreen
import androidx.preference.SwitchPreferenceCompat
import com.example.flowervision.presentation.PrivacyActivity
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        setSupportActionBar(findViewById(R.id.toolbar))
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.settings, SettingsFragment())
                .commit()
        }
    }

    class SettingsFragment : PreferenceFragmentCompat() {
        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            setPreferencesFromResource(R.xml.root_preferences, rootKey)

            val darkModeSwitch = findPreference<SwitchPreferenceCompat>("dark")
            val termsOfUse = findPreference<PreferenceScreen>("terms")

            val termsClickListener = Preference.OnPreferenceClickListener { preference ->
                val intent = Intent(requireContext(), PrivacyActivity::class.java)
                startActivity(intent)
                true
            }
            termsOfUse?.onPreferenceClickListener = termsClickListener

            darkModeSwitch?.setOnPreferenceChangeListener { _, newValue ->
                val value = newValue as Boolean
                lifecycleScope.launch {
                    if (value) {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                    } else {
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                    }
                }
                true
            }
        }
    }
}