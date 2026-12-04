package com.example.langganandigitaldanpengingattagihan.ui.subscription

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.langganandigitaldanpengingattagihan.R
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.databinding.ActivitySubscriptionDetailBinding
import com.example.langganandigitaldanpengingattagihan.notification.NotificationScheduler
import com.example.langganandigitaldanpengingattagihan.ui.auth.AuthViewModel
import com.example.langganandigitaldanpengingattagihan.util.BrandIconHelper
import com.example.langganandigitaldanpengingattagihan.util.CurrencyUtil
import com.example.langganandigitaldanpengingattagihan.util.DateUtil
import com.example.langganandigitaldanpengingattagihan.util.ReceiptPdfHelper
import com.example.langganandigitaldanpengingattagihan.util.Resource

class SubscriptionDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubscriptionDetailBinding
    private val viewModel: SubscriptionViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    private var subscriptionId: String = ""
    private var serviceName: String = ""
    private var cost: Double = 0.0
    private var billingCycle: String = ""
    private var nextBillingDateMillis: Long = 0L
    private var category: String = ""
    private var paymentMethod: String = ""
    private var notes: String? = null
    private var isActive: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubscriptionDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        extractIntentData()
        renderSubscriptionDetails()
        setupListeners()
        observeViewModel()
    }

    private fun extractIntentData() {
        subscriptionId = intent.getStringExtra(EXTRA_SUB_ID) ?: ""
        serviceName = intent.getStringExtra(EXTRA_SUB_NAME) ?: ""
        cost = intent.getDoubleExtra(EXTRA_SUB_COST, 0.0)
        billingCycle = intent.getStringExtra(EXTRA_SUB_CYCLE) ?: "Bulanan"
        nextBillingDateMillis = intent.getLongExtra(EXTRA_SUB_NEXT_DATE, System.currentTimeMillis())
        category = intent.getStringExtra(EXTRA_SUB_CATEGORY) ?: "Hiburan"
        paymentMethod = intent.getStringExtra(EXTRA_SUB_PAYMENT) ?: "Kartu Kredit"
        notes = intent.getStringExtra(EXTRA_SUB_NOTES)
        isActive = intent.getBooleanExtra(EXTRA_SUB_ACTIVE, true)
    }

    private fun renderSubscriptionDetails() {
        binding.tvDetailServiceName.text = serviceName
        binding.tvDetailCost.text = CurrencyUtil.formatRupiah(cost)
        binding.tvDetailCycle.text = "Per $billingCycle"

        // Set Category or Brand Icon & Tinted Background
        val visual = BrandIconHelper.getVisual(serviceName, category)
        binding.ivDetailCategoryIcon.setImageResource(visual.iconResId)
        binding.ivDetailCategoryIcon.setBackgroundResource(visual.bgResId)

        val remainingDays = DateUtil.getRemainingDays(nextBillingDateMillis)
        val daysText = when {
            remainingDays < 0 -> "Tagihan lewat"
            remainingDays == 0 -> "Hari ini"
            remainingDays == 1 -> "Besok"
            else -> "$remainingDays hari lagi"
        }

        if (isActive) {
            binding.tvDetailStatusBadge.text = "STATUS: AKTIF ($daysText)"
            binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_status_active)
            binding.tvDetailStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.badge_text_active))
        } else {
            binding.tvDetailStatusBadge.text = "STATUS: NONAKTIF"
            binding.tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_status_inactive)
            binding.tvDetailStatusBadge.setTextColor(ContextCompat.getColor(this, R.color.category_other))
        }

        binding.tvNextBillingDate.text = DateUtil.formatDateIndonesian(nextBillingDateMillis)
        binding.tvCategory.text = category
        binding.tvPaymentMethod.text = paymentMethod
        binding.tvNotes.text = notes ?: "-"
        binding.btnMarkAsPaid.visibility = if (isActive) View.VISIBLE else View.GONE
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnMarkAsPaid.setOnClickListener {
            showMarkAsPaidDialog()
        }

        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, SubscriptionFormActivity::class.java).apply {
                putExtra(SubscriptionFormActivity.EXTRA_SUB_ID, subscriptionId)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_NAME, serviceName)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_COST, cost)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_CYCLE, billingCycle)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_NEXT_DATE, nextBillingDateMillis)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_CATEGORY, category)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_PAYMENT, paymentMethod)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_NOTES, notes)
                putExtra(SubscriptionFormActivity.EXTRA_SUB_ACTIVE, isActive)
            }
            startActivity(intent)
            finish()
        }

        binding.btnDelete.setOnClickListener {
            showDeleteConfirmationDialog()
        }

        binding.btnDownloadReceipt.setOnClickListener {
            downloadReceiptPdf()
        }
    }

    private fun downloadReceiptPdf() {
        val currentSub = Subscription(
            id = subscriptionId,
            userId = authViewModel.getCurrentUserId() ?: "",
            serviceName = serviceName,
            cost = cost,
            billingCycle = billingCycle,
            nextBillingDate = nextBillingDateMillis,
            category = category,
            paymentMethod = paymentMethod,
            notes = notes,
            isActive = isActive
        )

        val result = ReceiptPdfHelper.saveSubscriptionReceiptPdf(this, currentSub)
        result.onSuccess { pdfResult ->
            val dialogBuilder = AlertDialog.Builder(this)
                .setTitle("Kartu Ringkasan Diunduh")
                .setMessage("File PDF \"${pdfResult.fileName}\" berhasil disimpan ke folder Downloads.")
                .setNegativeButton("Tutup", null)

            pdfResult.contentUri?.let { uri ->
                dialogBuilder.setPositiveButton("Buka PDF") { _, _ ->
                    val openIntent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        startActivity(openIntent)
                    } catch (e: Exception) {
                        Toast.makeText(
                            this,
                            "Tidak ada aplikasi pembaca PDF. Cek file di folder Downloads.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            dialogBuilder.show()
        }.onFailure { error ->
            Toast.makeText(
                this,
                "Gagal mengunduh PDF: ${error.message ?: "Terjadi kesalahan"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun showMarkAsPaidDialog() {
        val nextDatePreview = DateUtil.advanceOneCycle(nextBillingDateMillis, billingCycle)
        val formattedNextDate = DateUtil.formatDateIndonesian(nextDatePreview)

        AlertDialog.Builder(this)
            .setTitle("Tandai Sudah Dibayar?")
            .setMessage("Tagihan \"$serviceName\" akan dimajukan 1 siklus ($billingCycle) ke tanggal $formattedNextDate.")
            .setPositiveButton("Sudah Dibayar") { _, _ ->
                val userId = authViewModel.getCurrentUserId() ?: return@setPositiveButton
                nextBillingDateMillis = nextDatePreview
                viewModel.updateSubscription(
                    subscriptionId = subscriptionId,
                    userId = userId,
                    serviceName = serviceName,
                    costString = cost.toString(),
                    billingCycle = billingCycle,
                    nextBillingDateMillis = nextBillingDateMillis,
                    category = category,
                    paymentMethod = paymentMethod,
                    notes = notes,
                    isActive = isActive
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Langganan?")
            .setMessage("Apakah Anda yakin ingin menghapus langganan \"$serviceName\"?")
            .setPositiveButton("Hapus") { _, _ ->
                val userId = authViewModel.getCurrentUserId() ?: return@setPositiveButton
                viewModel.deleteSubscription(subscriptionId, userId)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.saveResult.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    val updatedSub = Subscription(
                        id = subscriptionId,
                        userId = authViewModel.getCurrentUserId() ?: "",
                        serviceName = serviceName,
                        cost = cost,
                        billingCycle = billingCycle,
                        nextBillingDate = nextBillingDateMillis,
                        category = category,
                        paymentMethod = paymentMethod,
                        notes = notes,
                        isActive = isActive
                    )
                    NotificationScheduler.scheduleSubscriptionNotifications(this, updatedSub)
                    renderSubscriptionDetails()
                    Toast.makeText(
                        this,
                        "Tagihan ditandai sudah dibayar! Jadwal berikutnya diperbarui.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
                is Resource.Loading -> {}
            }
        }

        viewModel.deleteResult.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(this, "Langganan berhasil dihapus.", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
                is Resource.Loading -> {}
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
