import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../providers/auth_provider.dart';
import '../providers/subscription_provider.dart';
import '../providers/theme_provider.dart';
import '../services/notification_service.dart';
import 'login_screen.dart';

class SettingsScreen extends StatelessWidget {
  const SettingsScreen({super.key});

  void _confirmLogout(BuildContext context) {
    showDialog(
      context: context,
      builder: (ctx) => AlertDialog(
        title: const Text('Keluar dari Akun?'),
        content: const Text('Anda perlu login kembali untuk mengakses data langganan Anda.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(ctx).pop(),
            child: const Text('Batal'),
          ),
          TextButton(
            onPressed: () async {
              Navigator.of(ctx).pop();
              final authProvider = Provider.of<AuthProvider>(context, listen: false);
              await authProvider.logout();
              if (context.mounted) {
                Navigator.of(context).pushAndRemoveUntil(
                  MaterialPageRoute(builder: (_) => const LoginScreen()),
                  (route) => false,
                );
              }
            },
            child: const Text('Keluar', style: TextStyle(color: Colors.redAccent)),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final authProvider = Provider.of<AuthProvider>(context);
    final subProvider = Provider.of<SubscriptionProvider>(context);
    final themeProvider = Provider.of<ThemeProvider>(context);
    final user = authProvider.currentUser;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Pengaturan & Profil'),
      ),
      body: ListView(
        padding: const EdgeInsets.all(16.0),
        children: [
          // Profil User
          Card(
            shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
            child: Padding(
              padding: const EdgeInsets.all(16.0),
              child: Row(
                children: [
                  CircleAvatar(
                    radius: 28,
                    backgroundColor: theme.colorScheme.primaryContainer,
                    child: Text(
                      user?.name.isNotEmpty == true ? user!.name[0].toUpperCase() : 'U',
                      style: TextStyle(
                        fontSize: 24,
                        fontWeight: FontWeight.bold,
                        color: theme.colorScheme.primary,
                      ),
                    ),
                  ),
                  const SizedBox(width: 16),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          user?.name ?? 'Pengguna',
                          style: theme.textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold),
                        ),
                        Text(
                          user?.email ?? '-',
                          style: theme.textTheme.bodySmall?.copyWith(color: Colors.grey),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 20),

          // Section 1: Notifikasi
          Text(
            'Pengaturan Notifikasi Tagihan',
            style: theme.textTheme.titleSmall?.copyWith(
              fontWeight: FontWeight.bold,
              color: theme.colorScheme.primary,
            ),
          ),
          const SizedBox(height: 8),
          SwitchListTile(
            title: const Text('Pengingat 1 Hari Sebelum (H-1)'),
            subtitle: const Text('Notifikasi dikirim pada jam 09:00 pagi H-1 tagihan'),
            value: subProvider.notify1DayBefore,
            onChanged: (val) {
              subProvider.setNotificationPreferences(
                notify1Day: val,
                notify2Days: subProvider.notify2DaysBefore,
              );
            },
          ),
          SwitchListTile(
            title: const Text('Pengingat 2 Hari Sebelum (H-2)'),
            subtitle: const Text('Notifikasi dikirim pada jam 09:00 pagi H-2 tagihan'),
            value: subProvider.notify2DaysBefore,
            onChanged: (val) {
              subProvider.setNotificationPreferences(
                notify1Day: subProvider.notify1DayBefore,
                notify2Days: val,
              );
            },
          ),
          const SizedBox(height: 8),

          // Tombol Tes Notifikasi (Untuk Demo Presentasi UAS)
          ListTile(
            leading: const Icon(Icons.notifications_active_outlined, color: Colors.amber),
            title: const Text('Tes Notifikasi Sekarang (Demo UAS)'),
            subtitle: const Text('Kirim notifikasi pengingat instan untuk simulasi demo'),
            trailing: const Icon(Icons.chevron_right),
            onTap: () async {
              await NotificationService().showTestNotification();
              if (context.mounted) {
                ScaffoldMessenger.of(context).showSnackBar(
                  const SnackBar(
                    content: Text('Notifikasi tes berhasil dikirim! Periksa bilah notifikasi HP kamu.'),
                  ),
                );
              }
            },
          ),
          const Divider(height: 32),

          // Section 2: Tampilan & Tema
          Text(
            'Tampilan & Tema',
            style: theme.textTheme.titleSmall?.copyWith(
              fontWeight: FontWeight.bold,
              color: theme.colorScheme.primary,
            ),
          ),
          const SizedBox(height: 8),
          SwitchListTile(
            title: const Text('Mode Gelap (Dark Mode)'),
            subtitle: const Text('Aktifkan tema gelap untuk kenyamanan mata'),
            value: themeProvider.isDarkMode,
            onChanged: (val) {
              themeProvider.toggleTheme(val);
            },
          ),
          const Divider(height: 32),

          // Section 3: Akun & Sesi
          ListTile(
            leading: const Icon(Icons.logout_rounded, color: Colors.redAccent),
            title: const Text(
              'Keluar Akun (Logout)',
              style: TextStyle(color: Colors.redAccent, fontWeight: FontWeight.bold),
            ),
            onTap: () => _confirmLogout(context),
          ),
        ],
      ),
    );
  }
}
