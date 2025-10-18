package com.versi05.japripay.components

import android.app.Activity
import android.content.Context
import android.graphics.drawable.Drawable
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.signature.ObjectKey
import jp.wasabeef.glide.transformations.RoundedCornersTransformation
import java.io.File

object ImagesUtils {

    val requestOptionsTopOnly = RequestOptions.bitmapTransform(
        MultiTransformation(
            CenterCrop(),
            RoundedCornersTransformation(
                35, 0, RoundedCornersTransformation.CornerType.TOP
            )
        )
    )

    val requestOptionsCircle = RequestOptions.bitmapTransform(
        MultiTransformation(
            CenterCrop(),
            RoundedCornersTransformation(
                30, 0, RoundedCornersTransformation.CornerType.ALL
            )
        )
    )

    fun Context.loadImage(
        imageUrl: String,
        imageView: ImageView,
        isCircleTop: Boolean = false,
        isCircle: Boolean = false
    ) {
        if (this is Activity && (isDestroyed || isFinishing)) return
        if (imageUrl == "null" || imageUrl.isBlank()) return

        imageView.setImageDrawable(null)

        val requestOptions = when {
            isCircleTop -> requestOptionsTopOnly
            isCircle -> requestOptionsCircle
            else -> RequestOptions()
        }

        Glide.with(this)
            .load(imageUrl)
            .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
            .signature(ObjectKey(imageUrl.hashCode()))
            .apply(requestOptions)
            .into(imageView)
    }
}
