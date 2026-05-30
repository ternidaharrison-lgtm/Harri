package com.aquasmart.iot.ui.notifications

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.aquasmart.iot.data.local.AquaSmartDatabase
import com.aquasmart.iot.data.remote.api.RetrofitClient
import com.aquasmart.iot.data.repository.DeviceRepository
import com.aquasmart.iot.databinding.FragmentNotificationsBinding
import com.aquasmart.iot.utils.SessionManager
import com.aquasmart.iot.utils.hide
import com.aquasmart.iot.utils.show
import com.aquasmart.iot.viewmodel.DeviceViewModel
import com.aquasmart.iot.viewmodel.DeviceViewModelFactory
import kotlinx.coroutines.launch

class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!

    private lateinit var notificationAdapter: NotificationAdapter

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
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        notificationAdapter = NotificationAdapter { notification ->
            lifecycleScope.launch {
                viewModel.markNotificationRead(notification.id)
            }
        }
        binding.rvNotifications.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnMarkAllRead.setOnClickListener {
            lifecycleScope.launch {
                viewModel.markAllNotificationsRead()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.allNotifications.observe(viewLifecycleOwner) { notifications ->
            notificationAdapter.submitList(notifications)
            if (notifications.isEmpty()) {
                binding.llEmpty.show()
                binding.rvNotifications.hide()
            } else {
                binding.llEmpty.hide()
                binding.rvNotifications.show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
