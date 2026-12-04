package com.example.langganandigitaldanpengingattagihan.ui.subscription

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.langganandigitaldanpengingattagihan.R
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.databinding.FragmentSubscriptionListBinding
import com.example.langganandigitaldanpengingattagihan.ui.auth.AuthViewModel
import com.example.langganandigitaldanpengingattagihan.util.Resource

class SubscriptionListFragment : Fragment() {

    private var _binding: FragmentSubscriptionListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SubscriptionViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    private lateinit var adapter: SubscriptionAdapter
    private var mascotAnimator: ObjectAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSubscriptionListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupCategoryChips()
        setupSortButton()
        setupResetButton()
        setupAddButtons()
        observeViewModel()
        startMascotAnimation()

        authViewModel.getCurrentUserId()?.let { userId ->
            viewModel.loadSubscriptions(userId)
        }
    }

    private fun setupRecyclerView() {
        adapter = SubscriptionAdapter { subscription ->
            onSubscriptionItemClicked(subscription)
        }
        binding.rvSubscriptions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SubscriptionListFragment.adapter
        }
    }

    private fun setupSearch() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText.orEmpty())
                return true
            }
        })
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            if (checkedIds.isEmpty()) return@setOnCheckedStateChangeListener
            val selectedCategory = when (checkedIds.first()) {
                R.id.chipAll -> "Semua"
                R.id.chipEntertainment -> "Hiburan"
                R.id.chipEducation -> "Edukasi"
                R.id.chipUtility -> "Utilitas"
                R.id.chipSoftware -> "Software"
                R.id.chipOther -> "Lainnya"
                else -> "Semua"
            }
            viewModel.setCategoryFilter(selectedCategory)
        }
    }

    private fun setupSortButton() {
        binding.btnSort.setOnClickListener { view ->
            val popup = PopupMenu(requireContext(), view)
            popup.menu.add(0, 1, 0, "Jatuh Tempo Terdekat")
            popup.menu.add(0, 2, 1, "Biaya Tertinggi")
            popup.menu.add(0, 3, 2, "Nama A-Z")

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> viewModel.setSortOption(SortOption.CLOSEST_DUE)
                    2 -> viewModel.setSortOption(SortOption.HIGHEST_COST)
                    3 -> viewModel.setSortOption(SortOption.NAME_AZ)
                }
                true
            }
            popup.show()
        }
    }

    private fun setupResetButton() {
        binding.btnResetFilter.setOnClickListener {
            binding.searchView.setQuery("", false)
            binding.chipAll.isChecked = true
            viewModel.resetFilters()
        }
    }

    private fun setupAddButtons() {
        binding.fabAddSubscription.setOnClickListener {
            val intent = Intent(requireContext(), SubscriptionFormActivity::class.java)
            startActivity(intent)
        }
        binding.btnAddFirstSubscription.setOnClickListener {
            val intent = Intent(requireContext(), SubscriptionFormActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.filteredSubscriptionsResult.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.layoutEmptyState.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    val list = resource.data
                    adapter.submitList(list)

                    if (list.isEmpty()) {
                        binding.layoutEmptyState.visibility = View.VISIBLE
                        binding.rvSubscriptions.visibility = View.GONE
                    } else {
                        binding.layoutEmptyState.visibility = View.GONE
                        binding.rvSubscriptions.visibility = View.VISIBLE
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun onSubscriptionItemClicked(subscription: Subscription) {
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

    private fun startMascotAnimation() {
        mascotAnimator = ObjectAnimator.ofFloat(binding.ivListMascot, "translationY", 0f, -8f).apply {
            duration = 1400L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    override fun onDestroyView() {
        mascotAnimator?.cancel()
        mascotAnimator = null
        super.onDestroyView()
        _binding = null
    }
}
