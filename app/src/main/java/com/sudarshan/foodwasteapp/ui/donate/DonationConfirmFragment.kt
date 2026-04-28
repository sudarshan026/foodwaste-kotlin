package com.sudarshan.foodwasteapp.ui.donate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.databinding.FragmentDonationConfirmBinding

class DonationConfirmFragment : Fragment() {

    private var _binding: FragmentDonationConfirmBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DonateViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDonationConfirmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Display selected items
        binding.itemsContainer.removeAllViews()
        viewModel.selectedItems.forEach { item ->
            val tv = TextView(requireContext()).apply {
                text = "• ${item.name} — ${item.quantity} ${item.unit}"
                textSize = 14f
                setTextColor(resources.getColor(R.color.text_primary, null))
                setPadding(0, 6, 0, 6)
            }
            binding.itemsContainer.addView(tv)
        }

        // Display selected NGO
        viewModel.selectedNGO?.let { ngo ->
            binding.ngoName.text = ngo.name
            binding.ngoAddress.text = "${ngo.address} • ${ngo.distance} km away"
        }

        binding.confirmButton.setOnClickListener {
            viewModel.confirmDonation()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.confirmButton.isEnabled = !loading
        }

        viewModel.donationSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                Toast.makeText(requireContext(), R.string.donation_success, Toast.LENGTH_LONG).show()
                viewModel.resetDonationSuccess()
                findNavController().popBackStack(R.id.nav_donate, false)
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
