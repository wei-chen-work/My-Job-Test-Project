package com.wayne.ui_common.base.dialog

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding
import com.wayne.ui_common.R

/** 基礎白底框 DialogFragment **/
abstract class BaseMiddleDialogFragment<VB : ViewBinding> : BaseDialogFragment<VB>() {

    override fun onStart() {
        super.onStart()

        dialog?.window?.let { window ->
            val width = (resources.displayMetrics.widthPixels * 0.9).toInt() // 90% 屏幕寬度
            // 高度設置為 WRAP_CONTENT，讓內容決定高度
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        // 設置圓角
        val radius =  resources.getDimension(R.dimen.dialog_corner_radius)
        val shapeDrawable = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.WHITE)
        }
        dialog?.window?.setBackgroundDrawable(shapeDrawable)

        // 設置邊距
        val padding = resources.getDimensionPixelSize(R.dimen.dialog_padding)
        dialog?.window?.decorView?.setPadding(padding, padding, padding, padding)
    }

}