package com.wayne.ui_common.base.dialog

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.wayne.ui_common.R

/** 下至上動畫的基礎 DialogFragment */
abstract class BaseAnimationDialogFragment <VB : ViewBinding> : BaseDialogFragment<VB>() {

    override fun onStart() {
        super.onStart()

        dialog?.window?.let { window ->
            // 設置寬高
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

            // 設置位置在底部
            val layoutParams = window.attributes
            layoutParams.gravity = Gravity.BOTTOM
            window.attributes = layoutParams

            // 設定圓角
            val cornerRadius = resources.getDimension(R.dimen.dialog_corner_radius)
            val shapeDrawable = GradientDrawable().apply {
                cornerRadii = floatArrayOf(
                    cornerRadius, cornerRadius, // Top left and top right corners
                    cornerRadius, cornerRadius,
                    0f, 0f, // Bottom left and bottom right corners
                    0f, 0f
                )
                setColor(Color.WHITE)
            }
            window.setBackgroundDrawable(shapeDrawable)

            // 設置邊距
            val padding = resources.getDimensionPixelSize(R.dimen.dialog_padding)
            window.decorView.setPadding(padding, padding, padding, padding)

            // 設定動畫
            window.setWindowAnimations(R.style.DialogAnimationButtonToTop)
        }
    }
}