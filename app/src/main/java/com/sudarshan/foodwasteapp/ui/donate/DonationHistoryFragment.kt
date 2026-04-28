package com.sudarshan.foodwasteapp.ui.donate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.data.model.Donation
import com.sudarshan.foodwasteapp.databinding.FragmentDonationHistoryBinding

class DonationHistoryFragment : Fragment() {

    private var _binding: FragmentDonationHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DonateViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDonationHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = HistoryAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewModel.donations.observe(viewLifecycleOwner) { donations ->
            adapter.items = donations
            adapter.notifyDataSetChanged()
            binding.emptyText.visibility = if (donations.isEmpty()) View.VISIBLE else View.GONE
            binding.recyclerView.visibility = if (donations.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.loadDonations()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }

    class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.VH>() {
        var items: List<Donation> = emptyList()

        inner class VH(view: View) : RecyclerView.ViewHolder(view)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_donation, parent, false)
            return VH(view)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val donation = items[position]
            holder.itemView.findViewById<TextView>(R.id.ngoName).text = donation.ngoName
            holder.itemView.findViewById<TextView>(R.id.donationDate).text = donation.date.take(10)
            holder.itemView.findViewById<TextView>(R.id.donationItems).text =
                donation.items.joinToString(", ") { "${it.name} (${it.quantity})" }
            holder.itemView.findViewById<TextView>(R.id.donationStatus).text =
                donation.status.replaceFirstChar { it.uppercase() }
        }

        override fun getItemCount() = items.size
    }
}
