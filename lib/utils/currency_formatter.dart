import 'package:intl/intl.dart';

class CurrencyFormatter {
  /// Format angka ke format mata uang Rupiah (contoh: 186000 -> "Rp 186.000")
  static String formatRupiah(double amount) {
    final formatter = NumberFormat.currency(
      locale: 'id_ID',
      symbol: 'Rp ',
      decimalDigits: 0,
    );
    return formatter.format(amount);
  }

  /// Parse string input Rupiah kembali ke angka double
  static double parseRupiah(String input) {
    String cleanInput = input.replaceAll(RegExp(r'[^0-9]'), '');
    if (cleanInput.isEmpty) return 0.0;
    return double.tryParse(cleanInput) ?? 0.0;
  }
}
