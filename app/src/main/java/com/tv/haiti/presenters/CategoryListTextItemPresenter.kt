package com.tv.haiti.presenters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.leanback.widget.Presenter
import com.tv.haiti.R
import com.tv.haiti.databinding.CardCategoryItemBinding
import com.tv.haiti.utils.BindingAdapters
import com.tv.network.models.Item
import timber.log.Timber

class CategoryListTextItemPresenter : Presenter() {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val binding = CardCategoryItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CardViewHolder(binding)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder?, item: Any?) {
        val cardViewHolder = viewHolder as CardViewHolder
        if (item is Item) {
            cardViewHolder.bindPromotions(item)
        }
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder?) {}

    class CardViewHolder(private val binding: CardCategoryItemBinding) :
        ViewHolder(binding.root) {

        fun bindPromotions(item: Item) {
            binding.category = item
            binding.categoryName.text = item.title
            BindingAdapters.setImageUrl(binding.categoryIcon, item.image)
            binding.categoryIcon.isSelected = item.isSelected
            binding.mainLayout.isSelected = item.isSelected

            binding.root.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus){
                    binding.mainLayout.setBackgroundColor(ContextCompat.getColor(v.context, R.color.blackWithOpacity))
                } else {
                    binding.mainLayout.setBackgroundColor(ContextCompat.getColor(v.context, R.color.transparent))
                }
            }
        }

    }
}