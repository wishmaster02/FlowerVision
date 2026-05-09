package com.example.flowervision

import android.app.Application
import android.content.Context
import android.util.Log
import android.webkit.WebView
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.initialize
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltAndroidApp
class MainApplication: Application() {

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var firestore: FirebaseFirestore
    @Inject lateinit var storage: FirebaseStorage
    @Inject lateinit var context: Application

    override fun onCreate() {
        super.onCreate()
        //configureServices()
        setupPreferences(context)

        auth.addAuthStateListener { auth ->
            AuthState.userState.value = auth.currentUser
        }
        val listener = FirebaseAuth.IdTokenListener { auth ->
            AuthState.userState.value = auth.currentUser
        }
        auth.addIdTokenListener(listener)
        WebView(context).loadUrl("about:blank")
    }

    private fun clearCache(){
        cacheDir.listFiles()?.forEach { file ->
            file.deleteRecursively()
        }
    }

    private fun setupPreferences(context: Context) {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        val mode = preferences.getBoolean("dark", false)
        when (mode) {
            true -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            false -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    private fun configureAppCheck(){
        Firebase.initialize(context = this)
        Firebase.appCheck.installAppCheckProviderFactory(
            PlayIntegrityAppCheckProviderFactory.getInstance(),
        )
    }

    private fun configureServices(){
        if(BuildConfig.DEBUG){
            auth.useEmulator(LOCALHOST, AUTH_PORT)
            firestore.useEmulator(LOCALHOST, FIRESTORE_PORT)
            storage.useEmulator(LOCALHOST, STORAGE_PORT)
            Log.e("MA", "Successfully initialized....")
        }
    }

    object AuthState {
        val userState = MutableStateFlow<FirebaseUser?>(null)
    }

    private companion object {
        const val AUTH_PORT = 9099
        const val FIRESTORE_PORT = 8080
        const val STORAGE_PORT = 9199
        const val LOCALHOST = "10.0.2.2"
    }
}