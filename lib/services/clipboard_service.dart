import 'package:flutter/services.dart';
import 'dart:async';
import '../data/database_helper.dart';
import '../models/clip.dart';

class ClipboardService {
  final DatabaseHelper _dbHelper = DatabaseHelper.instance;
  Timer? _timer;
  String? _lastContent;

  void startListening() {
    if (_timer == null || !_timer!.isActive) {
      _timer = Timer.periodic(const Duration(milliseconds: 2000), (timer) {
        checkClipboard();
      });
      // Check immediately
      checkClipboard();
    }
  }

  void stopListening() {
    _timer?.cancel();
    _timer = null;
  }

  Future<void> checkClipboard() async {
    ClipboardData? data = await Clipboard.getData(Clipboard.kTextPlain);
    if (data != null && data.text != null && data.text!.isNotEmpty) {
      String content = data.text!;
      // Only insert if changed from last check (in-memory) or if not in DB?
      // For now, let's just check against _lastContent to avoid DB hits
      if (content != _lastContent) {
        _lastContent = content;
        await _dbHelper.insertClip(
          Clip(content: content, timestamp: DateTime.now(), type: 'text'),
        );
      }
    }
  }
}
