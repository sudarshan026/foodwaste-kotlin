package com.sudarshan.foodwasteapp.ui.donate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.data.model.FoodItem
import com.sudarshan.foodwasteapp.databinding.FragmentSelectItemsBinding
import com.sudarshan.foodwasteapp.databinding.ItemSelectFoodBinding

class SelectItemsFragment : Fragment() {

    private var _binding: FragmentSelectItemsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DonateViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSelectItemsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = SelectAdapter { item, isChecked ->
            if (isChecked) viewModel.selectedItems.add(item)
            else viewModel.selectedItems.remove(item)
            binding.nextButton.isEnabled = viewModel.selectedItems.isNotEmpty()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.items.observe(viewLifecycleOwner) { items ->
            adapter.items = items
            adapter.notifyDataSetChanged()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        binding.nextButton.setOnClickListener {
            findNavController().navigate(R.id.action_select_to_ngoList)
        }

        binding.historyButton.setOnClickListener {
            findNavController().navigate(R.id.action_select_to_history)
        }

        viewModel.selectedItems.clear()
        viewModel.loadItems()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    // Inner adapter
    class SelectAdapter(private val onChecked: (FoodItem, Boolean) -> Unit) :
        RecyclerView.Adapter<SelectAdapter.VH>() {
        var items: List<FoodItem> = emptyList()
        private val checkedIds = mutableSetOf<String>()

        inner class VH(val binding: ItemSelectFoodBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(ItemSelectFoodBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.binding.itemName.text = item.name
            holder.binding.itemDetail.text = "${item.quantity} ${item.unit} • ${item.category}"
            holder.binding.checkBox.isChecked = checkedIds.contains(item.id)
            holder.binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) checkedIds.add(item.id) else checkedIds.remove(item.id)
                onChecked(item, isChecked)
            }
            holder.binding.root.setOnClickListener {
                holder.binding.checkBox.isChecked = !holder.binding.checkBox.isChecked
            }
        }

        override fun getItemCount() = items.size
    }
}
