package com.wayne.ui_common.snack

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.snackbar.Snackbar
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.databinding.SnackBarStyleBinding

fun Context.showCustomSnackBar(textContent: TextContent, container: View?) {
    container?.let {
        val binding: SnackBarStyleBinding = SnackBarStyleBinding.inflate(LayoutInflater.from(this))
        val snackBar = Snackbar.make(container, "", Snackbar.LENGTH_LONG)
        snackBar.apply {
            val view = view as ViewGroup
            view.setBackgroundColor(Color.TRANSPARENT)
            view.setPadding(0,0,0,0)
            view.addView(binding.root)
            when(textContent) {
                is TextContent.Res -> binding.toastText.setText(textContent.resId)
                is TextContent.Str -> binding.toastText.text = textContent.text
            }
            show()
        }
    }
}