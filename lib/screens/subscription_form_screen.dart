import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../models/subscription_model.dart';
import '../providers/auth_provider.dart';
import '../providers/subscription_provider.dart';
import '../utils/date_formatter.dart';

class SubscriptionFormScreen extends StatefulWidget {
  final Subscription? subscriptionToEdit;

  const SubscriptionFormScreen({super.key, this.subscriptionToEdit});

  @override
  State<SubscriptionFormScreen> createState() => _SubscriptionFormScreenState();
}

class _SubscriptionFormScreenState extends State<SubscriptionFormScreen> {
  final _formKey = GlobalKey<FormState>();

  late TextEditingController _nameController;
  late TextEditingController _costController;
  late TextEditingController _notesController;

  late String _selectedCycle;
  late String _selectedCategory;
  late String _selectedPaymentMethod;
  late DateTime _selectedNextDate;
  late bool _isActive;

  final List<String> _billingCycles = ['Mingguan', 'Bulanan', 'Triwulan', 'Tahunan'];
  final List<String> _categories = ['Hiburan', 'Edukasi', 'Utilitas', 'Software', 'Lainnya'];
  final List<String> _paymentMethods = [
    'Kartu Kredit',
    'Debit',
    'E-Wallet',
    'Transfer Bank',
    'Pulsa',
    'Lainnya',
  ];

  @override
  void initState() {
    super.initState();
    final editSub = widget.subscriptionToEdit;

    _nameController = TextEditingController(text: editSub?.name ?? '');
    _costController = TextEditingController(
      text: editSub != null ? editSub.cost.toStringAsFixed(0) : '',
    );
    _notesController = TextEditingController(text: editSub?.notes ?? '');

    _selectedCycle = editSub?.billingCycle ?? 'Bulanan';
    _selectedCategory = editSub?.category ?? 'Hiburan';
    _selectedPaymentMethod = editSub?.paymentMethod ?? 'Kartu Kredit';
    _selectedNextDate = editSub?.nextBillingDate ?? DateTime.now().add(const Duration(days: 30));
    _isActive = editSub?.isActive ?? true;
  }

  @override
  void dispose() {
    _nameController.dispose();
    _costController.dispose();
    _notesController.dispose();
    super.dispose();
  }

  Future<void> _pickNextBillingDate() async {
    final pickedDate = await showDatePicker(
      context: context,
      initialDate: _selectedNextDate,
      firstDate: DateTime.now().subtract(const Duration(days: 365)),
      lastDate: DateTime.now().add(const Duration(days: 365 * 5)),
    );

    if (pickedDate != null) {
      setState(() {
        _selectedNextDate = pickedDate;
      });
    }
  }

