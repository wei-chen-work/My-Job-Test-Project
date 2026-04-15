package com.wayne.ui_common.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.wayne.common.utils.DataUtils
import com.wayne.ui_common.base.dialog.BaseMiddleDialogFragment
import com.wayne.ui_common.model.DialogData
import com.wayne.ui_common.model.DialogType
import com.wayne.ui_common.model.TextContent
import com.wayne.ui_common.databinding.DialogAlertStyleBinding

/** 使用 Listener 方式會因為翻轉螢幕時生命週期重置，導致 Lambda 內容物消失*/
class AlertDialogFragment: BaseMiddleDialogFragment<DialogAlertStyleBinding>() {

    private var dialogData: DialogData? = null
    private var sourceKey: String = ""


    companion object {
        const val ARG_DIALOG_DATA = "dialogData"
        private const val ARG_SOURCE_KEY = "sourceKey"

        const val RESULT_KEY = "alert_dialog_result"
        const val RESULT_ACTION = "result_action"
        const val RESULT_SOURCE_KEY = "result_source_key"

        const val ACTION_LEFT = "action_left"
        const val ACTION_RIGHT = "action_right"

        fun newInstance(
            dialogData: DialogData,
            sourceKey: String
        ): AlertDialogFragment {
            val fragment = AlertDialogFragment()
            val args = Bundle().apply {
                putParcelable(ARG_DIALOG_DATA, dialogData)
                putString(ARG_SOURCE_KEY, sourceKey)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let { args ->
            dialogData = DataUtils.getParcelable(args, ARG_DIALOG_DATA, DialogData::class.java)
            sourceKey = args.getString(ARG_SOURCE_KEY).orEmpty()
        }
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): DialogAlertStyleBinding {
        return DialogAlertStyleBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.scrollView.maxHeight = (resources.displayMetrics.heightPixels * 0.6).toInt()

        dialogData?.let { data->
            isCancelable = data.isCancelable
            setTextContent(binding.dialogTitle, data.title)
            setTextContent(binding.dialogMessage, data.message)
            setTextContent(binding.dialogLeftBtn, data.leftBtnText)
            setTextContent(binding.dialogRightBtn, data.rightBtnText)

            when(data.type){
                DialogType.SINGLE -> {
                    binding.dialogRightBtnLayout.visibility = View.VISIBLE
                }
                DialogType.DOUBLE -> {
                    binding.dialogLeftBtnLayout.visibility = View.VISIBLE
                    binding.dialogRightBtnLayout.visibility = View.VISIBLE
                }
            }

            binding.dialogLeftBtn.setTextColor(ContextCompat.getColor(requireContext(), data.leftBtnTextColor))
            binding.dialogRightBtn.setTextColor(ContextCompat.getColor(requireContext(), data.rightBtnTextColor))
        }

        binding.dialogLeftBtnLayout.setOnClickListener {
            dispatchResult(ACTION_LEFT)
        }
        binding.dialogRightBtnLayout.setOnClickListener {
            dispatchResult(ACTION_RIGHT)
        }
    }

    private fun dispatchResult(action: String) {
        parentFragmentManager.setFragmentResult(
            RESULT_KEY,
            Bundle().apply {
                putString(RESULT_ACTION, action)
                putString(RESULT_SOURCE_KEY, sourceKey)
            }
        )
        dismiss()
    }

    private fun setTextContent(textView: TextView, textContent: TextContent) {
        when(textContent) {
            is TextContent.Res -> textView.setText(textContent.resId)
            is TextContent.Str -> textView.text = textContent.text
        }
    }
}