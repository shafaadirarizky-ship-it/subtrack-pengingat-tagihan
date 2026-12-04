import 'package:flutter/material.dart';
import '../models/subscription_model.dart';
import '../utils/currency_formatter.dart';
import '../utils/date_formatter.dart';

class SubscriptionCard extends StatelessWidget {
  final Subscription subscription;
  final VoidCallback onTap;
  final Function(bool)? onToggleActive;

  const SubscriptionCard({
    super.key,
    required this.subscription,
    required this.onTap,
    this.onToggleActive,
  });

  /// Mengambil Ikon Kategori
  IconData _getCategoryIcon(String category) {
    switch (category) {
      case 'Hiburan':
        return Icons.movie_outlined;
      case 'Edukasi':
        return Icons.school_outlined;
      case 'Utilitas':
        return Icons.bolt_outlined;
      case 'Software':
        return Icons.code_outlined;
      default:
        return Icons.category_outlined;
    }
  }

  /// Mengambil Warna Badge Kategori
  Color _getCategoryColor(String category, BuildContext context) {
    switch (category) {
      case 'Hiburan':
        return Colors.purple;
      case 'Edukasi':
        return Colors.blue;
      case 'Utilitas':
        return Colors.amber;
      case 'Software':
        return Colors.green;
      default:
        return Colors.grey;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final remainingDays = DateFormatter.getRemainingDays(subscription.nextBillingDate);
    final isUrgent = remainingDays <= 2 && subscription.isActive;

    String daysText;
    if (remainingDays < 0) {
      daysText = 'Tagihan lewat';
    } else if (remainingDays == 0) {
      daysText = 'Hari ini!';
    } else if (remainingDays == 1) {
      daysText = 'Besok';
    } else {
      daysText = '$remainingDays hari lagi';
    }

    return Card(
      margin: const EdgeInsets.symmetric(vertical: 6.0, horizontal: 12.0),
      elevation: 2.0,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16.0),
        side: isUrgent
            ? const BorderSide(color: Colors.redAccent, width: 1.5)
            : BorderSide.none,
      ),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(16.0),
        child: Padding(
          padding: const EdgeInsets.all(14.0),
          child: Row(
            children: [
              // Avatar Ikon Kategori
              CircleAvatar(
                radius: 24,
                backgroundColor: _getCategoryColor(subscription.category, context).withAlpha(40),
                child: Icon(
                  _getCategoryIcon(subscription.category),
                  color: _getCategoryColor(subscription.category, context),
                  size: 26,
                ),
              ),
              const SizedBox(width: 14),

              // Detail Nama & Tanggal
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Flexible(
                          child: Text(
                            subscription.name,
                            style: theme.textTheme.titleMedium?.copyWith(
                              fontWeight: FontWeight.bold,
                              decoration: subscription.isActive
                                  ? TextDecoration.none
                                  : TextDecoration.lineThrough,
                              color: subscription.isActive
                                  ? theme.textTheme.titleMedium?.color
                                  : Colors.grey,
                            ),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                          ),
                        ),
                        if (!subscription.isActive)
                          Container(
                            margin: const EdgeInsets.only(left: 6),
                            padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                            decoration: BoxDecoration(
                              color: Colors.grey.shade300,
                              borderRadius: BorderRadius.circular(4),
                            ),
                            child: const Text(
                              'Nonaktif',
                              style: TextStyle(fontSize: 10, color: Colors.black87),
                            ),
                          ),
                      ],
                    ),
                    const SizedBox(height: 4),
                    Text(
                      'Siklus: ${subscription.billingCycle} • ${subscription.paymentMethod}',
                      style: theme.textTheme.bodySmall?.copyWith(color: Colors.grey.shade600),
                    ),
                    const SizedBox(height: 6),
                    // Badge Sisa Hari
                    Container(
                      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
                      decoration: BoxDecoration(
                        color: isUrgent
                            ? Colors.red.shade100
                            : theme.colorScheme.primaryContainer,
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Text(
                        'Tagihan: ${DateFormatter.formatDateIndonesian(subscription.nextBillingDate)} ($daysText)',
                        style: TextStyle(
                          fontSize: 11,
                          fontWeight: FontWeight.w600,
                          color: isUrgent
                              ? Colors.red.shade900
                              : theme.colorScheme.onPrimaryContainer,
                        ),
                      ),
                    ),
                  ],
                ),
              ),

              const SizedBox(width: 8),

              // Biaya
              Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  Text(
                    CurrencyFormatter.formatRupiah(subscription.cost),
                    style: theme.textTheme.titleMedium?.copyWith(
                      fontWeight: FontWeight.extrabold,
                      color: theme.colorScheme.primary,
                    ),
                  ),
                  Text(
                    '/${subscription.billingCycle.toLowerCase()}',
                    style: theme.textTheme.bodySmall?.copyWith(color: Colors.grey),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}
