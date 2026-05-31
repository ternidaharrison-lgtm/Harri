package com.aquasmart.iot.ui.history

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.aquasmart.iot.R
import com.aquasmart.iot.data.db.entities.TemperatureEntity
import com.aquasmart.iot.databinding.FragmentHistoryBinding
import com.aquasmart.iot.utils.formatTemperature
import com.aquasmart.iot.utils.gone
import com.aquasmart.iot.utils.visible
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistoryViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupChart()
        setupDatePicker()
        setupSwipeRefresh()
        observeUiState()
    }

    private fun setupChart() {
        binding.temperatureChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            setBackgroundColor(Color.WHITE)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = Color.parseColor("#546E7A")
                textSize = 10f
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = Color.parseColor("#E0F2FE")
                textColor = Color.parseColor("#546E7A")
                textSize = 10f
                axisMinimum = 15f
                axisMaximum = 40f
            }

            axisRight.isEnabled = false

            legend.apply {
                textColor = Color.parseColor("#546E7A")
                textSize = 12f
            }
        }
    }

    private fun setupDatePicker() {
        binding.tvSelectedDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val date = String.format("%04d-%02d-%02d", year, month + 1, day)
                    val displayDate = String.format("%s %02d, %04d",
                        SimpleDateFormat("MMM", Locale.getDefault()).format(
                            Calendar.getInstance().apply { set(year, month, day) }.time
                        ), day, year)
                    binding.tvSelectedDate.text = displayDate
                    viewModel.selectDate(date)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeColors(
            requireContext().getColor(R.color.aqua_primary)
        )
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadHistory()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.swipeRefresh.isRefreshing = state.isLoading

                if (state.isLoading) {
                    binding.progressBar.visible()
                } else {
                    binding.progressBar.gone()
                }

                // Stats
                binding.tvAvgTemp.text = "${state.dailyAverage.formatTemperature()}°C"
                binding.tvMaxTemp.text = "${state.maxTemperature.formatTemperature()}°C"
                binding.tvMinTemp.text = "${state.minTemperature.formatTemperature()}°C"

                // Chart
                if (state.readings.isEmpty()) {
                    binding.temperatureChart.gone()
                    binding.tvNoData.visible()
                } else {
                    binding.temperatureChart.visible()
                    binding.tvNoData.gone()
                    updateChart(state.readings)
                }
            }
        }
    }

    private fun updateChart(readings: List<TemperatureEntity>) {
        val entries = readings.mapIndexed { index, reading ->
            Entry(index.toFloat(), reading.temperature)
        }

        val labels = readings.map { reading ->
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                val date = inputFormat.parse(reading.timestamp)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                ""
            }
        }

        val dataSet = LineDataSet(entries, "Temperature (°C)").apply {
            color = Color.parseColor("#0077B6")
            valueTextColor = Color.parseColor("#546E7A")
            lineWidth = 2.5f
            circleRadius = 4f
            setCircleColor(Color.parseColor("#0077B6"))
            circleHoleColor = Color.WHITE
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor = Color.parseColor("#0077B6")
            fillAlpha = 30

            // Color zones
            addLimitLine(com.github.mikephil.charting.components.LimitLine(24f, "Min Safe").apply {
                lineColor = Color.parseColor("#3498DB")
                lineWidth = 1f
                textColor = Color.parseColor("#3498DB")
                textSize = 10f
            })
            addLimitLine(com.github.mikephil.charting.components.LimitLine(32f, "Max Safe").apply {
                lineColor = Color.parseColor("#E74C3C")
                lineWidth = 1f
                textColor = Color.parseColor("#E74C3C")
                textSize = 10f
            })
        }

        binding.temperatureChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.temperatureChart.data = LineData(dataSet)
        binding.temperatureChart.invalidate()
        binding.temperatureChart.animateX(500)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
