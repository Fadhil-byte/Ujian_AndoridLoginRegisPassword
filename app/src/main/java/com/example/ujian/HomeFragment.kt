package com.example.ujian

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.ujian.data.DatabaseHelper
import com.example.ujian.data.SessionManager
import com.example.ujian.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dbHelper = DatabaseHelper(requireContext())
        sessionManager = SessionManager(requireContext())

        setupWelcomeAndHistory()
        populateDeviceInfo()
    }

    private fun setupWelcomeAndHistory() {
        val userId = sessionManager.getUserId()
        val user = dbHelper.getUserById(userId)
        binding.tvWelcome.text = if (user != null) {
            "Selamat Datang, ${user.nama}!"
        } else {
            "Selamat Datang!"
        }

        val history = dbHelper.getRecentLoginHistory(userId, limit = 5)
        binding.tvLoginHistory.text = if (history.isEmpty()) {
            "Belum ada riwayat login."
        } else {
            history.joinToString("\n") { record ->
                "• [ID #${record.id}] ${record.username} — ${record.loginTime}"
            }
        }
    }

    private fun populateDeviceInfo() {
        val sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensorCount = sensorManager.getSensorList(Sensor.TYPE_ALL).size
        val networkStatus = getNetworkTypeLabel()

        binding.tvDeviceInfo.text = buildString {
            appendLine("• OS: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("• Perangkat: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("• Bahasa Pemrograman: Kotlin / JVM")
            appendLine("• Jaringan: $networkStatus")
            append("• Total Sensor Perangkat: $sensorCount sensor")
        }
    }

    private fun getNetworkTypeLabel(): String {
        val cm = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "Tidak terhubung"
        val caps = cm.getNetworkCapabilities(network) ?: return "Tidak terhubung"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Terhubung (Wi-Fi)"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Terhubung (Jaringan Seluler)"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Terhubung (Ethernet)"
            else -> "Terhubung"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
