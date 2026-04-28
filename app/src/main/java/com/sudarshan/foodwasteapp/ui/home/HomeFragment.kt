package com.sudarshan.foodwasteapp.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.sudarshan.foodwasteapp.MainActivity
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.data.model.ExpiryStatus
import com.sudarshan.foodwasteapp.data.repository.AnalyticsRepository
import com.sudarshan.foodwasteapp.data.repository.InventoryRepository
import com.sudarshan.foodwasteapp.databinding.FragmentHomeBinding
import com.sudarshan.foodwasteapp.ui.auth.AuthViewModel
import kotlinx.coroutines.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()
    private val inventoryRepo = InventoryRepository()
    private val analyticsRepo = AnalyticsRepository()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val user = FirebaseAuth.getInstance().currentUser
        binding.greetingText.text = getString(R.string.greeting, user?.displayName?.split(" ")?.firstOrNull() ?: "there")

        binding.logoutButton.setOnClickListener {
            authViewModel.logout()
            (requireActivity() as MainActivity).showAuthContent()
        }

        binding.viewAllButton.setOnClickListener {
            findNavController().navigate(R.id.nav_inventory)
        }

        binding.quickAddItem.setOnClickListener {
            findNavController().navigate(R.id.nav_inventory)
        }

        binding.quickRecipes.setOnClickListener {
            findNavController().navigate(R.id.nav_recipes)
        }

        binding.quickDonate.setOnClickListener {
            findNavController().navigate(R.id.nav_donate)
        }

        binding.swipeRefresh.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh.setOnRefreshListener { loadData() }

        loadData()
    }

    private fun loadData() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        scope.launch {
            try {
                val items = withContext(Dispatchers.IO) { inventoryRepo.getItems(userId) }
                val analytics = withContext(Dispatchers.IO) { analyticsRepo.getAnalytics(userId) }

                if (_binding == null) return@launch

                // Impact cards
                binding.moneySavedValue.text = "₹${analytics.moneySaved.toInt()}"
                binding.wasteReducedValue.text = "${analytics.wasteReduced} kg"

                // Inventory counts
                binding.fridgeCount.text = items.count { it.category == "Fridge" }.toString()
                binding.pantryCount.text = items.count { it.category == "Pantry" }.toString()
                binding.freezerCount.text = items.count { it.category == "Freezer" }.toString()
                binding.totalCount.text = items.size.toString()

                // Expiring items
                val expiring = items.filter {
                    inventoryRepo.getDaysUntilExpiry(it.expiryDate) <= 3
                }.sortedBy { it.expiryDate }.take(3)

                binding.expiringItemsContainer.removeAllViews()
                if (expiring.isEmpty()) {
                    val tv = TextView(requireContext()).apply {
                        text = getString(R.string.no_expiring)
                        setTextColor(resources.getColor(R.color.text_secondary, null))
                        textSize = 14f
                        setPadding(16, 16, 16, 16)
                    }
                    binding.expiringItemsContainer.addView(tv)
                } else {
                    expiring.forEach { item ->
                        val status = inventoryRepo.getExpiryStatus(item.expiryDate)
                        val days = inventoryRepo.getDaysUntilExpiry(item.expiryDate)
                        val color = when (status) {
                            ExpiryStatus.EXPIRED, ExpiryStatus.TODAY -> R.color.danger
                            ExpiryStatus.SOON -> R.color.warning
                            ExpiryStatus.SAFE -> R.color.safe
                        }
                        val tv = TextView(requireContext()).apply {
                            text = "• ${item.name} — ${item.quantity} ${item.unit} (${if (days < 0) "Expired" else "${days}d left"})"
                            setTextColor(resources.getColor(color, null))
                            textSize = 14f
                            setPadding(8, 8, 8, 8)
                        }
                        binding.expiringItemsContainer.addView(tv)
                    }
                }

                binding.swipeRefresh.isRefreshing = false
            } catch (e: Exception) {
                e.printStackTrace()
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        scope.cancel()
        _binding = null
    }
}
