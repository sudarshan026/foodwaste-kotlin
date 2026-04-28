package com.sudarshan.foodwasteapp.ui.inventory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.databinding.FragmentInventoryBinding

class InventoryFragment : Fragment() {

    private var _binding: FragmentInventoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: InventoryViewModel by activityViewModels()
    private lateinit var adapter: FoodItemAdapter
    private var selectedCategory = "All"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentInventoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FoodItemAdapter(
            onItemClick = { item ->
                val bundle = Bundle().apply { putString("foodItemId", item.id) }
                findNavController().navigate(R.id.action_inventory_to_addEdit, bundle)
            },
            onDeleteClick = { item ->
                AlertDialog.Builder(requireContext())
                    .setTitle(R.string.delete_item_title)
                    .setMessage(getString(R.string.delete_item_message, item.name))
                    .setPositiveButton(R.string.delete) { _, _ -> viewModel.deleteItem(item.id) }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.fab.setOnClickListener {
            findNavController().navigate(R.id.action_inventory_to_addEdit)
        }

        // Chip filters
        binding.chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when {
                checkedIds.contains(R.id.chipFridge) -> "Fridge"
                checkedIds.contains(R.id.chipPantry) -> "Pantry"
                checkedIds.contains(R.id.chipFreezer) -> "Freezer"
                else -> "All"
            }
            filterItems()
        }

        viewModel.items.observe(viewLifecycleOwner) { filterItems() }
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.loadItems()
    }

    private fun filterItems() {
        val allItems = viewModel.items.value ?: emptyList()
        val filtered = if (selectedCategory == "All") allItems
        else allItems.filter { it.category == selectedCategory }

        val sorted = filtered.sortedBy { it.expiryDate }
        adapter.submitList(sorted)

        binding.itemCountText.text = getString(R.string.items_count, sorted.size)
        binding.emptyText.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerView.visibility = if (sorted.isEmpty()) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
