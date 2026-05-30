package com.aquasmart.iot.ui.history

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.aquasmart.iot.R
import com.aquasmart.iot.data.local.AquaSmartDatabase
import com.aquasmart.iot.data.remote.api.RetrofitClient
import com.aquasmart.iot.data.remote.models.TemperatureHistoryDto
import com.aquasmart.iot.data.repository.DeviceRepository
import com.aquasmart.iot.databinding.FragmentTemperatureHistoryBinding
import com.aquasmart.iot.utils.*
import com.aquasmart.iot.viewmodel.DeviceViewModel
import com.aquasmart.iot.viewmodel.DeviceViewModelFactory
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class TemperatureHistoryFragment : Fragment() {

    private var _binding: FragmentTemperatureHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var historyAdapter: HistoryAdapter
    private var selectedDays = 7

    private val viewModel: DeviceViewModel by viewModels {
        val db = AquaSmartDatabase.getInstance(requireContext())
        val repo = DeviceRepository(
            RetrofitClient.apiService,
            db.deviceDao(),
            db.temperatureDao(),
            db.notificationDao(),
            SessionManager(requireContext())
        )
        DeviceViewModelFactory(repo)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTemperatureHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        setupChart()
        setupChipGroup()
        setupSwipeRefresh()
        observeViewModel()
        loadHistory()
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter()
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            legend.isEnabled = true
            legend.textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
                granularity = 1f
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = ContextCompat.getColor(requireContext(), R.color.divider)
                textColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
                axisMinimum = 15f
                axisMaximum = 40f
                // Draw reference lines for optimal range
                addLimitLine(com.github.mikephil.charting.components.LimitLine(24f, "Min 24°C").apply {
                    lineColor = ContextCompat.getColor(requireContext(), R.color.info)
                    lineWidth = 1.5f
                    textColor = ContextCompat.getColor(requireContext(), R.color.info)
                    textSize = 10f
                })
                addLimitLine(com.github.mikephil.charting.components.LimitLine(32f, "Max 32°C").apply {
                    lineColor = ContextCompat.getColor(requireContext(), R.color.error)
                    lineWidth = 1.5f
                    textColor = ContextCompat.getColor(requireContext(), R.color.error)
                    textSize = 10f
                })
            }

            axisRight.isEnabled = false
        }
    }

    private fun setupChipGroup() {
        binding.chipGroupPeriod.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedDays = when {
                checkedIds.contains(R.id.chip_7days) -> 7
                checkedIds.contains(R.id.chip_14days) -> 14
                checkedIds.contains(R.id.chip_30days) -> 30
                else -> 7
            }
            loadHistory()
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadHistory()
        }
    }

    private fun loadHistory() {
        val deviceId = sessionManager.getActiveDeviceId()
            ?: viewModel.allDevices.value?.firstOrNull()?.deviceId
            ?: "demo_device"

        viewModel.fetchTemperatureHistory(deviceId, selectedDays)
    }

    private fun observeViewModel() {
        viewModel.historyState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressChart.show()
                    binding.swipeRefresh.isRefreshing = true
                }
                is Resource.Success -> {
                    binding.progressChart.hide()
                    binding.swipeRefresh.isRefreshing = false
                    val history = resource.data
                    if (history.isNotEmpty()) {
                        updateChart(history)
                        updateStats(history)
                        historyAdapter.submitList(history)
                        binding.tvNoData.hide()
                        binding.rvHistory.show()
                    } else {
                        binding.tvNoData.show()
                        binding.rvHistory.hide()
                    }
                }
                is Resource.Error -> {
                    binding.progressChart.hide()
                    binding.swipeRefresh.isRefreshing = false
                    binding.root.showSnackbarError(resource.message)
                }
            }
        }

        viewModel.allDevices.observe(viewLifecycleOwner) { devices ->
            if (devices.isNotEmpty() && sessionManager.getActiveDeviceId() == null) {
                loadHistory()
            }
        }
    }

    private fun updateChart(history: List<TemperatureHistoryDto>) {
        val avgEntries = mutableListOf<Entry>()
        val maxEntries = mutableListOf<Entry>()
        val minEntries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()

        history.reversed().forEachIndexed { index, item ->
            avgEntries.add(Entry(index.toFloat(), item.avgTemperature.toFloat()))
            maxEntries.add(Entry(index.toFloat(), item.maxTemperature.toFloat()))
            minEntries.add(Entry(index.toFloat(), item.minTemperature.toFloat()))
            labels.add(item.date.takeLast(5)) // MM-DD
        }

        val avgDataSet = LineDataSet(avgEntries, "Average °C").apply {
            color = ContextCompat.getColor(requireContext(), R.color.aqua_primary)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.aqua_primary))
            lineWidth = 2.5f
            circleRadius = 4f
            setDrawFilled(true)
            fillColor = ContextCompat.getColor(requireContext(), R.color.aqua_primary)
            fillAlpha = 30
            valueTextColor = ContextCompat.getColor(requireContext(), R.color.text_secondary)
            valueTextSize = 9f
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        val maxDataSet = LineDataSet(maxEntries, "Max °C").apply {
            color = ContextCompat.getColor(requireContext(), R.color.error)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.error))
            lineWidth = 1.5f
            circleRadius = 3f
            enableDashedLine(10f, 5f, 0f)
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        val minDataSet = LineDataSet(minEntries, "Min °C").apply {
            color = ContextCompat.getColor(requireContext(), R.color.aqua_secondary)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.aqua_secondary))
            lineWidth = 1.5f
            circleRadius = 3f
            enableDashedLine(10f, 5f, 0f)
            setDrawValues(false)
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        binding.lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.lineChart.data = LineData(avgDataSet, maxDataSet, minDataSet)
        binding.lineChart.invalidate()
        binding.lineChart.animateX(1000)
    }

    private fun updateStats(history: List<TemperatureHistoryDto>) {
        val allAvg = history.map { it.avgTemperature }
        val allMax = history.map { it.maxTemperature }
        val allMin = history.map { it.minTemperature }

        binding.tvAvgTemp.text = "${allAvg.average().formatTemperature()}°C"
        binding.tvMaxTemp.text = "${allMax.max().formatTemperature()}°C"
        binding.tvMinTemp.text = "${allMin.min().formatTemperature()}°C"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
