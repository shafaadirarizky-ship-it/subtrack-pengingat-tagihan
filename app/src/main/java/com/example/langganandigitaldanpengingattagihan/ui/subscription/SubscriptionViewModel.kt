package com.example.langganandigitaldanpengingattagihan.ui.subscription

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.langganandigitaldanpengingattagihan.data.model.Subscription
import com.example.langganandigitaldanpengingattagihan.data.repository.SubscriptionRepository
import com.example.langganandigitaldanpengingattagihan.util.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class SortOption {
    CLOSEST_DUE,
    HIGHEST_COST,
    NAME_AZ
}

class SubscriptionViewModel(
    private val repository: SubscriptionRepository = SubscriptionRepository()
) : ViewModel() {

    private val _rawSubscriptionsResult = MutableLiveData<Resource<List<Subscription>>>()
    val rawSubscriptionsResult: LiveData<Resource<List<Subscription>>> = _rawSubscriptionsResult

    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _selectedCategory = MutableLiveData<String>("Semua")
    val selectedCategory: LiveData<String> = _selectedCategory

    private val _sortOption = MutableLiveData<SortOption>(SortOption.CLOSEST_DUE)
    val sortOption: LiveData<SortOption> = _sortOption

    val filteredSubscriptionsResult = MediatorLiveData<Resource<List<Subscription>>>().apply {
        addSource(_rawSubscriptionsResult) { value = applyFiltersAndSort() }
        addSource(_searchQuery) { value = applyFiltersAndSort() }
        addSource(_selectedCategory) { value = applyFiltersAndSort() }
        addSource(_sortOption) { value = applyFiltersAndSort() }
    }

    private val _saveResult = MutableLiveData<Resource<Unit>>()
    val saveResult: LiveData<Resource<Unit>> = _saveResult

    private val _deleteResult = MutableLiveData<Resource<Unit>>()
    val deleteResult: LiveData<Resource<Unit>> = _deleteResult

    fun loadSubscriptions(userId: String) {
        viewModelScope.launch {
            repository.getSubscriptionsFlow(userId).collectLatest { resource ->
                _rawSubscriptionsResult.value = resource
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun resetFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = "Semua"
        _sortOption.value = SortOption.CLOSEST_DUE
    }

    private fun applyFiltersAndSort(): Resource<List<Subscription>> {
        val raw = _rawSubscriptionsResult.value ?: return Resource.Loading
        if (raw !is Resource.Success) return raw

        val query = _searchQuery.value.orEmpty().trim().lowercase()
        val category = _selectedCategory.value ?: "Semua"
        val sort = _sortOption.value ?: SortOption.CLOSEST_DUE

        val filtered = raw.data.filter { sub ->
            val matchesSearch = sub.serviceName.lowercase().contains(query)
            val matchesCategory = category == "Semua" || sub.category.equals(category, ignoreCase = true)
            matchesSearch && matchesCategory
        }.sortedWith { a, b ->
            when (sort) {
                SortOption.CLOSEST_DUE -> a.nextBillingDate.compareTo(b.nextBillingDate)
                SortOption.HIGHEST_COST -> b.cost.compareTo(a.cost)
                SortOption.NAME_AZ -> a.serviceName.lowercase().compareTo(b.serviceName.lowercase())
            }
        }

        return Resource.Success(filtered)
    }

    fun addSubscription(
        userId: String, serviceName: String, costString: String,
        billingCycle: String, nextBillingDateMillis: Long,
        category: String, paymentMethod: String, notes: String?, isActive: Boolean
    ) {
        val cost = costString.toDoubleOrNull()
        if (serviceName.trim().isEmpty()) {
            _saveResult.value = Resource.Error("Nama layanan wajib diisi.")
            return
        }
        if (cost == null || cost <= 0) {
            _saveResult.value = Resource.Error("Biaya harus berupa angka lebih dari 0.")
            return
        }

        val subscription = Subscription(
            userId = userId, serviceName = serviceName.trim(), cost = cost,
            billingCycle = billingCycle, nextBillingDate = nextBillingDateMillis,
            category = category, paymentMethod = paymentMethod,
            notes = notes?.trim()?.ifEmpty { null }, isActive = isActive
        )

        _saveResult.value = Resource.Loading
        viewModelScope.launch {
            when (val result = repository.addSubscription(subscription)) {
                is Resource.Success -> _saveResult.postValue(Resource.Success(Unit))
                is Resource.Error -> _saveResult.postValue(Resource.Error(result.message))
                is Resource.Loading -> {}
            }
        }
    }

    fun updateSubscription(
        subscriptionId: String, userId: String, serviceName: String, costString: String,
        billingCycle: String, nextBillingDateMillis: Long,
        category: String, paymentMethod: String, notes: String?, isActive: Boolean
    ) {
        val cost = costString.toDoubleOrNull()
        if (serviceName.trim().isEmpty()) {
            _saveResult.value = Resource.Error("Nama layanan wajib diisi.")
            return
        }
        if (cost == null || cost <= 0) {
            _saveResult.value = Resource.Error("Biaya harus berupa angka lebih dari 0.")
            return
        }

        val subscription = Subscription(
            id = subscriptionId, userId = userId, serviceName = serviceName.trim(), cost = cost,
            billingCycle = billingCycle, nextBillingDate = nextBillingDateMillis,
            category = category, paymentMethod = paymentMethod,
            notes = notes?.trim()?.ifEmpty { null }, isActive = isActive
        )

        _saveResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.updateSubscription(subscription)
            _saveResult.postValue(result)
        }
    }

    fun deleteSubscription(subscriptionId: String, userId: String) {
        _deleteResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.deleteSubscription(subscriptionId, userId)
            _deleteResult.postValue(result)
        }
    }

    fun toggleSubscriptionStatus(subscriptionId: String, userId: String, isActive: Boolean) {
        viewModelScope.launch {
            repository.toggleSubscriptionStatus(subscriptionId, userId, isActive)
        }
    }
}
