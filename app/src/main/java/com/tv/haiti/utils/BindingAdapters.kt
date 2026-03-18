package com.tv.haiti.utils

import android.widget.ImageView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.tv.haiti.R

object BindingAdapters {
    @BindingAdapter("setImageUrl")
    @JvmStatic
    fun setImageUrl(
        imageView: ImageView,
        imageUrl: String?
    ) {
        Glide.with(imageView.context)
            .load(imageUrl)
            .placeholder(R.color.darkGray)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(imageView)
    }
}