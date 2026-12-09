import 'package:flutter/material.dart';

/// Care information for one furniture material.
class MaterialGuide {
  const MaterialGuide({
    required this.id,
    required this.name,
    required this.tagline,
    required this.description,
    required this.image,
    required this.icon,
    required this.cleaning,
    required this.maintenance,
    required this.avoid,
  });

  final String id;
  final String name;
  final String tagline;
  final String description;
  final String image; // asset path
  final IconData icon;
  final List<String> cleaning;
  final List<String> maintenance;
  final List<String> avoid;
}

/// A general maintenance tip shown on the Care Tips screen.
class CareTip {
  const CareTip({
    required this.title,
    required this.body,
    required this.icon,
  });

  final String title;
  final String body;
  final IconData icon;
}
