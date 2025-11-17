/*package com.example.wellme.ui.settings

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.wellme.R
import com.example.wellme.worker.WaterReminderWorker
import com.google.android.material.switchmaterial.SwitchMaterial
import java.util.concurrent.TimeUnit

class SettingsFragment : Fragment(), SensorEventListener {

    private lateinit var switchReminder: SwitchMaterial
    private lateinit var etInterval: EditText
    private lateinit var btnSave: Button
    private lateinit var tvStepCount: TextView
    private lateinit var stepProgressBar: ProgressBar

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission is granted.
        } else {
            // Permission is denied.
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        switchReminder = view.findViewById(R.id.switchReminder)
        etInterval = view.findViewById(R.id.etInterval)
        btnSave = view.findViewById(R.id.btnSaveSettings)
        tvStepCount = view.findViewById(R.id.tvStepCount)
        stepProgressBar = view.findViewById(R.id.stepProgressBar)

        loadSettings()

        btnSave.setOnClickListener { saveSettings() }

        switchReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                requestNotificationPermission()
            } else {
                saveSettings(false)
            }
        }

        setupStepCounter()

        return view
    }

    override fun onResume() {
        super.onResume()
        stepSensor?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    private fun setupStepCounter() {
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (stepSensor == null) {
            tvStepCount.text = "N/A"
        } else {
            requestActivityRecognitionPermission()
        }
    }

    private fun requestActivityRecognitionPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission is already granted
                }
                shouldShowRequestPermissionRationale(Manifest.permission.ACTIVITY_RECOGNITION) -> {
                    requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    saveSettings(true)
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            saveSettings(true)
        }
    }

    private fun saveSettings(forceEnable: Boolean? = null) {
        val isEnabled = forceEnable ?: switchReminder.isChecked
        val prefs = requireContext().getSharedPreferences("WellMeSettings", Context.MODE_PRIVATE).edit()
        prefs.putBoolean("reminder_enabled", isEnabled)
        prefs.putLong("reminder_interval", etInterval.text.toString().toLongOrNull() ?: 30L)
        prefs.apply()

        if (isEnabled) {
            val interval = etInterval.text.toString().toLongOrNull() ?: 30L
            scheduleReminder(interval)
        } else {
            cancelReminder()
        }
    }

    private fun loadSettings() {
        val prefs = requireContext().getSharedPreferences("WellMeSettings", Context.MODE_PRIVATE)
        switchReminder.isChecked = prefs.getBoolean("reminder_enabled", false)
        etInterval.setText(prefs.getLong("reminder_interval", 30L).toString())
    }

    private fun scheduleReminder(interval: Long) {
        val workRequest = PeriodicWorkRequestBuilder<WaterReminderWorker>(interval, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "water_reminder",
            androidx.work.ExistingPeriodicWorkPolicy.REPLACE,
            workRequest
        )
    }

    private fun cancelReminder() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork("water_reminder")
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                val steps = it.values[0].toInt()
                tvStepCount.text = steps.toString()
                stepProgressBar.progress = steps
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }
}
*/


package com.example.wellme.ui.settings

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.wellme.R
import com.example.wellme.worker.WaterReminderReceiver
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsFragment : Fragment(), SensorEventListener {

    private lateinit var switchReminder: SwitchMaterial
    private lateinit var etInterval: EditText
    private lateinit var btnSave: Button
    private lateinit var tvStepCount: TextView
    private lateinit var stepProgressBar: ProgressBar

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(requireContext(), "Permission granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        switchReminder = view.findViewById(R.id.switchReminder)
        etInterval = view.findViewById(R.id.etInterval)
        btnSave = view.findViewById(R.id.btnSaveSettings)
        tvStepCount = view.findViewById(R.id.tvStepCount)
        stepProgressBar = view.findViewById(R.id.stepProgressBar)

        loadSettings()

        btnSave.setOnClickListener { saveSettings() }

        switchReminder.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                requestNotificationPermission()
            } else {
                saveSettings(false)
            }
        }

        setupStepCounter()

        return view
    }

    override fun onResume() {
        super.onResume()
        stepSensor?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    private fun setupStepCounter() {
        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (stepSensor == null) {
            tvStepCount.text = "N/A"
        } else {
            requestActivityRecognitionPermission()
        }
    }

    private fun requestActivityRecognitionPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission granted
                }
                shouldShowRequestPermissionRationale(Manifest.permission.ACTIVITY_RECOGNITION) -> {
                    requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    saveSettings(true)
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            saveSettings(true)
        }
    }

    private fun saveSettings(forceEnable: Boolean? = null) {
        val isEnabled = forceEnable ?: switchReminder.isChecked
        val prefs = requireContext().getSharedPreferences("WellMeSettings", Context.MODE_PRIVATE).edit()
        prefs.putBoolean("reminder_enabled", isEnabled)
        prefs.putLong("reminder_interval", etInterval.text.toString().toLongOrNull() ?: 30L)
        prefs.apply()

        if (isEnabled) {
            val interval = etInterval.text.toString().toLongOrNull() ?: 30L
            scheduleReminder(interval)
        } else {
            cancelReminder()
        }
    }

    private fun loadSettings() {
        val prefs = requireContext().getSharedPreferences("WellMeSettings", Context.MODE_PRIVATE)
        switchReminder.isChecked = prefs.getBoolean("reminder_enabled", false)
        etInterval.setText(prefs.getLong("reminder_interval", 30L).toString())
    }

    /** Use AlarmManager for exact minute-based reminders **/
    private fun scheduleReminder(interval: Long) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val triggerTime = System.currentTimeMillis() + interval * 60 * 1000

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            interval * 60 * 1000,
            pendingIntent
        )

        Toast.makeText(requireContext(), "Reminder set every $interval minute(s)", Toast.LENGTH_SHORT).show()
    }

    private fun cancelReminder() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.cancel(pendingIntent)

        Toast.makeText(requireContext(), "Water reminder canceled", Toast.LENGTH_SHORT).show()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let {
            if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                val steps = it.values[0].toInt()
                tvStepCount.text = steps.toString()
                stepProgressBar.progress = steps
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
