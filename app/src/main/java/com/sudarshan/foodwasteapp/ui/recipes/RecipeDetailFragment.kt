package com.sudarshan.foodwasteapp.ui.recipes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.bumptech.glide.Glide
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.databinding.FragmentRecipeDetailBinding

class RecipeDetailFragment : Fragment() {

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RecipeViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recipeId = arguments?.getString("recipeId") ?: return

        viewModel.recipeDetail.observe(viewLifecycleOwner) { recipe ->
            recipe ?: return@observe
            binding.recipeName.text = recipe.name
            binding.cookingTime.text = "⏱ ${recipe.cookingTime} min"
            binding.servings.text = "👥 ${recipe.servings} servings"
            binding.difficulty.text = "📊 ${recipe.difficulty}"

            if (recipe.image.isNotEmpty()) {
                Glide.with(this).load(recipe.image).centerCrop().into(binding.recipeImage)
            }

            // Ingredients
            binding.ingredientsContainer.removeAllViews()
            recipe.ingredients.forEach { ing ->
                val tv = TextView(requireContext()).apply {
                    text = "${if (ing.matched) "✅" else "❌"} ${ing.name} — ${ing.quantity}"
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(context,
                        if (ing.matched) R.color.safe else R.color.text_secondary))
                    setPadding(0, 4, 0, 4)
                }
                binding.ingredientsContainer.addView(tv)
            }

            // Instructions
            binding.instructionsContainer.removeAllViews()
            recipe.instructions.forEachIndexed { index, step ->
                val tv = TextView(requireContext()).apply {
                    text = "${index + 1}. $step"
                    textSize = 14f
                    setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    setPadding(0, 8, 0, 8)
                }
                binding.instructionsContainer.addView(tv)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.loadRecipeDetail(recipeId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
