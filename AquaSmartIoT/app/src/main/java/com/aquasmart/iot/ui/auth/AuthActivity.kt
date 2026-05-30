package com.aquasmart.iot.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.aquasmart.iot.databinding.ActivityAuthBinding

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
