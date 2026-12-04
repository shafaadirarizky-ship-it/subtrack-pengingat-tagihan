import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../database/database_helper.dart';
import '../models/subscription_model.dart';
import '../services/notification_service.dart';

enum SortOption { closestDue, highestCost, nameAZ }

class SubscriptionProvider with ChangeNotifier {
  List<Subscription> _subscriptions = [];
  bool _isLoading = false;
  String? _errorMessage;

  // Filter & Search & Sort State
  String _searchQuery = '';
  String _selectedCategory = 'Semua';
  SortOption _sortOption = SortOption.closestDue;

  // Pengaturan Notifikasi
  bool _notify1DayBefore = true;
  bool _notify2DaysBefore = true;

  List<Subscription> get allSubscriptions => _subscriptions;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;

  String get searchQuery => _searchQuery;
  String get selectedCategory => _selectedCategory;
  SortOption get sortOption => _sortOption;

  bool get notify1DayBefore => _notify1DayBefore;
  bool get notify2DaysBefore => _notify2DaysBefore;

  SubscriptionProvider() {
    _loadNotificationPreferences();
  }

  /// Memuat preferensi notifikasi dari SharedPreferences
  Future<void> _loadNotificationPreferences() async {
    final prefs = await SharedPreferences.getInstance();
    _notify1DayBefore = prefs.getBool('notify_1_day') ?? true;
    _notify2DaysBefore = prefs.getBool('notify_2_days') ?? true;
    notifyListeners();
  }

  /// Simpan preferensi notifikasi
  Future<void> setNotificationPreferences({
    required bool notify1Day,
    required bool notify2Days,
  }) async {
    _notify1DayBefore = notify1Day;
    _notify2DaysBefore = notify2Days;
    final prefs = await SharedPreferences.getInstance();
    await prefs.setBool('notify_1_day', notify1Day);
    await prefs.setBool('notify_2_days', notify2Days);

    // Penjadwalan ulang seluruh notifikasi berdasarkan pengaturan baru
    for (var sub in _subscriptions) {
      if (sub.isActive) {
        await NotificationService().scheduleSubscriptionNotifications(
          subscription: sub,
          notify1DayBefore: _notify1DayBefore,
          notify2DaysBefore: _notify2DaysBefore,
        );
      }
    }

    notifyListeners();
  }

