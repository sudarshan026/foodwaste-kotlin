package com.sudarshan.foodwasteapp.ui.donate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.data.model.NGO
import com.sudarshan.foodwasteapp.databinding.FragmentNgoListBinding

class NGOListFragment : Fragment() {

    private var _binding: FragmentNgoListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DonateViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNgoListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = NGOAdapter { ngo ->
            viewModel.selectedNGO = ngo
            findNavController().navigate(R.id.action_ngo_to_confirm)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.ngos.observe(viewLifecycleOwner) { ngos ->
            adapter.items = ngos
            adapter.notifyDataSetChanged()
            binding.ngoCountText.text = getString(R.string.ngo_count, ngos.size)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.loadNGOs()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    class NGOAdapter(private val onClick: (NGO) -> Unit) : RecyclerView.Adapter<NGOAdapter.VH>() {
        var items: List<NGO> = emptyList()

        inner class VH(view: View) : RecyclerView.ViewHolder(view)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_ngo, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val ngo = items[position]
            holder.itemView.findViewById<TextView>(R.id.ngoName).text = ngo.name
            holder.itemView.findViewById<TextView>(R.id.ngoAddress).text = ngo.address
            holder.itemView.findViewById<TextView>(R.id.ngoDistance).text = "${ngo.distance} km away"
            holder.itemView.findViewById<TextView>(R.id.ngoHours).text = ngo.operatingHours
            holder.itemView.findViewById<TextView>(R.id.ngoPickup).text =
                if (ngo.pickupAvailable) "Pickup Available" else "Drop-off Only"
            holder.itemView.setOnClickListener { onClick(ngo) }
        }

        override fun getItemCount() = items.size
    }
}
