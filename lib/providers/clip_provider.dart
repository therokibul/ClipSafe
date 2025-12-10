import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../data/database_helper.dart';
import '../models/clip.dart' as model;

final clipListProvider =
    StateNotifierProvider<ClipListNotifier, List<model.Clip>>((ref) {
      return ClipListNotifier();
    });

class ClipListNotifier extends StateNotifier<List<model.Clip>> {
  ClipListNotifier() : super([]) {
    loadClips();
  }

  final DatabaseHelper _db = DatabaseHelper.instance;

  Future<void> loadClips() async {
    final clips = await _db.getClips();
    state = clips;
  }

  Future<void> addClip(model.Clip clip) async {
    await DatabaseHelper.instance.insertClip(clip);
    await refresh();
  }

  Future<void> editClip(model.Clip clip) async {
    if (clip.id != null) {
      await DatabaseHelper.instance.updateClip(clip);
      await refresh();
    }
  }

  Future<void> deleteClip(int id) async {
    await _db.deleteClip(id);
    await loadClips();
  }

  Future<void> togglePin(int id, bool currentStatus) async {
    await _db.togglePin(id, currentStatus);
    await loadClips();
  }

  Future<void> deleteAll() async {
    await _db.deleteAll();
    await loadClips();
  }

  Future<void> refresh() async {
    await loadClips();
  }
}