  void _saveForm() async {
    if (!_formKey.currentState!.validate()) return;

    final authProvider = Provider.of<AuthProvider>(context, listen: false);
    final subProvider = Provider.of<SubscriptionProvider>(context, listen: false);

    final double cost = double.tryParse(_costController.text.trim()) ?? 0.0;
    final isEditing = widget.subscriptionToEdit != null;

    final newOrUpdatedSub = Subscription(
      id: widget.subscriptionToEdit?.id,
      userId: authProvider.currentUser!.id!,
      name: _nameController.text.trim(),
      cost: cost,
      billingCycle: _selectedCycle,
      nextBillingDate: _selectedNextDate,
      category: _selectedCategory,
      paymentMethod: _selectedPaymentMethod,
      notes: _notesController.text.trim().isEmpty ? null : _notesController.text.trim(),
      isActive: _isActive,
    );

    bool success;
    if (isEditing) {
      success = await subProvider.updateSubscription(newOrUpdatedSub);
    } else {
      success = await subProvider.addSubscription(newOrUpdatedSub);
    }

    if (!mounted) return;

    if (success) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(
            isEditing
                ? 'Langganan "${newOrUpdatedSub.name}" berhasil diperbarui!'
                : 'Langganan "${newOrUpdatedSub.name}" berhasil ditambahkan!',
          ),
        ),
      );
      Navigator.of(context).pop();
    } else {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text(subProvider.errorMessage ?? 'Gagal menyimpan data.'),
          backgroundColor: Colors.redAccent,
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final isEditing = widget.subscriptionToEdit != null;

    return Scaffold(
      appBar: AppBar(
        title: Text(isEditing ? 'Edit Langganan' : 'Tambah Langganan Baru'),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(20.0),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              // Field Nama Layanan
              TextFormField(
                controller: _nameController,
                textCapitalization: TextCapitalization.words,
                decoration: InputDecoration(
                  labelText: 'Nama Layanan / Aplikasi *',
                  hintText: 'Contoh: Netflix, Spotify, Indihome',
                  prefixIcon: const Icon(Icons.subscriptions_outlined),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                validator: (val) {
                  if (val == null || val.trim().isEmpty) {
                    return 'Nama layanan wajib diisi.';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Field Biaya Langganan
              TextFormField(
                controller: _costController,
                keyboardType: TextInputType.number,
                decoration: InputDecoration(
                  labelText: 'Biaya Langganan (Rp) *',
                  hintText: '186000',
                  prefixIcon: const Icon(Icons.attach_money_outlined),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                validator: (val) {
                  if (val == null || val.trim().isEmpty) {
                    return 'Biaya wajib diisi.';
                  }
                  final number = double.tryParse(val.trim());
                  if (number == null || number <= 0) {
                    return 'Masukkan nominal biaya yang valid.';
                  }
                  return null;
                },
              ),
              const SizedBox(height: 16),

              // Dropdown Siklus Tagihan
              DropdownButtonFormField<String>(
                value: _selectedCycle,
                decoration: InputDecoration(
                  labelText: 'Siklus Pembayaran *',
                  prefixIcon: const Icon(Icons.repeat),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                items: _billingCycles.map((cycle) {
                  return DropdownMenuItem(value: cycle, child: Text(cycle));
                }).toList(),
                onChanged: (val) {
                  if (val != null) setState(() => _selectedCycle = val);
                },
              ),
              const SizedBox(height: 16),

              // Date Picker Tanggal Tagihan Berikutnya
              InkWell(
                onTap: _pickNextBillingDate,
                borderRadius: BorderRadius.circular(12),
                child: InputDecorator(
                  decoration: InputDecoration(
                    labelText: 'Tanggal Tagihan Berikutnya *',
                    prefixIcon: const Icon(Icons.calendar_month_outlined),
                    border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        DateFormatter.formatDateIndonesian(_selectedNextDate),
                        style: theme.textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w600),
                      ),
                      const Icon(Icons.arrow_drop_down),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),

              // Dropdown Kategori
              DropdownButtonFormField<String>(
                value: _selectedCategory,
                decoration: InputDecoration(
                  labelText: 'Kategori *',
                  prefixIcon: const Icon(Icons.category_outlined),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                items: _categories.map((cat) {
                  return DropdownMenuItem(value: cat, child: Text(cat));
                }).toList(),
                onChanged: (val) {
                  if (val != null) setState(() => _selectedCategory = val);
                },
              ),
              const SizedBox(height: 16),

              // Dropdown Metode Pembayaran
              DropdownButtonFormField<String>(
                value: _selectedPaymentMethod,
                decoration: InputDecoration(
                  labelText: 'Metode Pembayaran *',
                  prefixIcon: const Icon(Icons.payment_outlined),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
                items: _paymentMethods.map((method) {
                  return DropdownMenuItem(value: method, child: Text(method));
                }).toList(),
                onChanged: (val) {
                  if (val != null) setState(() => _selectedPaymentMethod = val);
                },
              ),
              const SizedBox(height: 16),

              // Field Catatan (Opsional)
              TextFormField(
                controller: _notesController,
                maxLines: 2,
                decoration: InputDecoration(
                  labelText: 'Catatan (Opsional)',
                  hintText: 'Contoh: Paket Family 4 orang',
                  prefixIcon: const Icon(Icons.note_alt_outlined),
                  border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                ),
              ),
              const SizedBox(height: 16),

              // Switch Status Aktif
              SwitchListTile(
                title: const Text('Status Langganan Aktif'),
                subtitle: const Text('Notifikasi pengingat hanya dikirim jika aktif.'),
                value: _isActive,
                onChanged: (val) {
                  setState(() => _isActive = val);
                },
                contentPadding: EdgeInsets.zero,
              ),
              const SizedBox(height: 24),

              // Tombol Simpan
              ElevatedButton(
                onPressed: _saveForm,
                style: ElevatedButton.styleFrom(
                  padding: const EdgeInsets.symmetric(vertical: 16),
                  shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                  backgroundColor: theme.colorScheme.primary,
                  foregroundColor: theme.colorScheme.onPrimary,
                ),
                child: Text(
                  isEditing ? 'Simpan Perubahan' : 'Tambah Langganan',
                  style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
