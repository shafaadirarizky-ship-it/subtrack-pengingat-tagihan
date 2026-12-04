import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/subscription_model.dart';
import '../providers/auth_provider.dart';
import '../providers/subscription_provider.dart';
import '../utils/currency_formatter.dart';
import '../utils/date_formatter.dart';
import '../widgets/category_summary_card.dart';
import '../widgets/subscription_card.dart';
import 'subscription_form_screen.dart';
import 'subscription_detail_screen.dart';
import 'settings_screen.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final TextEditingController _searchController = TextEditingController();

  final List<String> _categories = [
    'Semua',
    'Hiburan',
    'Edukasi',
    'Utilitas',
    'Software',
    'Lainnya',
  ];

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  void _onSearchChanged(String query) {
    Provider.of<SubscriptionProvider>(context, listen: false).setSearchQuery(query);
  }

  void _confirmDelete(Subscription sub) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Hapus Langganan?'),
        content: Text('Apakah Anda yakin ingin menghapus "${sub.name}"? Notification pengingat juga akan dibatalkan.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: const Text('Batal'),
          ),
          TextButton(
            onPressed: () async {
              Navigator.of(ctx).pop();
              final authProvider = Provider.of<AuthProvider>(context, listen: false);
              final subProvider = Provider.of<SubscriptionProvider>(context, listen: false);
              final success = await subProvider.deleteSubscription(sub.id!, authProvider.currentUser!.id!);
              if (mounted && success) {
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text('Langganan "${sub.name}" berhasil dihapus.')),
                );
              }
            },
            child: const Text('Hapus', style: TextStyle(color: Colors.redAccent)),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final authProvider = Provider.of<AuthProvider>(context);
    final subProvider = Provider.of<SubscriptionProvider>(context);
    final user = authProvider.currentUser;

    return Scaffold(
      appBar: AppBar(
        title: Row(
          children: [
            const Icon(Icons.subscriptions_rounded, size: 28),
            const SizedBox(width: 10),
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'SubTrack',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18),
                ),
                Text(
                  'Halo, ${user?.name ?? 'Pengguna'}',
                  style: theme.textTheme.bodySmall?.copyWith(color: Colors.grey),
                ),
              ],
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.settings_outlined),
            tooltip: 'Pengaturan & Notifikasi',
            onPressed: () {
              Navigator.of(context).push(
                MaterialPageRoute(builder: (_) => const SettingsScreen()),
              );
            },
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          if (user != null) {
            await subProvider.loadSubscriptions(user.id!);
          }
        },
        child: subProvider.isLoading
            ? const Center(child: CircularProgressIndicator())
            : CustomScrollView(
                slivers: [
                  // Section 1: Dashboard Summary Cards
                  SliverToBoxAdapter(
                    child: Padding(
                      padding: const EdgeInsets.all(16.0),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          // Kartu Total Pengeluaran Bulanan
                          Container(
                            width: double.infinity,
                            padding: const EdgeInsets.all(20.0),
                            decoration: BoxDecoration(
                              gradient: LinearGradient(
                                colors: [
                                  theme.colorScheme.primary,
                                  theme.colorScheme.tertiary,
                                ],
                                begin: Alignment.topLeft,
                                end: Alignment.bottomRight,
                              ),
                              borderRadius: BorderRadius.circular(20),
                              boxShadow: [
                                BoxShadow(
                                  color: theme.colorScheme.primary.withAlpha(80),
                                  blurRadius: 10,
                                  offset: const Offset(0, 4),
                                ),
                              ],
                            ),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                  children: [
                                    const Text(
                                      'Total Pengeluaran Bulanan',
                                      style: TextStyle(
                                        color: Colors.white70,
                                        fontSize: 14,
                                        fontWeight: FontWeight.w500,
                                      ),
                                    ),
                                    Container(
                                      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                                      decoration: BoxDecoration(
                                        color: Colors.white.withAlpha(40),
                                        borderRadius: BorderRadius.circular(12),
                                      ),
                                      child: Text(
                                        '${subProvider.activeSubscriptionsCount} Aktif',
                                        style: const TextStyle(
                                          color: Colors.white,
                                          fontWeight: FontWeight.bold,
                                          fontSize: 12,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 10),
                                Text(
                                  CurrencyFormatter.formatRupiah(subProvider.totalMonthlyExpense),
                                  style: const TextStyle(
                                    color: Colors.white,
                                    fontSize: 28,
                                    fontWeight: FontWeight.extrabold,
                                  ),
                                ),
                                const SizedBox(height: 6),
                                const Text(
                                  '*Termasuk konversi mingguan & tahunan ke setara bulanan',
                                  style: TextStyle(color: Colors.white60, fontSize: 11),
                                ),
                              ],
                            ),
                          ),

                          const SizedBox(height: 16),

                          // Ringkasan Tagihan Terdekat (3 Bill Terdekat)
                          if (subProvider.upcomingBills.isNotEmpty) ...[
                            Text(
                              'Tagihan Mendatang',
                              style: theme.textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold),
                            ),
                            const SizedBox(height: 8),
                            SizedBox(
                              height: 100,
                              child: ListView.builder(
                                scrollDirection: Axis.horizontal,
                                itemCount: subProvider.upcomingBills.length,
                                itemBuilder: (ctx, i) {
                                  final upcoming = subProvider.upcomingBills[i];
                                  final daysLeft = DateFormatter.getRemainingDays(upcoming.nextBillingDate);
                                  return Container(
                                    width: 170,
                                    margin: const EdgeInsets.only(right: 12),
                                    padding: const EdgeInsets.all(12),
                                    decoration: BoxDecoration(
                                      color: theme.colorScheme.surfaceContainerHighest,
                                      borderRadius: BorderRadius.circular(14),
                                      border: Border.all(
                                        color: daysLeft <= 2 ? Colors.red.shade300 : Colors.transparent,
                                      ),
                                    ),
                                    child: Column(
                                      crossAxisAlignment: CrossAxisAlignment.start,
                                      mainAxisAlignment: MainAxisAlignment.center,
                                      children: [
                                        Text(
                                          upcoming.name,
                                          style: const TextStyle(fontWeight: FontWeight.bold),
                                          maxLines: 1,
                                          overflow: TextOverflow.ellipsis,
                                        ),
                                        const SizedBox(height: 4),
                                        Text(
                                          CurrencyFormatter.formatRupiah(upcoming.cost),
                                          style: TextStyle(
                                            color: theme.colorScheme.primary,
                                            fontWeight: FontWeight.w600,
                                            fontSize: 13,
                                          ),
                                        ),
                                        const SizedBox(height: 4),
                                        Text(
                                          daysLeft <= 0 ? 'Hari ini' : '$daysLeft hari lagi',
                                          style: TextStyle(
                                            fontSize: 11,
                                            fontWeight: FontWeight.bold,
                                            color: daysLeft <= 2 ? Colors.red : Colors.grey.shade700,
                                          ),
                                        ),
                                      ],
                                    ),
                                  );
                                },
                              ),
                            ),
                            const SizedBox(height: 16),
                          ],

                          // Visualisasi Pengeluaran per Kategori
                          CategorySummaryCard(
                            categoryBreakdown: subProvider.categoryBreakdown,
                            totalExpense: subProvider.totalMonthlyExpense,
                          ),

                          const SizedBox(height: 20),

                          // Section 2: Search Bar & Sorting Header
                          Row(
                            children: [
                              Expanded(
                                child: TextField(
                                  controller: _searchController,
                                  onChanged: _onSearchChanged,
                                  decoration: InputDecoration(
                                    hintText: 'Cari langganan...',
                                    prefixIcon: const Icon(Icons.search),
                                    suffixIcon: _searchController.text.isNotEmpty
                                        ? IconButton(
                                            icon: const Icon(Icons.clear),
                                            onPressed: () {
                                              _searchController.clear();
                                              _onSearchChanged('');
                                            },
                                          )
                                        : null,
                                    contentPadding: const EdgeInsets.symmetric(vertical: 0, horizontal: 16),
                                    border: OutlineInputBorder(
                                      borderRadius: BorderRadius.circular(12),
                                    ),
                                  ),
                                ),
                              ),
                              const SizedBox(width: 8),

                              // Menu Sorting Dropdown
                              PopupMenuButton<SortOption>(
                                initialValue: subProvider.sortOption,
                                icon: const Icon(Icons.sort_rounded),
                                tooltip: 'Urutkan Langganan',
                                onSelected: (option) {
                                  subProvider.setSortOption(option);
                                },
                                itemBuilder: (context) => [
                                  const PopupMenuItem(
                                    value: SortOption.closestDue,
                                    child: Row(
                                      children: [
                                        Icon(Icons.access_time, size: 20),
                                        SizedBox(width: 8),
                                        Text('Jatuh Tempo Terdekat'),
                                      ],
                                    ),
                                  ),
                                  const PopupMenuItem(
                                    value: SortOption.highestCost,
                                    child: Row(
                                      children: [
                                        Icon(Icons.arrow_downward_rounded, size: 20),
                                        SizedBox(width: 8),
                                        Text('Biaya Tertinggi'),
                                      ],
                                    ),
                                  ),
                                  const PopupMenuItem(
                                    value: SortOption.nameAZ,
                                    child: Row(
                                      children: [
                                        Icon(Icons.sort_by_alpha, size: 20),
                                        SizedBox(width: 8),
                                        Text('Nama A-Z'),
                                      ],
                                    ),
                                  ),
                                ],
                              ),
                            ],
                          ),
                          const SizedBox(height: 12),

                          // Chips Filter Kategori
                          SingleChildScrollView(
                            scrollDirection: Axis.horizontal,
                            child: Row(
                              children: _categories.map((cat) {
                                final isSelected = subProvider.selectedCategory == cat;
                                return Padding(
                                  padding: const EdgeInsets.only(right: 8.0),
                                  child: FilterChip(
                                    label: Text(cat),
                                    selected: isSelected,
                                    onSelected: (selected) {
                                      subProvider.setCategoryFilter(cat);
                                    },
                                    selectedColor: theme.colorScheme.primaryContainer,
                                    checkmarkColor: theme.colorScheme.primary,
                                  ),
                                );
                              }).toList(),
                            ),
                          ),
                          const SizedBox(height: 8),
                        ],
                      ),
                    ),
                  ),

                  // Section 3: List Langganan (SliverList)
                  subProvider.filteredSubscriptions.isEmpty
                      ? SliverFillRemaining(
                          hasScrollBody: false,
                          child: Center(
                            child: Column(
                              mainAxisAlignment: MainAxisAlignment.center,
                              children: [
                                Icon(
                                  Icons.search_off_rounded,
                                  size: 64,
                                  color: Colors.grey.shade400,
                                ),
                                const SizedBox(height: 12),
                                Text(
                                  'Tidak ada langganan ditemukan.',
                                  style: theme.textTheme.titleMedium?.copyWith(
                                    color: Colors.grey.shade600,
                                  ),
                                ),
                                const SizedBox(height: 4),
                                const Text(
                                  'Coba ubah kata kunci pencarian atau filter kategori.',
                                  style: TextStyle(color: Colors.grey, fontSize: 12),
                                ),
                              ],
                            ),
                          ),
                        )
                      : SliverList(
                          delegate: SliverChildBuilderDelegate(
                            (context, index) {
                              final sub = subProvider.filteredSubscriptions[index];
                              return Dismissible(
                                key: Key('sub_${sub.id}'),
                                direction: DismissDirection.endToStart,
                                background: Container(
                                  alignment: Alignment.centerRight,
                                  padding: const EdgeInsets.only(right: 20),
                                  margin: const EdgeInsets.symmetric(vertical: 6, horizontal: 12),
                                  decoration: BoxDecoration(
                                    color: Colors.redAccent,
                                    borderRadius: BorderRadius.circular(16),
                                  ),
                                  child: const Row(
                                    mainAxisAlignment: MainAxisAlignment.end,
                                    children: [
                                      Icon(Icons.delete_outline, color: Colors.white, size: 28),
                                      SizedBox(width: 8),
                                      Text(
                                        'Hapus',
                                        style: TextStyle(
                                          color: Colors.white,
                                          fontWeight: FontWeight.bold,
                                        ),
                                      ),
                                    ],
                                  ),
                                ),
                                confirmDismiss: (direction) async {
                                  _confirmDelete(sub);
                                  return false; // Penanganan hapus via dialog konfirmasi
                                },
                                child: SubscriptionCard(
                                  subscription: sub,
                                  onTap: () {
                                    Navigator.of(context).push(
                                      MaterialPageRoute(
                                        builder: (_) => SubscriptionDetailScreen(subscriptionId: sub.id!),
                                      ),
                                    );
                                  },
                                ),
                              );
                            },
                            childCount: subProvider.filteredSubscriptions.length,
                          ),
                        ),
                  const SliverToBoxAdapter(child: SizedBox(height: 80)),
                ],
              ),
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () {
          Navigator.of(context).push(
            MaterialPageRoute(builder: (_) => const SubscriptionFormScreen()),
          );
        },
        icon: const Icon(Icons.add),
        label: const Text('Tambah Langganan'),
      ),
    );
  }
}
