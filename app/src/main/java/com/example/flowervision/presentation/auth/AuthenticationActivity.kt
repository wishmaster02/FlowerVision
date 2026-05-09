package com.example.flowervision.presentation.auth

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.flowervision.BuildConfig
import com.example.flowervision.R
import com.example.flowervision.databinding.ActivityAuthenticationBinding
import com.example.flowervision.presentation.MainActivity
import com.example.flowervision.presentation.PrivacyActivity
import com.google.android.gms.common.SignInButton
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AuthenticationActivity : AppCompatActivity() {

    private val viewModel: AuthenticationViewModel by viewModels()
    private var _binding: ActivityAuthenticationBinding? = null
    val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityAuthenticationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.signInWithGoogleButton.setSize(SignInButton.SIZE_WIDE)
        binding.signInWithGoogleButton.setColorScheme(SignInButton.COLOR_DARK)

        binding.signInWithGoogleButton.setOnClickListener {
            lifecycleScope.launch {
                launchCredentialManagerDialog(this@AuthenticationActivity) { credential ->
                    viewModel.signInWithGoogle(credential)
                }
            }
        }

        binding.incognitoButton.setOnClickListener {
            binding.incognitoButton.isEnabled = false
            viewModel.signInAnonymous { error ->
                Toast.makeText(this, R.string.default_error, Toast.LENGTH_LONG).show()
                binding.incognitoButton.isEnabled = true
            }
        }

        binding.privacyButton.setOnClickListener {
            val intent = Intent(this, PrivacyActivity::class.java)
            startActivity(intent)
        }

        lifecycleScope.launch {
            viewModel.authState.collect { user ->
                if (user != null) startMainActivity()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private suspend fun launchCredentialManagerDialog(context: Context, onRequestResult: (Credential) -> Unit) {
        try {
            val signInWithGoogleOption = GetSignInWithGoogleOption
                .Builder(serverClientId = BuildConfig.WEB_CLIENT_ID)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val manager = CredentialManager.create(context)
            val result = manager.getCredential(
                request = request,
                context = context
            )
            onRequestResult(result.credential)

        } catch (ex: NoCredentialException) {
            Log.d(TAG, ex.message.orEmpty())
        } catch (ex: GetCredentialException) {
            Log.d(TAG, ex.message.orEmpty())
        }
    }

    private fun startMainActivity() {
        val intent = Intent(this@AuthenticationActivity, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    companion object {
        private const val TAG = "AuthenticationActivity"
    }
}