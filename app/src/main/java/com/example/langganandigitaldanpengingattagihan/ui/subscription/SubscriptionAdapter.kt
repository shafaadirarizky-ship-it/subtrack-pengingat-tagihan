package com.example.langganandigitaldanpengingattagihan.ui.subscription

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.langganandigitaldanpengingattagihan.R
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.databinding.ItemSubscriptionBinding
import com.example.langganandigitaldanpengingattagihan.util.BrandIconHelper
import com.example.langganandigitaldanpengingattagihan.util.CurrencyUtil
import com.example.langganandigitaldanpengingattagihan.util.DateUtil

class SubscriptionAdapter(
    private val onItemClick: (Subscription) -> Unit
) : ListAdapter<Subscription, SubscriptionAdapter.SubscriptionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionViewHolder {
        val binding = ItemSubscriptionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SubscriptionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SubscriptionViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class SubscriptionViewHolder(
        private val binding: ItemSubscriptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(subscription: Subscription) {
            val context = binding.root.context
            binding.tvServiceName.text = subscription.serviceName
            binding.tvBillingCycleAndCategory.text = "${subscription.billingCycle} • ${subscription.category}"
            binding.tvCost.text = CurrencyUtil.formatRupiah(subscription.cost)
            binding.tvPaymentMethod.text = subscription.paymentMethod

            // Set Category or Brand Icon & Tinted Background
            val visual = BrandIconHelper.getVisual(subscription.serviceName, subscription.category)
            binding.ivCategoryIcon.setImageResource(visual.iconResId)
            binding.ivCategoryIcon.setBackgroundResource(visual.bgResId)

            // Set Remaining Days Badge
            val remainingDays = DateUtil.getRemainingDays(subscription.nextBillingDate)
            val daysText = when {
                remainingDays < 0 -> "Tagihan lewat"
                remainingDays == 0 -> "Hari ini!"
                remainingDays == 1 -> "Besok"
                else -> "$remainingDays hari lagi"
            }
            binding.tvNextBillingBadge.text = "Tagihan: ${DateUtil.formatDateIndonesian(subscription.nextBillingDate)} ($daysText)"

            if (!subscription.isActive) {
                binding.tvNextBillingBadge.text = "Status: Nonaktif"
                binding.tvNextBillingBadge.setBackgroundResource(R.drawable.bg_status_inactive)
                binding.tvNextBillingBadge.setTextColor(ContextCompat.getColor(context, R.color.category_other))
                binding.root.alpha = 0.7f
            } else {
                binding.root.alpha = 1.0f
                when {
                    remainingDays <= 0 -> {
                        binding.tvNextBillingBadge.setBackgroundResource(R.drawable.bg_badge_today)
                        binding.tvNextBillingBadge.setTextColor(ContextCompat.getColor(context, R.color.md_theme_onPrimary))
                    }
                    remainingDays == 1 -> {
                        binding.tvNextBillingBadge.setBackgroundResource(R.drawable.bg_badge_upcoming_danger)
                        binding.tvNextBillingBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_text_danger))
                    }
                    remainingDays in 2..3 -> {
                        binding.tvNextBillingBadge.setBackgroundResource(R.drawable.bg_badge_upcoming_warning)
                        binding.tvNextBillingBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_text_warning))
                    }
                    else -> {
                        binding.tvNextBillingBadge.setBackgroundResource(R.drawable.bg_badge_upcoming_normal)
                        binding.tvNextBillingBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_text_normal))
                    }
                }
            }

            binding.root.setOnClickListener {
                onItemClick(subscription)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Subscription>() {
        override fun areItemsTheSame(oldItem: Subscription, newItem: Subscription): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Subscription, newItem: Subscription): Boolean {
            return oldItem == newItem
        }
    }
}