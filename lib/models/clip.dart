class Clip {
  final int? id;
  final String content;
  final String? title;
  final String type; // 'text', 'image', etc.
  final DateTime timestamp;
  final bool isPinned;
  final String? category;

  Clip({
    this.id,
    required this.content,
    this.title,
    this.type = 'text',
    required this.timestamp,
    this.isPinned = false,
    this.category,
  });

  Map<String, dynamic> toMap() {
    return {
      'id': id,
      'content': content,
      'title': title,
      'type': type,
      'timestamp': timestamp.toIso8601String(),
      'is_pinned': isPinned ? 1 : 0,
      'category': category,
    };
  }

  factory Clip.fromMap(Map<String, dynamic> map) {
    return Clip(
      id: map['id'],
      content: map['content'],
      title: map['title'],
      type: map['type'],
      timestamp: DateTime.parse(map['timestamp']),
      isPinned: map['is_pinned'] == 1,
      category: map['category'],
    );
  }

  Clip copyWith({
    int? id,
    String? content,
    String? title,
    String? type,
    DateTime? timestamp,
    bool? isPinned,
    String? category,
  }) {
    return Clip(
      id: id ?? this.id,
      content: content ?? this.content,
      title: title ?? this.title,
      type: type ?? this.type,
      timestamp: timestamp ?? this.timestamp,
      isPinned: isPinned ?? this.isPinned,
      category: category ?? this.category,
    );
  }
}
