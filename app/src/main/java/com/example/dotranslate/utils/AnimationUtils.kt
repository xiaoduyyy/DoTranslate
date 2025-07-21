package com.example.dotranslate.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.dotranslate.R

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

    fun toggleCollectAnimation(
        imageView: ImageView,
        textView: TextView,
        isCollected: Boolean,
        moveDistance: Float = 100f,
        duration: Long = 300L,
        onStateChanged: (newState: Boolean) -> Unit
    ) {
        if (isCollected) {
            val move = ObjectAnimator.ofFloat(imageView, "translationX", 0f, -moveDistance)
            val fadeOutHeart = ObjectAnimator.ofFloat(imageView, "alpha", 1f, 0f)
            val fadeOutText = ObjectAnimator.ofFloat(textView, "alpha", 1f, 0f)

            AnimatorSet().apply {
                playTogether(move, fadeOutHeart, fadeOutText)
                this.duration = duration
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        imageView.setImageDrawable(
                            ContextCompat.getDrawable(
                                imageView.context,
                                R.drawable.ic_heart
                            )
                        )
                        imageView.alpha = 0f
                        imageView.translationX = 0f
                        textView.visibility = View.VISIBLE
                        textView.alpha = 1f

                        ObjectAnimator.ofFloat(imageView, "alpha", 0f, 1f).apply {
                            this.duration = 150
                            start()
                        }

                        onStateChanged(false)
                    }
                })
                start()
            }

        } else {
            val move = ObjectAnimator.ofFloat(imageView, "translationX", 0f, moveDistance)
            val fadeOutHeart = ObjectAnimator.ofFloat(imageView, "alpha", 1f, 0f)

            AnimatorSet().apply {
                playTogether(move, fadeOutHeart)
                this.duration = duration
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        imageView.setImageDrawable(
                            ContextCompat.getDrawable(
                                imageView.context,
                                R.drawable.ic_heart_collect
                            )
                        )
                        imageView.alpha = 0f
                        imageView.translationX = 0f
                        textView.visibility = View.GONE

                        ObjectAnimator.ofFloat(imageView, "alpha", 0f, 1f).apply {
                            this.duration = 150
                            start()
                        }

                        onStateChanged(true)
                    }
                })
                start()
            }
        }
    }

    fun fadeOut(view: View, duration: Long = 400L, onEnd: (() -> Unit)? = null) {
        view.animate()
            .alpha(0f)
            .setDuration(duration)
            .withEndAction {
                view.visibility = View.INVISIBLE
                onEnd?.invoke()
            }
            .start()
    }

    fun fadeIn(view: View, duration: Long = 400L, onEnd: (() -> Unit)? = null) {
        view.apply {
            alpha = 0f
            visibility = View.VISIBLE
            animate()
                .alpha(1f)
                .setDuration(duration)
                .withEndAction {
                    onEnd?.invoke()
                }
                .start()
        }
    }

    //垂直翻转
    fun flipMaterialCard(front: View, back: View, card: ViewGroup) {
        val scale = card.context.resources.displayMetrics.density
        card.cameraDistance = 8000 * scale

        val flipOut = ObjectAnimator.ofFloat(card, "rotationY", 0f, 90f)
        val flipIn = ObjectAnimator.ofFloat(card, "rotationY", -90f, 0f)
        flipOut.duration = 300
        flipIn.duration = 300

        flipOut.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                front.visibility = View.GONE
                back.visibility = View.VISIBLE
                flipIn.start()
            }
        })

        flipOut.start()
    }
}