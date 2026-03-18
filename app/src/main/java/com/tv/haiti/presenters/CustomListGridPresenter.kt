package com.tv.haiti.presenters

import android.view.ViewGroup
import androidx.leanback.widget.BaseGridView
import androidx.leanback.widget.VerticalGridPresenter
import androidx.leanback.widget.VerticalGridView

class CustomListGridPresenter(
    focusZoomFactor: Int,
    useFocusDimmer: Boolean,
    private val left: Int,
    private val top: Int,
    private val right: Int,
    private val bottom: Int,
    private val isNeedToAddVerticalSpace: Boolean = false,
    private var isCenterAlignment: Boolean = false
) :
    VerticalGridPresenter(focusZoomFactor, useFocusDimmer) {

    private var gridView: VerticalGridView? = null

    override fun initializeGridViewHolder(vh: ViewHolder) {

        super.initializeGridViewHolder(vh)

        gridView = vh.gridView

        val top = top //this is the new value for top padding
        val bottom = bottom
        val right = right
        val left = left
        gridView?.setPadding(left, top, right, bottom)
        gridView?.verticalSpacing = 0
        if (!isCenterAlignment) {
            val params = gridView?.layoutParams
            params?.width = ViewGroup.LayoutParams.MATCH_PARENT
            gridView?.layoutParams = params
        }
    }

}