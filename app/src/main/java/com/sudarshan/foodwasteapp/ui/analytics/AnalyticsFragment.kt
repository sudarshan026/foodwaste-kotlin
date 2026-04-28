package com.sudarshan.foodwasteapp.ui.analytics

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.sudarshan.foodwasteapp.R
import com.sudarshan.foodwasteapp.databinding.FragmentAnalyticsBinding
import kotlin.math.roundToInt

class AnalyticsFragment : Fragment() {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AnalyticsViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.analytics.observe(viewLifecycleOwner) { analytics ->
            analytics ?: return@observe

            // Summary cards
            binding.wasteValue.text = "${analytics.wasteReduced} kg"
            binding.moneyValue.text = "₹${analytics.moneySaved.toInt()}"
            binding.donationsValue.text = analytics.totalDonations.toString()
            binding.itemsValue.text = analytics.itemsSaved.toString()

            // Line Chart — Weekly Trend
            setupLineChart(analytics)

            // Bar Chart — Category Breakdown
            setupBarChart(analytics)

            // Monthly Goal
            val progress = if (analytics.monthlyGoal > 0)
                ((analytics.monthlyProgress / analytics.monthlyGoal) * 100).roundToInt() else 0
            binding.goalText.text = getString(R.string.monthly_goal_text, analytics.monthlyGoal)
            binding.goalProgress.progress = progress
            binding.goalStatusText.text = if (progress >= 100)
                getString(R.string.goal_achieved)
            else getString(R.string.goal_remaining,
                analytics.monthlyGoal - analytics.monthlyProgress)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.loadAnalytics()
    }

    private fun setupLineChart(analytics: com.sudarshan.foodwasteapp.data.model.Analytics) {
        val entries = analytics.weeklyData.mapIndexed { index, data ->
            Entry(index.toFloat(), data.waste.toFloat())
        }
        val labels = analytics.weeklyData.map { it.day }

        val dataSet = LineDataSet(entries, "Waste (kg)").apply {
            color = Color.parseColor("#3498DB")
            setCircleColor(Color.parseColor("#3498DB"))
            lineWidth = 2.5f
            circleRadius = 4f
            setDrawFilled(true)
            fillColor = Color.parseColor("#3498DB")
            fillAlpha = 30
            valueTextSize = 0f
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        binding.lineChart.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false
            axisRight.isEnabled = false
            axisLeft.setDrawGridLines(false)
            axisLeft.textColor = Color.parseColor("#6C757D")
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labels)
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = Color.parseColor("#6C757D")
                granularity = 1f
            }
            setTouchEnabled(false)
            animateY(800)
            invalidate()
        }
    }

    private fun setupBarChart(analytics: com.sudarshan.foodwasteapp.data.model.Analytics) {
        val entries = analytics.categoryBreakdown.mapIndexed { index, data ->
            BarEntry(index.toFloat(), data.amount.toFloat())
        }
        val labels = analytics.categoryBreakdown.map { it.category }
        val colors = analytics.categoryBreakdown.map { it.color }

        val dataSet = BarDataSet(entries, "Items").apply {
            setColors(colors)
            valueTextSize = 12f
            valueTextColor = Color.parseColor("#1A1A2E")
        }

        binding.barChart.apply {
            data = BarData(dataSet).apply { barWidth = 0.5f }
            description.isEnabled = false
            legend.isEnabled = false
            axisRight.isEnabled = false
            axisLeft.setDrawGridLines(false)
            axisLeft.textColor = Color.parseColor("#6C757D")
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labels)
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = Color.parseColor("#6C757D")
                granularity = 1f
            }
            setTouchEnabled(false)
            animateY(800)
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
