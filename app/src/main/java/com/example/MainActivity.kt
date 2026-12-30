package com.example.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ui.GameCanvas
import com.example.ui.theme.setLandScapeFullscreen

// ⚠️ Hapus atau komentari setRequestedOrientation PORTRAIT jika ada
// Jika kode sebelumnya pakai portrait, ganti jadi landscape atau hapus baris tersebut

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set theme fullscreen sebelum setContentView
        // (sudah ditangani di manifest + Theme.kt, tapi opsional untuk ekstra)
        // setLandScapeFullscreen()

        setContentView(GameCanvas(this)) // pastikan GameCanvas layout_width/height match_parent
    }
}