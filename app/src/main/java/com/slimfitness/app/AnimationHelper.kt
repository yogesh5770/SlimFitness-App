package com.slimfitness.app

import android.view.View
import android.view.animation.AlphaAnimation
import android.view.animation.TranslateAnimation

object AnimationHelper {

    fun fadeIn(view: View, duration: Long = 500) {
        view.visibility = View.VISIBLE
        val anim = AlphaAnimation(0f, 1f)
        anim.duration = duration
        view.startAnimation(anim)
    }

    fun slideUp(view: View, duration: Long = 500) {
        view.visibility = View.VISIBLE
        val anim = TranslateAnimation(
            TranslateAnimation.RELATIVE_TO_SELF, 0f,
            TranslateAnimation.RELATIVE_TO_SELF, 0f,
            TranslateAnimation.RELATIVE_TO_SELF, 1f,
            TranslateAnimation.RELATIVE_TO_SELF, 0f
        )
        anim.duration = duration
        view.startAnimation(anim)
    }
}
