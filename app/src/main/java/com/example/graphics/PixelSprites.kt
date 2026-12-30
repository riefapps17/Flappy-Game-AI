package com.example.graphics

import android.graphics.*
import android.view.View

// ⚠️ Pastikan bitmap tidak ter-load berulang kali tanpa dibebaskan.
// Gunakan caching yang cerdas (LruCache) untuk sprite yang sering digunakan.

object PixelSprites {
    private val spriteCache = LruCache<String, Bitmap>(100) // max 100 sprite unik

    fun getSprite(resId: Int): Bitmap {
        val key = resId.toString()
        return spriteCache.get(key) ?: run {
            val bitmap = BitmapFactory.decodeResource(resources, resId)
            spriteCache.put(key, bitmap)
            bitmap
        }
    }

    fun recycleAll() {
        spriteCache.evictAll()
    }
}