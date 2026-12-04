import 'package:flutter/material.dart';
import '../utils/currency_formatter.dart';

class CategorySummaryCard extends StatelessWidget {
  final Map<String, double> categoryBreakdown;
  final double totalExpense;

  const CategorySummaryCard({
    super.key,
    required this.categoryBreakdown,
    required this.totalExpense,
  });

  Color _getCategoryColor(String category) {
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
        return Colors.orange;
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    if (categoryBreakdown.isEmpty || totalExpense <= 0) {
      return const SizedBox.shrink();
    }

    return Card(
      elevation: 1.5,
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Icon(Icons.pie_chart_outline, color: theme.colorScheme.primary),
                const SizedBox(width: 8),
                Text(
                  'Pengeluaran per Kategori (Bulanan)',
                  style: theme.textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold),
                ),
              ],
            ),
            const SizedBox(height: 16),

            // Bar gabungan visualisasi persentase
            ClipRRect(
              borderRadius: BorderRadius.circular(8),
              child: SizedBox(
                height: 12,
                child: Row(
                  children: categoryBreakdown.entries.map((entry) {
                    final percentage = entry.value / totalExpense;
                    return Expanded(
                      flex: (percentage * 100).round().clamp(1, 100),
                      child: Container(
                        color: _getCategoryColor(entry.key),
                      ),
                    );
                  }).toList(),
                ),
              ),
            ),
            const SizedBox(height: 16),

            // Item per Kategori
            Column(
              children: categoryBreakdown.entries.map((entry) {
                final percentage = (entry.value / totalExpense * 100).toStringAsFixed(1);
                final color = _getCategoryColor(entry.key);
                return Padding(
                  padding: const EdgeInsets.symmetric(vertical: 4.0),
                  child: Row(
                    children: [
                      Container(
                        width: 12,
                        height: 12,
                        decoration: BoxDecoration(
                          color: color,
                          shape: BoxShape.circle,
                        ),
                      ),
                      const SizedBox(width: 8),
                      Text(entry.key, style: theme.textTheme.bodyMedium),
                      const Spacer(),
                      Text(
                        '${CurrencyFormatter.formatRupiah(entry.value)} ($percentage%)',
                        style: theme.textTheme.bodyMedium?.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ],
                  ),
                );
              }).toList(),
            ),
          ],
        ),
      ),
    );
  }
}
