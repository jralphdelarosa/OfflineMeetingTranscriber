package com.example.meetingtranscriberoffline.data.util

import android.content.Context
import java.io.File
import java.io.FileOutputStream

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
fun copyAssetFolder(context: Context, src: String, dst: String) {
    val assetManager = context.assets
    val files = assetManager.list(src) ?: return

    val dir = File(dst)
    if (!dir.exists()) dir.mkdirs()

    for (file in files) {
        val srcPath = "$src/$file"
        val dstPath = "$dst/$file"

        val subFiles = assetManager.list(srcPath)
        if (subFiles?.isNotEmpty() == true) {
            copyAssetFolder(context, srcPath, dstPath)
        } else {
            assetManager.open(srcPath).use { input ->
                FileOutputStream(dstPath).use { output ->
                    input.copyTo(output)
                }
            }
        }
    }
}