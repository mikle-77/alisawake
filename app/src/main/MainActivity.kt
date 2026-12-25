package com.example.alisawake

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Экран не засыпает, пока окно приложения открыто.
        //    Это ключевой трюк: система считает приложение "на экране"
        //    и разрешает микрофон фоновому сервису.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // 2. Яркость в минимум (нужно право WRITE_SETTINGS).
        if (Settings.System.canWrite(this)) {
            dimScreen()
        } else {
            startActivity(Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName")
            ))
        }

        // 3. Просим разрешение на микрофон, потом стартуем сервис.
        requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 1)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        if (grantResults.isNotEmpty() && grantResults[0] == 0) {
            startForegroundService(Intent(this, WakeListenerService::class.java))
        }
    }

    private fun dimScreen() {
        Settings.System.putInt(
            contentResolver,
            Settings.System.SCREEN_BRIGHTNESS_MODE,
            Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
        )
        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, 1)
    }

    // Кнопка "вернуть яркость" из интерфейса
    fun restoreBrightness(v: android.view.View) {
        Settings.System.putInt(
            contentResolver,
            Settings.System.SCREEN_BRIGHTNESS,
            (255 * 0.5f).toInt()
        )
    }
}
