# Furni Care

A small Flutter add-on for the Furni furniture shop: a furniture care guide
organised by material (Wood, Leather, Fabric, Glass, Metal).

It is fully independent of the Kotlin Android project. All data and images are
stored locally; there is no backend, API, Firebase or authentication.

## Screens
1. **Materials (Home)**: five material cards.
2. **Material Details**: cleaning instructions, maintenance tips, things to avoid.
3. **Care Tips**: general furniture maintenance advice.

## Run
Requires the Flutter SDK (3.19 or newer).

```bash
cd furni_care
flutter create . --platforms=android,ios   # generates platform folders once
flutter pub get
flutter run
flutter test                               # optional
```

## Structure
```
lib/
  main.dart, app_shell.dart
  theme/app_theme.dart          warm Furni palette
  models/material_guide.dart
  data/materials_data.dart      all care content
  data/care_tips_data.dart
  screens/                      home, material details, care tips
  widgets/                      material_card, section_card
assets/images/                  wood, leather, fabric, glass, metal (.jpg)
```

To edit content, change `lib/data/`. To swap images, replace the files in
`assets/images/` keeping the same names.
