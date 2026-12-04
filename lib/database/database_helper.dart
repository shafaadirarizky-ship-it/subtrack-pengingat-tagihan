import 'package:sqflite/sqflite.dart';
import 'package:path/path.dart';
import '../models/user_model.dart';
import '../models/subscription_model.dart';
import '../utils/date_formatter.dart';

class DatabaseHelper {
  static final DatabaseHelper instance = DatabaseHelper._init();
  static Database? _database;

  DatabaseHelper._init();

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDB('subtrack.db');
    return _database!;
  }

  Future<Database> _initDB(String filePath) async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, filePath);

    return await openDatabase(
      path,
      version: 1,
      onCreate: _createDB,
    );
  }

  /// Membuat struktur tabel awal
  Future<void> _createDB(Database db, int version) async {
    // Tabel User
    await db.execute('''
      CREATE TABLE users (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        name TEXT NOT NULL,
        email TEXT UNIQUE NOT NULL,
        password_hash TEXT NOT NULL,
        salt TEXT NOT NULL,
        created_at TEXT NOT NULL
      )
    ''');

    // Tabel Subscriptions dengan FK user_id
    await db.execute('''
      CREATE TABLE subscriptions (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        user_id INTEGER NOT NULL,
        name TEXT NOT NULL,
        cost REAL NOT NULL,
        billing_cycle TEXT NOT NULL,
        next_billing_date TEXT NOT NULL,
        category TEXT NOT NULL,
        payment_method TEXT NOT NULL,
        notes TEXT,
        is_active INTEGER NOT NULL DEFAULT 1,
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
      )
    ''');
  }

  // ==================== METODE USER & AUTENTIKASI ====================

  /// Registrasi pengguna baru. Mengembalikan ID user baru.
  Future<int> registerUser(User user) async {
    final db = await instance.database;
    // Cek apakah email sudah terdaftar
    final existingUser = await getUserByEmail(user.email);
    if (existingUser != null) {
      throw Exception('Email sudah terdaftar. Gunakan email lain.');
    }
    return await db.insert('users', user.toMap());
  }

  /// Cari pengguna berdasarkan email
  Future<User?> getUserByEmail(String email) async {
    final db = await instance.database;
    final maps = await db.query(
      'users',
      where: 'LOWER(email) = ?',
      whereArgs: [email.toLowerCase().trim()],
    );

    if (maps.isNotEmpty) {
      return User.fromMap(maps.first);
    }
    return null;
  }

  /// Cari pengguna berdasarkan ID
  Future<User?> getUserById(int id) async {
    final db = await instance.database;
    final maps = await db.query(
      'users',
      where: 'id = ?',
      whereArgs: [id],
    );

    if (maps.isNotEmpty) {
      return User.fromMap(maps.first);
    }
    return null;
  }

  // ==================== METODE LANGGANAN (ISOLASI DATA PER USER) ====================

  /// Tambah langganan baru (terisolasi per user_id)
  Future<int> insertSubscription(Subscription subscription) async {
    final db = await instance.database;
    return await db.insert('subscriptions', subscription.toMap());
  }

  /// Ambil seluruh langganan berdasarkan user_id (Isolasi Data Wajib)
  /// Sekaligus periksa dan rollover otomatis tanggal tagihan yang telah terlewati.
  Future<List<Subscription>> getSubscriptionsByUserId(int userId) async {
    final db = await instance.database;
    final result = await db.query(
      'subscriptions',
      where: 'user_id = ?',
      whereArgs: [userId],
      orderBy: 'next_billing_date ASC',
    );

    List<Subscription> subscriptions = [];
    final now = DateTime.now();
    final today = DateTime(now.year, now.month, now.day);

    for (var map in result) {
      Subscription sub = Subscription.fromMap(map);

      // Hitung otomatis jika tanggal tagihan sudah lewat
      if (sub.nextBillingDate.isBefore(today)) {
        final newNextDate = DateFormatter.calculateNextBillingDate(
          sub.nextBillingDate,
          sub.billingCycle,
        );
        sub = sub.copyWith(nextBillingDate: newNextDate);

        // Update tanggal baru di database
        await db.update(
          'subscriptions',
          {'next_billing_date': DateFormatter.toSqliteDate(newNextDate)},
          where: 'id = ? AND user_id = ?',
          whereArgs: [sub.id, userId],
        );
      }

      subscriptions.add(sub);
    }

    return subscriptions;
  }

  /// Update data langganan (memastikan user_id sesuai)
  Future<int> updateSubscription(Subscription subscription) async {
    final db = await instance.database;
    return await db.update(
      'subscriptions',
      subscription.toMap(),
      where: 'id = ? AND user_id = ?',
      whereArgs: [subscription.id, subscription.userId],
    );
  }

  /// Hapus langganan berdasarkan ID dan user_id
  Future<int> deleteSubscription(int id, int userId) async {
    final db = await instance.database;
    return await db.delete(
      'subscriptions',
      where: 'id = ? AND user_id = ?',
      whereArgs: [id, userId],
    );
  }

  /// Toggle status aktif/nonaktif langganan
  Future<int> toggleSubscriptionStatus(int id, int userId, bool isActive) async {
    final db = await instance.database;
    return await db.update(
      'subscriptions',
      {'is_active': isActive ? 1 : 0},
      where: 'id = ? AND user_id = ?',
      whereArgs: [id, userId],
    );
  }

  /// Close DB
  Future<void> close() async {
    final db = await instance.database;
    db.close();
  }
}
