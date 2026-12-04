package com.example.langganandigitaldanpengingattagihan.ui.home

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.langganandigitaldanpengingattagihan.R
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.databinding.FragmentHomeBinding
import com.example.langganandigitaldanpengingattagihan.databinding.ItemCategoryBarBinding
import com.example.langganandigitaldanpengingattagihan.ui.auth.AuthViewModel
import com.example.langganandigitaldanpengingattagihan.ui.subscription.SubscriptionDetailActivity
import com.example.langganandigitaldanpengingattagihan.ui.subscription.SubscriptionViewModel
import com.example.langganandigitaldanpengingattagihan.util.AvatarHelper
import com.example.langganandigitaldanpengingattagihan.util.CurrencyUtil
import com.example.langganandigitaldanpengingattagihan.util.DateUtil
import com.example.langganandigitaldanpengingattagihan.util.Resource

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SubscriptionViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    private lateinit var upcomingAdapter: UpcomingBillsAdapter
    private val mascotAnimators = mutableListOf<ObjectAnimator>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUpcomingRecyclerView()
        observeViewModel()
        startMascotAnimations()

        authViewModel.getCurrentUserId()?.let { userId ->
            viewModel.loadSubscriptions(userId)
            authViewModel.loadUserProfile()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.ivHomeAvatar.setImageResource(AvatarHelper.getAvatarDrawableRes(requireContext()))
    }

    private fun setupUpcomingRecyclerView() {
        upcomingAdapter = UpcomingBillsAdapter { subscription ->
            openDetailScreen(subscription)
        }
        binding.rvUpcomingBills.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = upcomingAdapter
        }
    }

    private fun observeViewModel() {
        authViewModel.userProfileResult.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success && resource.data.name.isNotEmpty()) {
                binding.tvGreetingSub.text = "Halo, ${resource.data.name} 👋"
            }
        }

        viewModel.filteredSubscriptionsResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    val subscriptions = resource.data
                    renderDashboard(subscriptions)
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun renderDashboard(subscriptions: List<Subscription>) {
        val activeSubscriptions = subscriptions.filter { it.isActive }

        // 1. Hitung Total Pengeluaran Bulanan (Konversi Mingguan & Tahunan ke setara bulanan)
        var totalMonthly = 0.0
        for (sub in activeSubscriptions) {
            val monthlyEquivalent = when (sub.billingCycle) {
                "Mingguan" -> sub.cost * (52.0 / 12.0)
                "Bulanan" -> sub.cost
                "Triwulan" -> sub.cost / 3.0
                "Tahunan" -> sub.cost / 12.0
                else -> sub.cost
            }
            totalMonthly += monthlyEquivalent
        }

        animateTotalExpense(totalMonthly)
        binding.tvActiveCountBadge.text = "${activeSubscriptions.size} Aktif"
        binding.tvStatActiveCount.text = "${activeSubscriptions.size} Layanan"

        // 2. 3 Tagihan Terdekat
        val upcomingList = activeSubscriptions.sortedBy { it.nextBillingDate }.take(3)
        upcomingAdapter.submitList(upcomingList)
        binding.tvEmptyUpcoming.visibility = if (upcomingList.isEmpty()) View.VISIBLE else View.GONE
        binding.rvUpcomingBills.visibility = if (upcomingList.isEmpty()) View.GONE else View.VISIBLE

        val nextSub = upcomingList.firstOrNull()
        if (nextSub != null) {
            val days = DateUtil.getRemainingDays(nextSub.nextBillingDate)
            val daysLabel = when {
                days < 0 -> "Lewat"
                days == 0 -> "Hari ini"
                days == 1 -> "Besok"
                else -> "$days hari lagi"
            }
            binding.tvStatNextDue.text = "${nextSub.serviceName} ($daysLabel)"
        } else {
            binding.tvStatNextDue.text = "-"
        }

        // 3. Ringkasan Pengeluaran Per Kategori
        renderCategoryBreakdown(activeSubscriptions, totalMonthly)
    }

    private fun animateTotalExpense(targetAmount: Double) {
        if (targetAmount <= 0.0) {
            binding.tvTotalExpense.text = CurrencyUtil.formatRupiah(0.0)
            return
        }
        val animator = ValueAnimator.ofFloat(0f, targetAmount.toFloat()).apply {
            duration = 600L
            interpolator = DecelerateInterpolator()
            addUpdateListener { animation ->
                val value = (animation.animatedValue as Float).toDouble()
                _binding?.tvTotalExpense?.text = CurrencyUtil.formatRupiah(value)
            }
        }
        animator.start()
    }

    private fun renderCategoryBreakdown(activeSubscriptions: List<Subscription>, totalMonthly: Double) {
        binding.layoutCategoryBars.removeAllViews()

        if (totalMonthly <= 0 || activeSubscriptions.isEmpty()) {
            binding.tvEmptyCategories.visibility = View.VISIBLE
            return
        }
        binding.tvEmptyCategories.visibility = View.GONE

        val categoryTotals = mutableMapOf<String, Double>()
        for (sub in activeSubscriptions) {
            val monthlyEquivalent = when (sub.billingCycle) {
                "Mingguan" -> sub.cost * (52.0 / 12.0)
                "Bulanan" -> sub.cost
                "Triwulan" -> sub.cost / 3.0
                "Tahunan" -> sub.cost / 12.0
                else -> sub.cost
            }
            categoryTotals[sub.category] = (categoryTotals[sub.category] ?: 0.0) + monthlyEquivalent
        }

        val categoryColors = mapOf(
            "Hiburan" to ContextCompat.getColor(requireContext(), R.color.category_entertainment),
            "Edukasi" to ContextCompat.getColor(requireContext(), R.color.category_education),
            "Utilitas" to ContextCompat.getColor(requireContext(), R.color.category_utility),
            "Software" to ContextCompat.getColor(requireContext(), R.color.category_software),
            "Lainnya" to ContextCompat.getColor(requireContext(), R.color.category_other)
        )

        for ((category, amount) in categoryTotals.entries) {
            val percentage = ((amount / totalMonthly) * 100).toInt()
            val rowBinding = ItemCategoryBarBinding.inflate(layoutInflater, binding.layoutCategoryBars, false)

            rowBinding.tvCategoryName.text = category
            rowBinding.tvCategoryAmountAndPercentage.text = "${CurrencyUtil.formatRupiah(amount)} ($percentage%)"

            val color = categoryColors[category] ?: ContextCompat.getColor(requireContext(), R.color.md_theme_primary)
            rowBinding.viewCategoryDot.backgroundTintList = ColorStateList.valueOf(color)
            rowBinding.progressCategory.progress = percentage
            rowBinding.progressCategory.setIndicatorColor(color)
            rowBinding.progressCategory.trackColor = ColorStateList.valueOf(color).withAlpha(40).defaultColor

            binding.layoutCategoryBars.addView(rowBinding.root)
        }
    }

    private fun openDetailScreen(subscription: Subscription) {
        val intent = Intent(requireContext(), SubscriptionDetailActivity::class.java).apply {
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_ID, subscription.id)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_NAME, subscription.serviceName)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_COST, subscription.cost)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_CYCLE, subscription.billingCycle)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_NEXT_DATE, subscription.nextBillingDate)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_CATEGORY, subscription.category)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_PAYMENT, subscription.paymentMethod)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_NOTES, subscription.notes)
            putExtra(SubscriptionDetailActivity.EXTRA_SUB_ACTIVE, subscription.isActive)
        }
        startActivity(intent)
    }

    private fun startMascotAnimations() {
        val targets = listOf(
            binding.ivHomeMascotPeek to 0L,
            binding.ivUpcomingMascot to 200L,
            binding.ivCategoryMascot to 400L
        )
        targets.forEach { (view, delay) ->
            val anim = ObjectAnimator.ofFloat(view, "translationY", 0f, -8f).apply {
                duration = 1400L
                startDelay = delay
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.REVERSE
                interpolator = AccelerateDecelerateInterpolator()
                start()
            }
            mascotAnimators.add(anim)
        }
    }

    override fun onDestroyView() {
        mascotAnimators.forEach { it.cancel() }
        mascotAnimators.clear()
        super.onDestroyView()
        _binding = null
    }
}
