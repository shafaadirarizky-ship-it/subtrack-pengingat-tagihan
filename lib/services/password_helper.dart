import 'dart:convert';
import 'dart:math';
import 'package:crypto/crypto.dart';

class PasswordHelper {
  /// Generate random salt sepanjang 16 karakter
  static String generateSalt([int length = 16]) {
    final random = Random.secure();
    final values = List<int>.generate(length, (i) => random.nextInt(256));
    return base64Url.encode(values);
  }

  /// Hash password menggunakan SHA-256 dengan gabungan password + salt
  static String hashPassword(String password, String salt) {
    final bytes = utf8.encode(password + salt);
    final digest = sha256.convert(bytes);
    return digest.toString();
  }

  /// Verifikasi apakah password input cocok dengan hash & salt tersimpan
  static bool verifyPassword(String inputPassword, String storedHash, String storedSalt) {
    final hashInput = hashPassword(inputPassword, storedSalt);
    return hashInput == storedHash;
  }
}
