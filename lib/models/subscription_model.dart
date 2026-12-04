import '../utils/date_formatter.dart';

class Subscription {
  final int? id;
  final int userId;
  final String name;
  final double cost;
  final String billingCycle; // Mingguan, Bulanan, Triwulan, Tahunan
  final DateTime nextBillingDate;
  final String category; // Hiburan, Edukasi, Utilitas, Software, Lainnya
  final String paymentMethod; // Kartu Kredit, Debit, E-Wallet, Transfer Bank, Pulsa, Lainnya
  final String? notes;
  final bool isActive;

  Subscription({
    this.id,
    required this.userId,
    required this.name,
    required this.cost,
    required this.billingCycle,
    required this.nextBillingDate,
    required this.category,
    required this.paymentMethod,
    this.notes,
    this.isActive = true,
  });

  /// Konversi dari Map (SQLite) ke Object Subscription
  factory Subscription.fromMap(Map<String, dynamic> map) {
    return Subscription(
      id: map['id'] as int?,
      userId: map['user_id'] as int,
      name: map['name'] as String,
      cost: (map['cost'] as num).toDouble(),
      billingCycle: map['billing_cycle'] as String,
      nextBillingDate: DateFormatter.parseSqliteDate(map['next_billing_date'] as String),
      category: map['category'] as String,
      paymentMethod: map['payment_method'] as String,
      notes: map['notes'] as String?,
      isActive: (map['is_active'] as int) == 1,
    );
  }

  /// Konversi Object Subscription ke Map untuk disimpan di SQLite
  Map<String, dynamic> toMap() {
    return {
      if (id != null) 'id': id,
      'user_id': userId,
      'name': name,
      'cost': cost,
      'billing_cycle': billingCycle,
      'next_billing_date': DateFormatter.toSqliteDate(nextBillingDate),
      'category': category,
      'payment_method': paymentMethod,
      'notes': notes,
      'is_active': isActive ? 1 : 0,
    };
  }

  /// Copy with untuk memudahkan update objek secara imutabel
  Subscription copyWith({
    int? id,
    int? userId,
    String? name,
    double? cost,
    String? billingCycle,
    DateTime? nextBillingDate,
    String? category,
    String? paymentMethod,
    String? notes,
    bool? isActive,
  }) {
    return Subscription(
      id: id ?? this.id,
      userId: userId ?? this.userId,
      name: name ?? this.name,
      cost: cost ?? this.cost,
      billingCycle: billingCycle ?? this.billingCycle,
      nextBillingDate: nextBillingDate ?? this.nextBillingDate,
      category: category ?? this.category,
      paymentMethod: paymentMethod ?? this.paymentMethod,
      notes: notes ?? this.notes,
      isActive: isActive ?? this.isActive,
    );
  }
}
