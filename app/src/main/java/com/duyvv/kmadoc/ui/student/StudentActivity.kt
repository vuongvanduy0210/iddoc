package com.duyvv.kmadoc.ui.student

import android.os.Bundle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.duyvv.kmadoc.R
import com.duyvv.kmadoc.base.BaseActivity
import com.duyvv.kmadoc.databinding.ActivityStudentBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StudentActivity : BaseActivity<ActivityStudentBinding>() {

    private lateinit var navController: NavController

    override fun createBinding(): ActivityStudentBinding {
        return ActivityStudentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}