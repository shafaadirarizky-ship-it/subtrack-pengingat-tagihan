import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';
import '../database/database_helper.dart';
import '../models/user_model.dart';
import '../services/password_helper.dart';

class AuthProvider with ChangeNotifier {
  User? _currentUser;
  bool _isLoading = false;
  String? _errorMessage;

  User? get currentUser => _currentUser;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  bool get isAuthenticated => _currentUser != null;

  static const String _keyUserId = 'active_user_id';

  /// Periksa sesi login yang tersimpan di SharedPreferences saat aplikasi dibuka
  Future<bool> checkSession() async {
    _isLoading = true;
    notifyListeners();

    try {
      final prefs = await SharedPreferences.getInstance();
      final int? savedUserId = prefs.getInt(_keyUserId);

      if (savedUserId != null) {
        final user = await DatabaseHelper.instance.getUserById(savedUserId);
        if (user != null) {
          _currentUser = user;
          _isLoading = false;
          notifyListeners();
          return true;
        }
      }
    } catch (e) {
      debugPrint('Gagal memeriksa sesi: $e');
    }

    _currentUser = null;
    _isLoading = false;
    notifyListeners();
    return false;
  }

  /// Proses Registrasi Pengguna Baru
  Future<bool> register({
    required String name,
    required String email,
    required String password,
  }) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      // Validasi Input Sederhana
      if (name.trim().isEmpty || email.trim().isEmpty || password.trim().isEmpty) {
        _errorMessage = 'Semua bidang wajib diisi.';
        _isLoading = false;
        notifyListeners();
        return false;
      }

      if (password.length < 6) {
        _errorMessage = 'Password minimal 6 karakter.';
        _isLoading = false;
        notifyListeners();
        return false;
      }

      // Hashing Password dengan Salt (SHA-256)
      final salt = PasswordHelper.generateSalt();
      final passwordHash = PasswordHelper.hashPassword(password, salt);
      final createdAt = DateTime.now().toIso8601String();

      final newUser = User(
        name: name.trim(),
        email: email.trim().toLowerCase(),
        passwordHash: passwordHash,
        salt: salt,
        createdAt: createdAt,
      );

      final userId = await DatabaseHelper.instance.registerUser(newUser);

      // Otomatis Login setelah Registrasi Berhasil
      _currentUser = User(
        id: userId,
        name: newUser.name,
        email: newUser.email,
        passwordHash: newUser.passwordHash,
        salt: newUser.salt,
        createdAt: newUser.createdAt,
      );

      final prefs = await SharedPreferences.getInstance();
      await prefs.setInt(_keyUserId, userId);

      _isLoading = false;
      notifyListeners();
      return true;
    } catch (e) {
      _errorMessage = e.toString().replaceAll('Exception: ', '');
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Proses Login Pengguna
  Future<bool> login({
    required String email,
    required String password,
  }) async {
    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      if (email.trim().isEmpty || password.trim().isEmpty) {
        _errorMessage = 'Email dan password tidak boleh kosong.';
        _isLoading = false;
        notifyListeners();
        return false;
      }

      final user = await DatabaseHelper.instance.getUserByEmail(email.trim());

      if (user == null) {
        _errorMessage = 'Email tidak ditemukan. Silakan registrasi terlebih dahulu.';
        _isLoading = false;
        notifyListeners();
        return false;
      }

      // Verifikasi Password Hash & Salt
      final isPasswordValid = PasswordHelper.verifyPassword(password, user.passwordHash, user.salt);

      if (!isPasswordValid) {
        _errorMessage = 'Password salah. Silakan coba lagi.';
        _isLoading = false;
        notifyListeners();
        return false;
      }

      _currentUser = user;
      final prefs = await SharedPreferences.getInstance();
      await prefs.setInt(_keyUserId, user.id!);

      _isLoading = false;
      notifyListeners();
      return true;
    } catch (e) {
      _errorMessage = 'Terjadi kesalahan saat login: ${e.toString()}';
      _isLoading = false;
      notifyListeners();
      return false;
    }
  }

  /// Logout & Hapus Sesi Aktivitas User
  Future<void> logout() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_keyUserId);
    _currentUser = null;
    _errorMessage = null;
    notifyListeners();
  }

  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }
}
