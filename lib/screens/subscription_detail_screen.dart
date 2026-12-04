import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/subscription_model.dart';
import '../providers/auth_provider.dart';
import '../providers/subscription_provider.dart';
import '../utils/currency_formatter.dart';
import '../utils/date_formatter.dart';
import 'subscription_form_screen.dart';

class SubscriptionDetailScreen extends StatelessWidget {
  final int subscriptionId;

  const SubscriptionDetailScreen({super.key, required this.subscriptionId});

  void _confirmDelete(BuildContext context, Subscription sub) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Hapus Langganan?'),
        content: Text('Apakah Anda yakin ingin menghapus langganan "${sub.name}"?'),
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
              await subProvider.deleteSubscription(sub.id!, authProvider.currentUser!.id!);
              if (context.mounted) {
                Navigator.of(context).pop(); // Kemballi ke beranda
                ScaffoldMessenger.of(context).showSnackBar(
                  SnackBar(content: Text('Langganan "${sub.name}" dihapus.')),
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
    final subProvider = Provider.of<SubscriptionProvider>(context);
    final authProvider = Provider.of<AuthProvider>(context);

    // Cari objek subscription di provider
    final subscriptionList = subProvider.allSubscriptions.where((s) => s.id == subscriptionId).toList();

    if (subscriptionList.isEmpty) {
      return Scaffold(
        appBar: AppBar(title: const Text('Detail Langganan')),
        body: const Center(child: Text('Data langganan tidak ditemukan.')),
      );
    }

    final sub = subscriptionList.first;
    final remainingDays = DateFormatter.getRemainingDays(sub.nextBillingDate);

    return Scaffold(
      appBar: AppBar(
        title: Text(sub.name),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit_outlined),
            tooltip: 'Edit Langganan',
            onPressed: () {
              Navigator.of(context).push(
                MaterialPageRoute(
                  builder: (_) => SubscriptionFormScreen(subscriptionToEdit: sub),
                ),
              );
            },
          ),
          IconButton(
            icon: const Icon(Icons.delete_outline, color: Colors.redAccent),
            tooltip: 'Hapus',
            onPressed: () => _confirmDelete(context, sub),
          ),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Card Utama Biaya & Status
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(24.0),
              decoration: BoxDecoration(
                color: theme.colorScheme.primaryContainer,
                borderRadius: BorderRadius.circular(20),
              ),
              child: Column(
                children: [
                  Text(
                    sub.name,
                    style: theme.textTheme.headlineSmall?.copyWith(
                      fontWeight: FontWeight.bold,
                      color: theme.colorScheme.onPrimaryContainer,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    CurrencyFormatter.formatRupiah(sub.cost),
                    style: theme.textTheme.headlineMedium?.copyWith(
                      fontWeight: FontWeight.extrabold,
                      color: theme.colorScheme.primary,
                    ),
                  ),
                  Text(
                    'Per ${sub.billingCycle}',
                    style: theme.textTheme.bodyMedium?.copyWith(
                      color: theme.colorScheme.onPrimaryContainer.withAlpha(180),
                    ),
                  ),
                  const SizedBox(height: 16),
                  Container(
                    padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6),
                    decoration: BoxDecoration(
                      color: sub.isActive ? Colors.green.shade100 : Colors.red.shade100,
                      borderRadius: BorderRadius.circular(20),
                    ),
                    child: Text(
                      sub.isActive
                          ? 'STATUS: AKTIF (${remainingDays <= 0 ? 'Tagihan Hari Ini' : '$remainingDays hari lagi'})'
                          : 'STATUS: NONAKTIF',
                      style: TextStyle(
                        fontWeight: FontWeight.bold,
                        color: sub.isActive ? Colors.green.shade900 : Colors.red.shade900,
                        fontSize: 12,
                      ),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 24),

            // Item Rincian Detail
            Text(
              'Informasi Detail',
              style: theme.textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 12),

            _buildDetailTile(
              context: context,
              icon: Icons.calendar_month_outlined,
              label: 'Tanggal Tagihan Berikutnya',
              value: DateFormatter.formatDateIndonesian(sub.nextBillingDate),
            ),
            _buildDetailTile(
              context: context,
              icon: Icons.repeat_outlined,
              label: 'Siklus Pembayaran',
              value: sub.billingCycle,
            ),
            _buildDetailTile(
              context: context,
              icon: Icons.category_outlined,
              label: 'Kategori',
              value: sub.category,
            ),
            _buildDetailTile(
              context: context,
              icon: Icons.payment_outlined,
              label: 'Metode Pembayaran',
              value: sub.paymentMethod,
            ),
            _buildDetailTile(
              context: context,
              icon: Icons.notes_outlined,
              label: 'Catatan',
              value: sub.notes ?? '-',
            ),
            const SizedBox(height: 24),

            // Switch Toggle Status Aktif/Nonaktif
            SwitchListTile(
              title: const Text('Aktifkan Notifikasi & Tagihan'),
              subtitle: const Text('Matikan jika Anda sudah membatalkan langganan ini.'),
              value: sub.isActive,
              onChanged: (val) {
                subProvider.toggleActiveStatus(sub.id!, authProvider.currentUser!.id!, val);
              },
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildDetailTile({
    required BuildContext context,
    required IconData icon,
    required String label,
    required String value,
  }) {
    final theme = Theme.of(context);
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 8.0),
      child: Row(
        children: [
          Icon(icon, color: theme.colorScheme.primary, size: 24),
          const SizedBox(width: 16),
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(label, style: theme.textTheme.bodySmall?.copyWith(color: Colors.grey)),
              const SizedBox(height: 2),
              Text(
                value,
                style: theme.textTheme.bodyLarge?.copyWith(fontWeight: FontWeight.w600),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
