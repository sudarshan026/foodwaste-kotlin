package com.sudarshan.foodwasteapp.ui.recipes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.data.model.RecipeMatch
import com.sudarshan.foodwasteapp.databinding.ItemRecipeBinding

class RecipeAdapter(
    private val onClick: (RecipeMatch) -> Unit
) : ListAdapter<RecipeMatch, RecipeAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RecipeMatch) {
            binding.recipeName.text = item.recipe.name
            binding.cookingTime.text = "${item.recipe.cookingTime} min"
            binding.servings.text = "${item.recipe.servings} servings"
            binding.difficulty.text = item.recipe.difficulty

            if (item.recipe.image.isNotEmpty()) {
                Glide.with(binding.recipeImage).load(item.recipe.image)
                    .centerCrop().into(binding.recipeImage)
            }

            binding.matchBar.progress = item.matchPercentage
            binding.matchText.text = "${item.matchPercentage}% match"

            val matchColor = when {
                item.matchPercentage >= 80 -> R.color.safe
                item.matchPercentage >= 50 -> R.color.warning
                else -> R.color.danger
            }
            binding.matchText.setTextColor(ContextCompat.getColor(binding.root.context, matchColor))

            val summary = StringBuilder("✅ ${item.matchedCount} of ${item.totalIngredients} ingredients available")
            if (item.missingIngredients.isNotEmpty()) {
                summary.append(" • Missing: ${item.missingIngredients.joinToString(", ") { it.name }}")
            }
            binding.ingredientsSummary.text = summary

            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemRecipeBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<RecipeMatch>() {
        override fun areItemsTheSame(a: RecipeMatch, b: RecipeMatch) = a.recipe.id == b.recipe.id
        override fun areContentsTheSame(a: RecipeMatch, b: RecipeMatch) = a == b
    }
}
