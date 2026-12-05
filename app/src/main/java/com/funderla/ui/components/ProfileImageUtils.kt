package com.funderla.ui.components

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ProfileImageUtils {
    fun copyProfileImageToInternalStorage(
        context: Context,
        sourceUri: Uri,
        oldPath: String?
    ): String? {
        return runCatching {
            deleteStoredProfileImage(oldPath)
            val outFile = File(context.filesDir, "funderla_avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else null
        }.getOrNull()
    }

    fun deleteStoredProfileImage(path: String?) {
        if (!path.isNullOrBlank()) {
            runCatching { File(path).delete() }
        }
    }
}