  /// Memuat daftar langganan dari SQLite berdasarkan user_id (Data Isolation)
  Future<void> loadSubscriptions(int userId) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _subscriptions = await DatabaseHelper.instance.getSubscriptionsByUserId(userId);
      _isLoading = false;
      notifyListeners();
    } catch (e) {
      _errorMessage = 'Gagal memuat daftar langganan: $e';
      _isLoading = false;
      notifyListeners();
    }
  }

  /// Setter untuk pencarian real-time
  void setSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  /// Setter untuk filter kategori
  void setCategoryFilter(String category) {
    _selectedCategory = category;
    notifyListeners();
  }

  /// Setter untuk pengurutan
  void setSortOption(SortOption option) {
    _sortOption = option;
    notifyListeners();
  }

  /// Getter daftar langganan yang telah difilter, dicari, dan diurutkan
  List<Subscription> get filteredSubscriptions {
    return _subscriptions.where((sub) {
      // Filter Pencarian Nama Layanan
      final matchesSearch = sub.name.toLowerCase().contains(_searchQuery.toLowerCase().trim());
      // Filter Kategori Chip
      final matchesCategory = _selectedCategory == 'Semua' || sub.category == _selectedCategory;
      return matchesSearch && matchesCategory;
    }).toList()
      ..sort((a, b) {
        switch (_sortOption) {
          case SortOption.closestDue:
            return a.nextBillingDate.compareTo(b.nextBillingDate);
          case SortOption.highestCost:
            return b.cost.compareTo(a.cost);
          case SortOption.nameAZ:
            return a.name.toLowerCase().compareTo(b.name.toLowerCase());
        }
      });
  }

  // ==================== METODE KALKULASI RINGKASAN BERANDA ====================

  /// Total pengeluaran bulanan (dengan konversi setara bulanan untuk siklus Mingguan/Triwulan/Tahunan)
  double get totalMonthlyExpense {
    double total = 0.0;
    for (var sub in _subscriptions) {
      if (!sub.isActive) continue;
      switch (sub.billingCycle) {
        case 'Mingguan':
          total += sub.cost * (52 / 12); // ~4.33 minggu per bulan
          break;
        case 'Bulanan':
          total += sub.cost;
          break;
        case 'Triwulan':
          total += sub.cost / 3;
          break;
        case 'Tahunan':
          total += sub.cost / 12;
          break;
        default:
          total += sub.cost;
      }
    }
    return total;
  }

  /// Jumlah langganan yang aktif
  int get activeSubscriptionsCount {
    return _subscriptions.where((sub) => sub.isActive).length;
  }

  /// 3 Tagihan terdekat yang masih aktif
  List<Subscription> get upcomingBills {
    final activeList = _subscriptions.where((sub) => sub.isActive).toList()
      ..sort((a, b) => a.nextBillingDate.compareTo(b.nextBillingDate));
    return activeList.take(3).toList();
  }

  /// Ringkasan pengeluaran setara bulanan per kategori
  Map<String, double> get categoryBreakdown {
    final Map<String, double> breakdown = {};
    for (var sub in _subscriptions) {
      if (!sub.isActive) continue;
      double monthlyCost = sub.cost;
      switch (sub.billingCycle) {
        case 'Mingguan':
          monthlyCost = sub.cost * (52 / 12);
          break;
        case 'Bulanan':
          monthlyCost = sub.cost;
          break;
        case 'Triwulan':
          monthlyCost = sub.cost / 3;
          break;
        case 'Tahunan':
          monthlyCost = sub.cost / 12;
          break;
      }
      breakdown[sub.category] = (breakdown[sub.category] ?? 0.0) + monthlyCost;
    }
    return breakdown;
  }

  // ==================== METODE CRUD ====================

  /// Tambah Langganan Baru
  Future<bool> addSubscription(Subscription subscription) async {
    try {
      final id = await DatabaseHelper.instance.insertSubscription(subscription);
      final newSub = subscription.copyWith(id: id);
      _subscriptions.add(newSub);

      // Jadwalkan Notifikasi jika aktif
      if (newSub.isActive) {
        await NotificationService().scheduleSubscriptionNotifications(
          subscription: newSub,
          notify1DayBefore: _notify1DayBefore,
          notify2DaysBefore: _notify2DaysBefore,
        );
      }

      notifyListeners();
      return true;
    } catch (e) {
      _errorMessage = 'Gagal menambah langganan: $e';
      notifyListeners();
      return false;
    }
  }

  /// Edit/Update Langganan
  Future<bool> updateSubscription(Subscription subscription) async {
    try {
      await DatabaseHelper.instance.updateSubscription(subscription);
      final index = _subscriptions.indexWhere((s) => s.id == subscription.id);
      if (index != -1) {
        _subscriptions[index] = subscription;
      }

      // Perbarui Penjadwalan Notifikasi
      await NotificationService().cancelSubscriptionNotifications(subscription.id!);
      if (subscription.isActive) {
        await NotificationService().scheduleSubscriptionNotifications(
          subscription: subscription,
          notify1DayBefore: _notify1DayBefore,
          notify2DaysBefore: _notify2DaysBefore,
        );
      }

      notifyListeners();
      return true;
    } catch (e) {
      _errorMessage = 'Gagal memperbarui langganan: $e';
      notifyListeners();
      return false;
    }
  }

  /// Hapus Langganan
  Future<bool> deleteSubscription(int id, int userId) async {
    try {
      await DatabaseHelper.instance.deleteSubscription(id, userId);
      _subscriptions.removeWhere((s) => s.id == id);

      // Batalkan Notifikasi Terjadwal
      await NotificationService().cancelSubscriptionNotifications(id);

      notifyListeners();
      return true;
    } catch (e) {
      _errorMessage = 'Gagal menghapus langganan: $e';
      notifyListeners();
      return false;
    }
  }

  /// Toggle Aktif/Nonaktifkan Langganan
  Future<void> toggleActiveStatus(int id, int userId, bool isActive) async {
    try {
      await DatabaseHelper.instance.toggleSubscriptionStatus(id, userId, isActive);
      final index = _subscriptions.indexWhere((s) => s.id == id);
      if (index != -1) {
        final updated = _subscriptions[index].copyWith(isActive: isActive);
        _subscriptions[index] = updated;

        if (isActive) {
          await NotificationService().scheduleSubscriptionNotifications(
            subscription: updated,
            notify1DayBefore: _notify1DayBefore,
            notify2DaysBefore: _notify2DaysBefore,
          );
        } else {
          await NotificationService().cancelSubscriptionNotifications(id);
        }
      }
      notifyListeners();
    } catch (e) {
      _errorMessage = 'Gagal mengubah status langganan: $e';
      notifyListeners();
    }
  }
}
