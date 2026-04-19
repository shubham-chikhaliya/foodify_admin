package com.llabs.foodify_admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.llabs.foodify_admin.databinding.ItemMenuFoodBinding

class MenuAdapter(
    private var menuItems: List<MenuFood>,
    private val onDeleteClick: (MenuFood) -> Unit
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    class MenuViewHolder(val binding: ItemMenuFoodBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = ItemMenuFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        val item = menuItems[position]
        holder.binding.apply {
            tvDishName.text = item.name
            tvCategory.text = item.category
            tvPrice.text = item.price?.let { if (it.startsWith("₹")) it else "₹$it" } ?: "₹0"
            
            if (!item.imageUrl.isNullOrEmpty()) {
                tvInitial.visibility = View.GONE
                ivFoodImage.visibility = View.VISIBLE
                Glide.with(root.context)
                    .load(item.imageUrl)
                    .placeholder(R.color.placeholder_bg)
                    .into(ivFoodImage)
            } else {
                tvInitial.visibility = View.VISIBLE
                ivFoodImage.visibility = View.GONE
                tvInitial.text = item.name?.firstOrNull()?.uppercase() ?: "?"
            }

            ivDelete.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }

    override fun getItemCount(): Int = menuItems.size

    fun updateList(newList: List<MenuFood>) {
        menuItems = newList
        notifyDataSetChanged()
    }
}
