package com.sudarshan.foodwasteapp.ui.inventory

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.databinding.FragmentAddEditItemBinding
import java.text.SimpleDateFormat
import java.util.*

class AddEditItemFragment : Fragment() {

    private var _binding: FragmentAddEditItemBinding? = null
    private val binding get() = _binding!!
    private val viewModel: InventoryViewModel by activityViewModels()
    private var editItemId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditItemBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editItemId = arguments?.getString("foodItemId")?.takeIf { it.isNotEmpty() }
        val isEditing = editItemId != null

        if (isEditing) {
            binding.saveButton.text = getString(R.string.update_item)
            // Pre-fill from existing items
            val item = viewModel.items.value?.find { it.id == editItemId }
            item?.let {
                binding.nameInput.setText(it.name)
                binding.quantityInput.setText(it.quantity.toString())
                binding.expiryLayout.visibility = View.GONE
                binding.expiryPreview.text = "Expiry: ${it.expiryDate.take(10)}"
            }
        }

        updateExpiryPreview()
        binding.expiryInput.setOnFocusChangeListener { _, _ -> updateExpiryPreview() }

        binding.saveButton.setOnClickListener {
            val name = binding.nameInput.text.toString().trim()
            val quantityStr = binding.quantityInput.text.toString().trim()

            // Validate
            var valid = true
            if (name.isEmpty()) {
                binding.nameLayout.error = getString(R.string.error_item_name_required)
                valid = false
            } else binding.nameLayout.error = null

            val quantity = quantityStr.toIntOrNull()
            if (quantity == null || quantity <= 0) {
                binding.quantityLayout.error = getString(R.string.error_quantity_invalid)
                valid = false
            } else binding.quantityLayout.error = null

            if (!valid) return@setOnClickListener

            val unit = getSelectedUnit()
            val category = getSelectedCategory()

            if (isEditing && editItemId != null) {
                viewModel.updateItem(editItemId!!, mapOf(
                    "name" to name, "quantity" to quantity!!, "unit" to unit, "category" to category
                ))
                Toast.makeText(requireContext(), R.string.item_updated, Toast.LENGTH_SHORT).show()
            } else {
                val days = binding.expiryInput.text.toString().toIntOrNull() ?: 7
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
                viewModel.addItem(name, quantity!!, unit, sdf.format(cal.time), category)
                Toast.makeText(requireContext(), R.string.item_added, Toast.LENGTH_SHORT).show()
            }
            findNavController().popBackStack()
        }
    }

    private fun getSelectedUnit(): String {
        return when {
            binding.unitKg.isChecked -> "kg"
            binding.unitL.isChecked -> "L"
            binding.unitPack.isChecked -> "pack"
            else -> "pcs"
        }
    }

    private fun getSelectedCategory(): String {
        return when {
            binding.catPantry.isChecked -> "Pantry"
            binding.catFreezer.isChecked -> "Freezer"
            else -> "Fridge"
        }
    }

    private fun updateExpiryPreview() {
        val days = binding.expiryInput.text.toString().toIntOrNull() ?: 7
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, days) }
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        binding.expiryPreview.text = getString(R.string.expiry_preview, sdf.format(cal.time))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
