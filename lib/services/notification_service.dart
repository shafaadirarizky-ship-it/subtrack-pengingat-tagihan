import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:timezone/data/latest_all.dart' as tz;
import 'package:timezone/timezone.dart' as tz;
import 'package:flutter_timezone/flutter_timezone.dart';
import '../models/subscription_model.dart';
import '../utils/currency_formatter.dart';

class NotificationService {
  static final NotificationService _instance = NotificationService._internal();
  factory NotificationService() => _instance;
  NotificationService._internal();

  final FlutterLocalNotificationsPlugin _notificationsPlugin = FlutterLocalNotificationsPlugin();

  bool _isInitialized = false;

  /// Inisialisasi notifikasi lokal dan konfigurasi timezone
  Future<void> init() async {
    if (_isInitialized) return;

    // Inisialisasi Timezone
    tz.initializeTimeZones();
    try {
      final String currentTimeZone = await FlutterTimezone.getLocalTimezone();
      tz.setLocalLocation(tz.getLocation(currentTimeZone));
    } catch (e) {
      // Fallback ke Asia/Jakarta jika timezone perangkat gagal dibaca
      tz.setLocalLocation(tz.getLocation('Asia/Jakarta'));
    }

    // Konfigurasi Android
    const AndroidInitializationSettings initializationSettingsAndroid =
        AndroidInitializationSettings('@mipmap/ic_launcher');

    // Konfigurasi iOS (Darwin)
    const DarwinInitializationSettings initializationSettingsDarwin =
        DarwinInitializationSettings(
      requestAlertPermission: true,
      requestBadgePermission: true,
      requestSoundPermission: true,
    );

    const InitializationSettings initializationSettings = InitializationSettings(
      android: initializationSettingsAndroid,
      iOS: initializationSettingsDarwin,
    );

    await _notificationsPlugin.initialize(
      initializationSettings,
      onDidReceiveNotificationResponse: (NotificationResponse details) {
        // Callback saat notifikasi diklik
      },
    );

    _isInitialized = true;
  }

  /// Meminta izin notifikasi (diperlukan untuk Android 13+)
  Future<bool> requestPermissions() async {
    final androidPlugin = _notificationsPlugin
        .resolvePlatformSpecificImplementation<AndroidFlutterLocalNotificationsPlugin>();
    if (androidPlugin != null) {
      final granted = await androidPlugin.requestNotificationsPermission();
      await androidPlugin.requestExactAlarmsPermission();
      return granted ?? false;
    }
    return true;
  }

  /// Detail saluran notifikasi Android
  NotificationDetails _notificationDetails() {
    return const NotificationDetails(
      android: AndroidNotificationDetails(
        'subtrack_reminders',
        'Pengingat Tagihan SubTrack',
        channelDescription: 'Notifikasi pengingat untuk pembayaran langganan digital',
        importance: Importance.max,
        priority: Priority.high,
        icon: '@mipmap/ic_launcher',
      ),
      iOS: DarwinNotificationDetails(
        presentAlert: true,
        presentBadge: true,
        presentSound: true,
      ),
    );
  }

  /// Jadwalkan notifikasi untuk 1 hari dan/atau 2 hari sebelum tanggal tagihan
  Future<void> scheduleSubscriptionNotifications({
    required Subscription subscription,
    bool notify1DayBefore = true,
    bool notify2DaysBefore = true,
  }) async {
    if (!subscription.isActive) {
      await cancelSubscriptionNotifications(subscription.id!);
      return;
    }

    final formattedCost = CurrencyFormatter.formatRupiah(subscription.cost);

    // Pengingat 2 Hari Sebelum Tagihan
    if (notify2DaysBefore) {
      final scheduledDate2Days = subscription.nextBillingDate.subtract(const Duration(days: 2));
      final notificationTime2Days = DateTime(
        scheduledDate2Days.year,
        scheduledDate2Days.month,
        scheduledDate2Days.day,
        9, 0, 0, // Jam 09.00 pagi
      );

      if (notificationTime2Days.isAfter(DateTime.now())) {
        final notificationId = (subscription.id! * 10) + 2;
        await _notificationsPlugin.zonedSchedule(
          notificationId,
          'Pengingat Tagihan: ${subscription.name}',
          '${subscription.name} akan ditagih $formattedCost dalam 2 hari lagi. Batalkan sekarang jika tidak ingin lanjut.',
          tz.TZDateTime.from(notificationTime2Days, tz.local),
          _notificationDetails(),
          androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
          uiLocalNotificationDateInterpretation:
              UILocalNotificationDateInterpretation.absoluteTime,
        );
      }
    }

    // Pengingat 1 Hari Sebelum Tagihan (H-1)
    if (notify1DayBefore) {
      final scheduledDate1Day = subscription.nextBillingDate.subtract(const Duration(days: 1));
      final notificationTime1Day = DateTime(
        scheduledDate1Day.year,
        scheduledDate1Day.month,
        scheduledDate1Day.day,
        9, 0, 0, // Jam 09.00 pagi
      );

      if (notificationTime1Day.isAfter(DateTime.now())) {
        final notificationId = (subscription.id! * 10) + 1;
        await _notificationsPlugin.zonedSchedule(
          notificationId,
          'Tagihan Besok: ${subscription.name}',
          '${subscription.name} akan ditagih $formattedCost besok. Batalkan sekarang jika tidak ingin lanjut.',
          tz.TZDateTime.from(notificationTime1Day, tz.local),
          androidScheduleMode: AndroidScheduleMode.exactAllowWhileIdle,
          uiLocalNotificationDateInterpretation:
              UILocalNotificationDateInterpretation.absoluteTime,
          _notificationDetails(),
        );
      }
    }
  }

  /// Batalkan semua notifikasi untuk langganan tertentu
  Future<void> cancelSubscriptionNotifications(int subscriptionId) async {
    await _notificationsPlugin.cancel((subscriptionId * 10) + 1);
    await _notificationsPlugin.cancel((subscriptionId * 10) + 2);
  }

  /// Tampilkan notifikasi instan untuk fitur "Tes Notifikasi" saat demo UAS
  Future<void> showTestNotification() async {
    await _notificationsPlugin.show(
      99999,
      '🔔 Tes Notifikasi SubTrack (Demo UAS)',
      'Notifikasi pengingat tagihan berfungsi dengan baik! Netflix (Rp 186.000) akan ditagih besok.',
      _notificationDetails(),
    );
  }

  /// Batalkan seluruh notifikasi terjadwal
  Future<void> cancelAllNotifications() async {
    await _notificationsPlugin.cancelAll();
  }
}
