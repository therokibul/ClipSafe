import 'package:sqflite/sqflite.dart';
import 'package:path/path.dart';
import '../models/clip.dart' as model;
import 'dart:async';

class DatabaseHelper {
  static final DatabaseHelper instance = DatabaseHelper._privateConstructor();
  static Database? _database;

  DatabaseHelper._privateConstructor();

  Future<Database> get database async {
    if (_database != null) return _database!;
    _database = await _initDB('clipsafe.db');
    return _database!;
  }

  Future<Database> _initDB(String filePath) async {
    final dbPath = await getDatabasesPath();
    final path = join(dbPath, filePath);

    return await openDatabase(
      path,
      version: 3,
      onCreate: _createDB,
      onUpgrade: _onUpgrade,
    );
  }

  Future<void> _createDB(Database db, int version) async {
    await db.execute('''
      CREATE TABLE clips (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        content TEXT NOT NULL,
        title TEXT,
        type TEXT NOT NULL,
        timestamp TEXT NOT NULL,
        is_pinned INTEGER NOT NULL DEFAULT 0,
        category TEXT
      )
    ''');
    await db.execute('''
      CREATE TABLE settings (
        key TEXT PRIMARY KEY,
        value TEXT
      )
    ''');
  }

  Future<void> _onUpgrade(Database db, int oldVersion, int newVersion) async {
    if (oldVersion < 2) {
      await db.execute('''
        CREATE TABLE settings (
          key TEXT PRIMARY KEY,
          value TEXT
        )
      ''');
    }
    if (oldVersion < 3) {
      await db.execute('ALTER TABLE clips ADD COLUMN title TEXT');
    }
  }

  Future<int> insertClip(model.Clip clip) async {
    Database db = await instance.database;
    // Check if content already exists to avoid duplicates
    final List<Map<String, dynamic>> maps = await db.query(
      'clips',
      where: 'content = ?',
      whereArgs: [clip.content],
    );

    if (maps.isNotEmpty) {
      // Update timestamp and preserve title if new one is null, else update title likely?
      // For auto-capture, title is null. We should keep existing title if present.
      final existingClip = model.Clip.fromMap(maps.first);

      var newClip = clip.copyWith(
        timestamp: DateTime.now(),
        // Keep existing title if new title is null (e.g. from clipboard capture)
        title: clip.title ?? existingClip.title,
      );

      var map = newClip.toMap();
      map.remove('id');
      return await db.update(
        'clips',
        map,
        where: 'id = ?',
        whereArgs: [maps.first['id']],
      );
    }

    var map = clip.toMap();
    if (map['id'] == null) {
      map.remove('id');
    }
    return await db.insert('clips', map);
  }

  Future<int> updateClip(model.Clip clip) async {
    Database db = await instance.database;
    // Bump to top by updating timestamp
    final updatedClip = clip.copyWith(timestamp: DateTime.now());
    return await db.update(
      'clips',
      updatedClip.toMap(),
      where: 'id = ?',
      whereArgs: [clip.id],
    );
  }

  // Settings Methods
  Future<void> saveSetting(String key, String value) async {
    Database db = await instance.database;
    await db.insert('settings', {
      'key': key,
      'value': value,
    }, conflictAlgorithm: ConflictAlgorithm.replace);
  }

  Future<String?> getSetting(String key) async {
    Database db = await instance.database;
    final List<Map<String, dynamic>> maps = await db.query(
      'settings',
      where: 'key = ?',
      whereArgs: [key],
    );
    if (maps.isNotEmpty) {
      return maps.first['value'] as String;
    }
    return null;
  }

  Future<List<model.Clip>> getClips() async {
    Database db = await instance.database;
    // Order by is_pinned DESC, timestamp DESC
    final List<Map<String, dynamic>> maps = await db.query(
      'clips',
      orderBy: 'is_pinned DESC, timestamp DESC',
    );
    return List.generate(maps.length, (i) {
      return model.Clip.fromMap(maps[i]);
    });
  }

  Future<int> deleteClip(int id) async {
    Database db = await instance.database;
    return await db.delete('clips', where: 'id = ?', whereArgs: [id]);
  }

  Future<int> togglePin(int id, bool currentStatus) async {
    Database db = await instance.database;
    return await db.update(
      'clips',
      {'is_pinned': currentStatus ? 0 : 1},
      where: 'id = ?',
      whereArgs: [id],
    );
  }

  Future<void> deleteAll() async {
    Database db = await instance.database;
    await db.delete('clips');
  }
}
