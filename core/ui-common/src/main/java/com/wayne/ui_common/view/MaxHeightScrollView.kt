package com.wayne.ui_common.view

import android.content.Context
import android.util.AttributeSet
import androidx.core.widget.NestedScrollView

/** 自訂義 ScrollView
 *  配適高度用 **/
class MaxHeightScrollView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : NestedScrollView(context, attrs, defStyleAttr) {

    var maxHeight: Int = Int.MAX_VALUE // 默認不限制高度

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val expandedHeightMeasureSpec = MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST)
        super.onMeasure(widthMeasureSpec, expandedHeightMeasureSpec)
    }

}