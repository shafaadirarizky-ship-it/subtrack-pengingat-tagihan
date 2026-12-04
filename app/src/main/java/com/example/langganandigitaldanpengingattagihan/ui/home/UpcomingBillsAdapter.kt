package com.example.langganandigitaldanpengingattagihan.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.langganandigitaldanpengingattagihan.R
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.databinding.ItemUpcomingBillBinding
import com.example.langganandigitaldanpengingattagihan.util.BrandIconHelper
import com.example.langganandigitaldanpengingattagihan.util.CurrencyUtil
import com.example.langganandigitaldanpengingattagihan.util.DateUtil

class UpcomingBillsAdapter(
    private val onItemClick: (Subscription) -> Unit
) : ListAdapter<Subscription, UpcomingBillsAdapter.UpcomingViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UpcomingViewHolder {
        val binding = ItemUpcomingBillBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return UpcomingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UpcomingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UpcomingViewHolder(
        private val binding: ItemUpcomingBillBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(subscription: Subscription) {
            val context = binding.root.context
            binding.tvUpcomingServiceName.text = subscription.serviceName
            binding.tvUpcomingCost.text = CurrencyUtil.formatRupiah(subscription.cost)

            val visual = BrandIconHelper.getVisual(subscription.serviceName, subscription.category)
            binding.ivUpcomingReceipt.setImageResource(visual.iconResId)
            binding.ivUpcomingReceipt.imageTintList = null

            val remainingDays = DateUtil.getRemainingDays(subscription.nextBillingDate)
            binding.tvUpcomingDaysBadge.text = when {
                remainingDays < 0 -> "Tagihan lewat"
                remainingDays == 0 -> "Hari ini!"
                remainingDays == 1 -> "Besok"
                else -> "$remainingDays hari lagi"
            }

            when {
                remainingDays <= 0 -> {
                    binding.tvUpcomingDaysBadge.setBackgroundResource(R.drawable.bg_badge_today)
                    binding.tvUpcomingDaysBadge.setTextColor(ContextCompat.getColor(context, R.color.md_theme_onPrimary))
                }
                remainingDays == 1 -> {
                    binding.tvUpcomingDaysBadge.setBackgroundResource(R.drawable.bg_badge_upcoming_danger)
                    binding.tvUpcomingDaysBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_text_danger))
                }
                remainingDays in 2..3 -> {
                    binding.tvUpcomingDaysBadge.setBackgroundResource(R.drawable.bg_badge_upcoming_warning)
                    binding.tvUpcomingDaysBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_text_warning))
                }
                else -> {
                    binding.tvUpcomingDaysBadge.setBackgroundResource(R.drawable.bg_badge_upcoming_normal)
                    binding.tvUpcomingDaysBadge.setTextColor(ContextCompat.getColor(context, R.color.badge_text_normal))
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