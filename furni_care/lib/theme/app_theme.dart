import 'package:flutter/material.dart';

/// Warm palette shared with the Furni Android app.
class FurniColors {
  static const brown = Color(0xFF6B4F3A);
  static const brownLight = Color(0xFFD7C2AE);
  static const cream = Color(0xFFFAF6F1);
  static const beige = Color(0xFFEFE5D8);
  static const charcoal = Color(0xFF2B2B2B);
  static const accent = Color(0xFFC8873B);
  static const danger = Color(0xFFA64B3C);
  static const success = Color(0xFF5E7F4F);
}

class AppTheme {
  static ThemeData get light {
    final scheme = ColorScheme.fromSeed(
      seedColor: FurniColors.brown,
      brightness: Brightness.light,
    ).copyWith(
      primary: FurniColors.brown,
      onPrimary: Colors.white,
      secondary: FurniColors.accent,
      surface: FurniColors.cream,
      onSurface: FurniColors.charcoal,
    );

    return ThemeData(
      useMaterial3: true,
      colorScheme: scheme,
      scaffoldBackgroundColor: FurniColors.cream,
      appBarTheme: const AppBarTheme(
        backgroundColor: FurniColors.cream,
        foregroundColor: FurniColors.brown,
        elevation: 0,
        scrolledUnderElevation: 0,
        centerTitle: false,
        titleTextStyle: TextStyle(
          color: FurniColors.brown,
          fontSize: 22,
          fontWeight: FontWeight.w700,
        ),
      ),
      navigationBarTheme: NavigationBarThemeData(
        backgroundColor: FurniColors.beige,
        indicatorColor: FurniColors.brownLight,
        labelTextStyle: WidgetStateProperty.all(
          const TextStyle(
            fontSize: 12,
            fontWeight: FontWeight.w600,
            color: FurniColors.brown,
          ),
        ),
      ),
      textTheme: const TextTheme(
        headlineSmall: TextStyle(
          fontWeight: FontWeight.w800,
          color: FurniColors.brown,
        ),
        titleMedium: TextStyle(
          fontWeight: FontWeight.w700,
          color: FurniColors.charcoal,
        ),
        bodyMedium: TextStyle(height: 1.4, color: FurniColors.charcoal),
      ),
    );
  }
}
