package com.example.dotranslate.utils

import android.view.View
import android.view.animation.DecelerateInterpolator

object AnimationUtils {
    fun applyPopupEnterAnimation(view: View, duration: Long = 200) {
        view.scaleX = 0.8f
        view.scaleY = 0.8f
        view.alpha = 0f
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(duration)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }
}