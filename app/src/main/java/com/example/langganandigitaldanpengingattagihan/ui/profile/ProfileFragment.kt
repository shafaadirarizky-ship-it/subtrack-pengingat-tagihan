package com.example.langganandigitaldanpengingattagihan.ui.profile

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.langganandigitaldanpengingattagihan.R
import com.example.langganandigitaldanpengingattagihan.databinding.FragmentProfileBinding
import com.example.langganandigitaldanpengingattagihan.notification.NotificationScheduler
import com.example.langganandigitaldanpengingattagihan.ui.auth.AuthViewModel
import com.example.langganandigitaldanpengingattagihan.ui.auth.LoginActivity
import com.example.langganandigitaldanpengingattagihan.ui.subscription.SubscriptionViewModel
import com.example.langganandigitaldanpengingattagihan.util.AvatarHelper
import com.example.langganandigitaldanpengingattagihan.util.CurrencyUtil
import com.example.langganandigitaldanpengingattagihan.util.DateUtil
import com.example.langganandigitaldanpengingattagihan.util.Resource
import com.google.android.material.card.MaterialCardView

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val authViewModel: AuthViewModel by activityViewModels()
    private val subscriptionViewModel: SubscriptionViewModel by activityViewModels()

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            updateNotificationPermissionBanner(!isGranted)
            if (isGranted) {
                Toast.makeText(requireContext(), getString(R.string.toast_permission_granted), Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkNotificationPermission()
        loadSelectedAvatar()
        setupListeners()
        setupDarkModeToggle()
        observeViewModel()

        authViewModel.loadUserProfile()
        val currentUid = authViewModel.getCurrentUserId().orEmpty()
        if (subscriptionViewModel.rawSubscriptionsResult.value == null && currentUid.isNotEmpty()) {
            subscriptionViewModel.loadSubscriptions(currentUid)
        }
    }

    private fun setupDarkModeToggle() {
        val prefs = requireContext().getSharedPreferences("subtrack_prefs", Context.MODE_PRIVATE)
        val isSystemDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val isDarkModeEnabled = prefs.getBoolean("dark_mode", isSystemDark)

        binding.switchDarkMode.isChecked = isDarkModeEnabled

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("dark_mode", isChecked).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!isGranted) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            updateNotificationPermissionBanner(!isGranted)
        } else {
            updateNotificationPermissionBanner(false)
        }
    }

    private fun updateNotificationPermissionBanner(showBanner: Boolean) {
        binding.cardNotificationPermissionBanner.visibility = if (showBanner) View.VISIBLE else View.GONE
    }

    private fun loadSelectedAvatar() {
        binding.ivAvatar.setImageResource(AvatarHelper.getAvatarDrawableRes(requireContext()))
    }

    private fun showAvatarPickerDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_avatar_picker, null)
        val container = dialogView.findViewById<LinearLayout>(R.id.layoutAvatarOptions)
        val currentKey = AvatarHelper.getSavedAvatarKey(requireContext())

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .create()

        val density = resources.displayMetrics.density
        val cardSize = (84 * density).toInt()
        val imgSize = (54 * density).toInt()
        val marginEnd = (10 * density).toInt()

        for (option in AvatarHelper.avatarOptions) {
            val itemWrapper = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { setMargins(0, 0, marginEnd, 0) }
            }

            val isSelected = option.key == currentKey
            val card = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(cardSize, cardSize)
                radius = 22 * density
                cardElevation = 0f
                strokeWidth = if (isSelected) (3 * density).toInt() else (1 * density).toInt()
                strokeColor = ContextCompat.getColor(
                    requireContext(),
                    if (isSelected) R.color.mascot_lime_dark else R.color.card_stroke
                )
                setCardBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (isSelected) R.color.md_theme_primaryContainer else R.color.card_surface
                    )
                )
            }

            val iv = ImageView(requireContext()).apply {
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    imgSize,
                    imgSize,
                    android.view.Gravity.CENTER
                )
                setImageResource(option.drawableRes)
            }
            card.addView(iv)

            val tvColor = android.util.TypedValue().let { tv ->
                requireContext().theme.resolveAttribute(com.google.android.material.R.attr.colorOnSurface, tv, true)
                tv.data
            }
            val tvLabel = TextView(requireContext()).apply {
                text = option.label
                textSize = 11f
                setTextColor(tvColor)
                setPadding(0, (6 * density).toInt(), 0, 0)
            }

            itemWrapper.addView(card)
            itemWrapper.addView(tvLabel)

            itemWrapper.setOnClickListener {
                AvatarHelper.saveAvatarKey(requireContext(), option.key)
                loadSelectedAvatar()
                Toast.makeText(requireContext(), "Avatar profil diperbarui!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }

            container.addView(itemWrapper)
        }

        dialog.show()
    }

    private fun setupListeners() {
        binding.layoutAvatarContainer.setOnClickListener {
            showAvatarPickerDialog()
        }

        binding.btnOpenNotificationSettings.setOnClickListener {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)
                }
            }
            startActivity(intent)
        }

        binding.btnTestNotification.setOnClickListener {
            NotificationScheduler.sendInstantTestNotification(requireContext())
            Toast.makeText(
                requireContext(),
                getString(R.string.toast_test_notification_sent),
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnShareSummary.setOnClickListener {
            shareSubscriptionSummary()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }
    }

    private fun shareSubscriptionSummary() {
        val raw = subscriptionViewModel.rawSubscriptionsResult.value
        val activeSubs = (raw as? Resource.Success)?.data?.filter { it.isActive } ?: emptyList()
        if (activeSubs.isEmpty()) {
            Toast.makeText(requireContext(), getString(R.string.share_summary_empty), Toast.LENGTH_SHORT).show()
            return
        }

        val userName = binding.tvUserName.text.toString()
        val totalMonthly = activeSubs.fold(0.0) { acc, sub -> acc + CurrencyUtil.toMonthlyCost(sub.cost, sub.billingCycle) }
        val formattedTotal = CurrencyUtil.formatRupiah(totalMonthly)

        val sb = StringBuilder()
        sb.append("📊 *Ringkasan Tagihan Digital SubTrack*\n")
        sb.append("Pengguna: $userName\n")
        sb.append("Total Estimasi Bulanan: $formattedTotal (${activeSubs.size} Layanan Aktif)\n\n")
        activeSubs.forEachIndexed { index, sub ->
            val due = DateUtil.formatDate(sub.nextBillingDate)
            sb.append("${index + 1}. ${sub.serviceName} - ${CurrencyUtil.formatRupiah(sub.cost)} / ${sub.billingCycle}\n")
            sb.append("   Jatuh Tempo: $due\n")
        }
        sb.append("\nDikelola dengan aman via SubTrack App 🚀")

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Ringkasan Tagihan SubTrack")
            putExtra(Intent.EXTRA_TEXT, sb.toString())
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    private fun observeViewModel() {
        authViewModel.userProfileResult.observe(viewLifecycleOwner) { resource ->
            val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            val fbDisplayName = firebaseUser?.displayName?.trim().orEmpty()
            val fbEmail = firebaseUser?.email?.trim().orEmpty()
            val fbUid = firebaseUser?.uid.orEmpty()

            when (resource) {
                is Resource.Success -> {
                    val user = resource.data
                    val userName = user.name.trim()
                    val userEmail = user.email.trim()

                    val resolvedEmail = when {
                        userEmail.isNotEmpty() -> userEmail
                        fbEmail.isNotEmpty() -> fbEmail
                        else -> fbUid.ifEmpty { "-" }
                    }

                    val emailForPrefix = if (resolvedEmail.contains("@")) resolvedEmail else fbEmail
                    val emailPrefix = if (emailForPrefix.contains("@")) emailForPrefix.substringBefore("@") else ""

                    val resolvedName = when {
                        userName.isNotEmpty() -> userName
                        fbDisplayName.isNotEmpty() -> fbDisplayName
                        emailPrefix.isNotEmpty() -> emailPrefix
                        else -> "Pengguna SubTrack"
                    }

                    binding.tvUserName.text = resolvedName
                    binding.tvUserEmail.text = resolvedEmail
                }
                is Resource.Error -> {
                    val resolvedEmail = when {
                        fbEmail.isNotEmpty() -> fbEmail
                        fbUid.isNotEmpty() -> fbUid
                        else -> "-"
                    }

                    val emailPrefix = if (fbEmail.contains("@")) fbEmail.substringBefore("@") else ""

                    val resolvedName = when {
                        fbDisplayName.isNotEmpty() -> fbDisplayName
                        emailPrefix.isNotEmpty() -> emailPrefix
                        else -> "Pengguna SubTrack"
                    }

                    binding.tvUserName.text = resolvedName
                    binding.tvUserEmail.text = resolvedEmail
                }
                is Resource.Loading -> {}
            }
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.dialog_logout_title))
            .setMessage(getString(R.string.dialog_logout_message))
            .setPositiveButton(getString(R.string.btn_confirm_logout)) { _, _ ->
                authViewModel.logout()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .setNegativeButton(getString(R.string.btn_cancel), null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        checkNotificationPermission()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
