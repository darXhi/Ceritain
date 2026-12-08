package com.ceritain.app.presentation.profile

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import com.ceritain.app.R
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.RelativeCornerSize
import java.io.File

/** Local UI photo, kept separate from the user repository. */
object ProfilePhoto {
    private const val FILE_NAME = "profile_photo_local"

    fun save(context: Context, uri: Uri): Boolean = runCatching {
        val target = File(context.filesDir, FILE_NAME)
        val temp = File(context.filesDir, "$FILE_NAME.tmp")
        context.contentResolver.openInputStream(uri)?.use { input ->
            temp.outputStream().use { output -> input.copyTo(output) }
        } ?: return false
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
        true
    }.getOrDefault(false)

    fun show(view: ImageView, preview: Uri? = null) {
        view.scaleType = ImageView.ScaleType.CENTER_CROP
        if (view is ShapeableImageView) {
            view.shapeAppearanceModel = view.shapeAppearanceModel.toBuilder()
                .setAllCornerSizes(RelativeCornerSize(0.5f)).build()
        }
        val saved = File(view.context.filesDir, FILE_NAME).takeIf { it.isFile }
        val bitmap = runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (preview != null) {
                view.context.contentResolver.openInputStream(preview)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            } else if (saved != null) BitmapFactory.decodeFile(saved.absolutePath, bounds)
            val sample = BitmapFactory.Options().apply {
                inSampleSize = 1
                while (bounds.outWidth / inSampleSize > 512 || bounds.outHeight / inSampleSize > 512) {
                    inSampleSize *= 2
                }
            }
            if (preview != null) view.context.contentResolver.openInputStream(preview)?.use {
                BitmapFactory.decodeStream(it, null, sample)
            } else saved?.let { BitmapFactory.decodeFile(it.absolutePath, sample) }
        }.getOrNull()
        if (bitmap != null) view.setImageBitmap(bitmap) else view.setImageResource(R.drawable.profile_photo)
    }
}
