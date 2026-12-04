package com.example.langganandigitaldanpengingattagihan.ui.subscription

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.databinding.ActivitySubscriptionFormBinding
import com.example.langganandigitaldanpengingattagihan.notification.NotificationScheduler
import com.example.langganandigitaldanpengingattagihan.ui.auth.AuthViewModel
import com.example.langganandigitaldanpengingattagihan.util.DateUtil
import com.example.langganandigitaldanpengingattagihan.util.Resource
import java.util.Calendar

class SubscriptionFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubscriptionFormBinding
    private val viewModel: SubscriptionViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    private var selectedNextDateMillis: Long = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
    private var subscriptionIdToEdit: String? = null

    private val billingCycles = arrayOf("Mingguan", "Bulanan", "Triwulan", "Tahunan")
    private val categories = arrayOf("Hiburan", "Edukasi", "Utilitas", "Software", "Lainnya")
    private val paymentMethods = arrayOf("Kartu Kredit", "Debit", "E-Wallet", "Transfer Bank", "Pulsa", "Lainnya")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubscriptionFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDropdowns()
        if (savedInstanceState != null) {
            subscriptionIdToEdit = savedInstanceState.getString("SAVED_SUB_ID")
            selectedNextDateMillis = savedInstanceState.getLong("SAVED_SELECTED_DATE", selectedNextDateMillis)
            if (subscriptionIdToEdit != null) {
                binding.tvFormTitle.text = "Edit Langganan"
                binding.btnSave.text = "Simpan Perubahan"
            }
            updateDatePickerButtonText()
        } else {
            checkIntentData()
        }
        setupListeners()
        observeViewModel()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("SAVED_SUB_ID", subscriptionIdToEdit)
        outState.putLong("SAVED_SELECTED_DATE", selectedNextDateMillis)
    }

    private fun setupDropdowns() {
        val cycleAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, billingCycles)
        binding.actvBillingCycle.setAdapter(cycleAdapter)
        binding.actvBillingCycle.setText(billingCycles[1], false)

        val catAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        binding.actvCategory.setAdapter(catAdapter)
        binding.actvCategory.setText(categories[0], false)

        val paymentAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, paymentMethods)
        binding.actvPaymentMethod.setAdapter(paymentAdapter)
        binding.actvPaymentMethod.setText(paymentMethods[0], false)
    }

    private fun checkIntentData() {
        subscriptionIdToEdit = intent.getStringExtra(EXTRA_SUB_ID)
        if (subscriptionIdToEdit != null) {
            binding.tvFormTitle.text = "Edit Langganan"
            binding.btnSave.text = "Simpan Perubahan"

            binding.etServiceName.setText(intent.getStringExtra(EXTRA_SUB_NAME) ?: "")
            val rawCost = intent.getDoubleExtra(EXTRA_SUB_COST, 0.0)
            binding.etCost.setText(if (rawCost > 0.0 && rawCost % 1.0 == 0.0) rawCost.toLong().toString() else if (rawCost > 0.0) rawCost.toString() else "")
            binding.actvBillingCycle.setText(intent.getStringExtra(EXTRA_SUB_CYCLE) ?: billingCycles[1], false)
            binding.actvCategory.setText(intent.getStringExtra(EXTRA_SUB_CATEGORY) ?: categories[0], false)
            binding.actvPaymentMethod.setText(intent.getStringExtra(EXTRA_SUB_PAYMENT) ?: paymentMethods[0], false)
            binding.etNotes.setText(intent.getStringExtra(EXTRA_SUB_NOTES) ?: "")
            binding.switchIsActive.isChecked = intent.getBooleanExtra(EXTRA_SUB_ACTIVE, true)

            selectedNextDateMillis = intent.getLongExtra(EXTRA_SUB_NEXT_DATE, System.currentTimeMillis())
        }
        updateDatePickerButtonText()
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnDatePicker.setOnClickListener {
            showDatePicker()
        }

        binding.btnSave.setOnClickListener {
            saveSubscription()
        }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedNextDateMillis }
        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 9)
                    set(Calendar.MINUTE, 0)
                }
                selectedNextDateMillis = selectedCal.timeInMillis
                updateDatePickerButtonText()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    private fun updateDatePickerButtonText() {
        binding.btnDatePicker.text = "Tanggal Tagihan: ${DateUtil.formatDateIndonesian(selectedNextDateMillis)}"
    }

    private fun saveSubscription() {
        val userId = authViewModel.getCurrentUserId() ?: return
        val name = binding.etServiceName.text.toString()
        val costStr = binding.etCost.text.toString()
        val cycle = binding.actvBillingCycle.text.toString()
        val category = binding.actvCategory.text.toString()
        val paymentMethod = binding.actvPaymentMethod.text.toString()
        val notes = binding.etNotes.text.toString()
        val isActive = binding.switchIsActive.isChecked

        val editId = subscriptionIdToEdit

        val cleanCost = costStr
            .replace("Rp", "", ignoreCase = true)
            .replace("IDR", "", ignoreCase = true)
            .replace(".", "")
            .replace(",", ".")
            .replace(" ", "")
            .trim()
            .toDoubleOrNull() ?: 0.0

        val tempSub = Subscription(
            id = editId ?: "temp_id",
            userId = userId,
            serviceName = name.trim(),
            cost = cleanCost,
            billingCycle = cycle,
            nextBillingDate = selectedNextDateMillis,
            category = category,
            paymentMethod = paymentMethod,
            notes = notes,
            isActive = isActive
        )

        // Penjadwalan ulang Notifikasi lokal lewat WorkManager
        NotificationScheduler.scheduleSubscriptionNotifications(this, tempSub)

        if (editId == null) {
            viewModel.addSubscription(
                userId = userId, serviceName = name, costString = costStr,
                billingCycle = cycle, nextBillingDateMillis = selectedNextDateMillis,
                category = category, paymentMethod = paymentMethod, notes = notes, isActive = isActive
            )
        } else {
            viewModel.updateSubscription(
                subscriptionId = editId, userId = userId, serviceName = name, costString = costStr,
                billingCycle = cycle, nextBillingDateMillis = selectedNextDateMillis,
                category = category, paymentMethod = paymentMethod, notes = notes, isActive = isActive
            )
        }
    }

    private fun observeViewModel() {
        viewModel.saveResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSave.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this, "Data langganan berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    companion object {
        const val EXTRA_SUB_ID = "extra_sub_id"
        const val EXTRA_SUB_NAME = "extra_sub_name"
        const val EXTRA_SUB_COST = "extra_sub_cost"
        const val EXTRA_SUB_CYCLE = "extra_sub_cycle"
        const val EXTRA_SUB_NEXT_DATE = "extra_sub_next_date"
        const val EXTRA_SUB_CATEGORY = "extra_sub_category"
        const val EXTRA_SUB_PAYMENT = "extra_sub_payment"
        const val EXTRA_SUB_NOTES = "extra_sub_notes"
        const val EXTRA_SUB_ACTIVE = "extra_sub_active"
    }
}
