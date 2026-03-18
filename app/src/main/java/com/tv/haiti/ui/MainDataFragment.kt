package com.tv.haiti.ui

import android.os.Bundle
import androidx.leanback.app.VerticalGridSupportFragment
import androidx.leanback.widget.ArrayObjectAdapter
import androidx.leanback.widget.FocusHighlight
import androidx.leanback.widget.OnItemViewClickedListener
import androidx.leanback.widget.OnItemViewSelectedListener
import androidx.leanback.widget.Presenter
import androidx.leanback.widget.Row
import androidx.leanback.widget.RowPresenter
import com.tv.haiti.presenters.CategoryListTextItemPresenter
import com.tv.haiti.presenters.CustomListGridPresenter
import com.tv.network.models.Item
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import kotlin.properties.Delegates

@AndroidEntryPoint
class MainDataFragment: VerticalGridSupportFragment, OnItemViewSelectedListener,
    OnItemViewClickedListener {

    private var onItemSelect: ((selectedItem: Item, selectedIndex: Int, totalCount: Int) -> Unit)? = null
    private var onItemClick: ((selectedItem: Item, selectedIndex: Int, totalCount: Int) -> Unit)? = null

    constructor(): super()

    constructor(
        onItemSelect: (selectedItem: Item, selectedIndex: Int, totalCount: Int) -> Unit,
        onItemClick: (selectedItem: Item, selectedIndex: Int, totalCount: Int) -> Unit
    ): super(){
        this.onItemSelect = onItemSelect
        this.onItemClick = onItemClick
    }


    private lateinit var mAdapter: ArrayObjectAdapter

    private val ZOOM_FACTOR: Int = FocusHighlight.ZOOM_FACTOR_NONE
    private val COLUMNS: Int = 1

    var listItems: List<Item> by Delegates.observable(emptyList()) { _, _, newValue ->
        loadAllResult(newValue)
    }

    private fun loadAllResult(newValue: List<Item>) {
        mAdapter.clear()
        mAdapter.addAll(0,newValue)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupAdapter()
    }

    private fun setupAdapter() {
        val videoGridPresenter = CustomListGridPresenter(FocusHighlight.ZOOM_FACTOR_NONE, false, 0, 0, 0, 0, true)
        videoGridPresenter.numberOfColumns = COLUMNS

        videoGridPresenter.shadowEnabled = false

        setOnItemViewSelectedListener(this)
        onItemViewClickedListener = this
        gridPresenter = videoGridPresenter

        val sideInfoCardPresenter = CategoryListTextItemPresenter()
        mAdapter = ArrayObjectAdapter(sideInfoCardPresenter)
        adapter = mAdapter
    }

    override fun onItemSelected(
        itemViewHolder: Presenter.ViewHolder?,
        item: Any?,
        rowViewHolder: RowPresenter.ViewHolder?,
        row: Row?
    ) {
        val pos = mAdapter.indexOf(item)
        if (item is Item){
            onItemSelect?.invoke(item, pos, mAdapter.size())
        }
    }

    override fun onItemClicked(
        itemViewHolder: Presenter.ViewHolder?,
        item: Any?,
        rowViewHolder: RowPresenter.ViewHolder?,
        row: Row?
    ) {
        if (item is Item) {
            val selectedIndex = mAdapter.indexOf(item)
            listItems.map { it.isSelected = false }
            listItems[selectedIndex].isSelected = true

            onItemClick?.invoke(item, selectedIndex, mAdapter.size())
            mAdapter.notifyItemRangeChanged(0, mAdapter.size())
        }
    }

    fun clearAllSelection() {
        listItems.map { it.isSelected = false }
        mAdapter.notifyItemRangeChanged(0, mAdapter.size())
    }

    fun selectPosition(position: Int) {
        setSelectedPosition(position)
    }
}