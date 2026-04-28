package com.sudarshan.foodwasteapp.ui.inventory

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.data.model.ExpiryStatus
import com.sudarshan.foodwasteapp.data.model.FoodItem
import com.sudarshan.foodwasteapp.data.repository.InventoryRepository
import com.sudarshan.foodwasteapp.databinding.ItemFoodBinding

class FoodItemAdapter(
    private val onItemClick: (FoodItem) -> Unit,
    private val onDeleteClick: (FoodItem) -> Unit
) : ListAdapter<FoodItem, FoodItemAdapter.ViewHolder>(DiffCallback()) {

    private val inventoryRepo = InventoryRepository()

    inner class ViewHolder(val binding: ItemFoodBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: FoodItem) {
            binding.itemName.text = item.name
            binding.itemQuantity.text = "${item.quantity} ${item.unit}"
            binding.itemCategory.text = item.category

            val status = inventoryRepo.getExpiryStatus(item.expiryDate)
            val days = inventoryRepo.getDaysUntilExpiry(item.expiryDate)

            val (statusText, statusColor) = when (status) {
                ExpiryStatus.EXPIRED -> "Expired" to R.color.danger
                ExpiryStatus.TODAY -> "Today" to R.color.danger
                ExpiryStatus.SOON -> "${days}d left" to R.color.warning
                ExpiryStatus.SAFE -> "${days}d left" to R.color.safe
            }

            binding.expiryBadge.text = statusText
            binding.expiryBadge.setTextColor(ContextCompat.getColor(binding.root.context, statusColor))
            binding.expiryBadge.setBackgroundColor(ContextCompat.getColor(binding.root.context,
                when (status) {
                    ExpiryStatus.EXPIRED, ExpiryStatus.TODAY -> R.color.danger_light
                    ExpiryStatus.SOON -> R.color.warning_light
                    ExpiryStatus.SAFE -> R.color.safe_light
                }
            ))

            binding.root.setOnClickListener { onItemClick(item) }
            binding.deleteButton.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<FoodItem>() {
        override fun areItemsTheSame(oldItem: FoodItem, newItem: FoodItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: FoodItem, newItem: FoodItem) = oldItem == newItem
    }
}
