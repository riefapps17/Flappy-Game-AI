package com.example.ui.theme

import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import com.example.ui.GameCanvas
import com.example.ui.MainActivity

// ⚠️ Tambahkan theme fullscreen & orientasi landscape default
@DrawableRes
fun AppCompatDelegate.setLandScapeFullscreen() {
    // Force landscape di sini jika perlu secara program (meski manifest sudah set)
    configuration?.let {
        if (it.orientation != Configuration.ORIENTATION_LANDSCAPE) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        }
    }
}