package com.wayne.ui_common.dialog

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.wayne.ui_common.R
import com.wayne.ui_common.base.dialog.BaseDialogFragment
import com.wayne.ui_common.databinding.DialogProgressStyleBinding
import androidx.core.graphics.drawable.toDrawable

/** Loading DialogFragment **/
class ProgressDialogFragment : BaseDialogFragment<DialogProgressStyleBinding>() {

    private var message: String? = null

    companion object {
        const val ARG_MESSAGE = "message"
        fun newInstance(message: String): ProgressDialogFragment {
            val fragment = ProgressDialogFragment()
            val args = Bundle().apply {
                putString(ARG_MESSAGE, message)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { args ->
            message = args.getString(ARG_MESSAGE)
        }
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): DialogProgressStyleBinding {
        return DialogProgressStyleBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable = false

        Glide.with(this)
            .asGif()
            .load(R.drawable.loading_gif)
            .into(binding.loadingImg)

        binding.loadingMessage.text = message
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        return dialog
    }

    fun updateMessage(newMessage: String) {
        message = newMessage
        // 確保 UI 更新在 Main Thread 上
        binding.loadingMessage.post {
            binding.loadingMessage.text = newMessage
        }
    }

    fun dismissProgressDialog() {
        dismiss()
    }
}