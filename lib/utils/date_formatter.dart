import 'package:intl/intl.dart';

class DateFormatter {
  /// Format DateTime ke tampilan bahasa Indonesia (contoh: "15 Mei 2024")
  static String formatDateIndonesian(DateTime date) {
    try {
      final formatter = DateFormat('dd MMMM yyyy', 'id_ID');
      return formatter.format(date);
    } catch (_) {
      // Fallback jika locale id_ID belum dimuat
      final months = [
        '', 'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
        'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'
      ];
      return '${date.day} ${months[date.month]} ${date.year}';
    }
  }

  /// Format DateTime ke ISO String untuk disimpan di SQLite (yyyy-MM-dd)
  static String toSqliteDate(DateTime date) {
    return DateFormat('yyyy-MM-dd').format(date);
  }

  /// Parse string SQLite (yyyy-MM-dd) ke DateTime
  static DateTime parseSqliteDate(String dateStr) {
    return DateTime.parse(dateStr);
  }

  /// Hitung sisa hari dari hari ini menuju tanggal jatuh tempo
  static int getRemainingDays(DateTime billingDate) {
    final now = DateTime.now();
    final today = DateTime(now.year, now.month, now.day);
    final target = DateTime(billingDate.year, billingDate.month, billingDate.day);
    return target.difference(today).inDays;
  }

  /// Hitung otomatis tanggal tagihan berikutnya berdasarkan siklus tagihan
  /// Siklus: 'Mingguan', 'Bulanan', 'Triwulan', 'Tahunan'
  static DateTime calculateNextBillingDate(DateTime currentDate, String cycle) {
    final now = DateTime.now();
    final today = DateTime(now.year, now.month, now.day);
    DateTime nextDate = currentDate;

    // Jika tanggal tagihan sudah lewat dari hari ini, terus tambahkan siklus hingga >= hari ini
    while (nextDate.isBefore(today)) {
      switch (cycle) {
        case 'Mingguan':
          nextDate = nextDate.add(const Duration(days: 7));
          break;
        case 'Bulanan':
          nextDate = DateTime(nextDate.year, nextDate.month + 1, nextDate.day);
          break;
        case 'Triwulan':
          nextDate = DateTime(nextDate.year, nextDate.month + 3, nextDate.day);
          break;
        case 'Tahunan':
          nextDate = DateTime(nextDate.year + 1, nextDate.month, nextDate.day);
          break;
        default:
          nextDate = DateTime(nextDate.year, nextDate.month + 1, nextDate.day);
      }
    }
    return nextDate;
  }
}
