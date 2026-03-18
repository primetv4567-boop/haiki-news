package com.tv.haiti.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.app.UiModeManager
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentActivity
import com.tv.haiti.R
import com.tv.haiti.utils.Utils
import com.tv.haiti.utils.isTvDevice
import dagger.hilt.android.AndroidEntryPoint

@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : FragmentActivity(){
    /***/
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        bindObservers()
        val isTvDevice = isTvDevice()
        if (!isTvDevice) {
            Toast.makeText(this, "This app is only supported on TV.", Toast.LENGTH_LONG).show()
            finishAffinity()
            return
        } else {
            viewModel.getMainData()
        }
    }

    private fun bindObservers() {
        viewModel.mainDataLiveData.observe(this){
            Handler(Looper.getMainLooper()).postDelayed({
                Utils.jsonData = it
                MainActivity.launchActivity(this)
                finish()
            }, 1000)
        }

        viewModel.onError.observe(this){
            Utils.showAlertDialog(
                context = this,
                useTheme = false,
                title = "Error",
                message = "There is some error, please try again",
                positiveButton = "Retry",
                negativeButton = "Close",
                isCancelable = false,
                onPositiveButton = {
                    it?.dismiss()
                    viewModel.getMainData()
                },
                onNegativeButton = {
                    it?.dismiss()
                    finishAffinity()
                }
            )
        }
    }

    companion object {
        fun launchActivity(activity: Activity) {
            val intent = Intent(activity, SplashActivity::class.java)
            ActivityCompat.startActivity(activity, intent, null)
        }
    }
}