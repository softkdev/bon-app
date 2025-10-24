package com.example.chikoorder

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.chikoorder.databinding.ActivityMainBinding
import com.example.chikoorder.ui.neworder.NewOrderFragment
import com.example.chikoorder.ui.orders.OrdersFragment
import com.example.chikoorder.ui.settings.SettingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.container, NewOrderFragment())
                .commit()
        }

        binding.bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_new_order -> showFragment(0)
                R.id.nav_orders -> showFragment(1)
                R.id.nav_settings -> showFragment(2)
            }
            true
        }
    }

    fun showFragment(index: Int) {
        val fragment = when(index) {
            0 -> NewOrderFragment()
            1 -> OrdersFragment()
            else -> SettingsFragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment)
            .commit()
    }
}