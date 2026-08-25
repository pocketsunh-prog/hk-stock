package com.hkstock.app.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.hkstock.app.auth.FingerprintHelper
import com.hkstock.app.databinding.ActivityLoginBinding
import com.hkstock.app.ui.main.MainActivity
import com.hkstock.app.ui.register.RegisterActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var fingerprintHelper: FingerprintHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if already logged in
        if (viewModel.isLoggedIn()) {
            navigateToMain()
            return
        }

        setupFingerprint()
        setupObservers()
        setupListeners()
    }

    private fun setupFingerprint() {
        fingerprintHelper = FingerprintHelper(
            context = this,
            onSuccess = { navigateToMain() },
            onError = { },
            onFailed = { }
        )

        if (fingerprintHelper.canAuthenticate()) {
            binding.btnFingerprint.visibility = View.VISIBLE
        }
    }

    private fun setupObservers() {
        viewModel.loginResult.observe(this) { result ->
            result.onSuccess {
                navigateToMain()
            }
            result.onFailure { error ->
                binding.tvError.text = error.message
                binding.tvError.visibility = View.VISIBLE
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.btnLogin.isEnabled = !isLoading
            binding.btnFingerprint.isEnabled = !isLoading
        }
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            binding.tvError.visibility = View.GONE
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            viewModel.login(email, password)
        }

        binding.btnFingerprint.setOnClickListener {
            fingerprintHelper.authenticate(this)
        }

        binding.tvGotoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
