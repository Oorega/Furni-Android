import 'package:flutter/material.dart';
import '../models/material_guide.dart';
import '../theme/app_theme.dart';
import '../widgets/section_card.dart';

class MaterialDetailsScreen extends StatelessWidget {
  const MaterialDetailsScreen({super.key, required this.guide});

  final MaterialGuide guide;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: CustomScrollView(
        slivers: [
          SliverAppBar(
            pinned: true,
            expandedHeight: 220,
            backgroundColor: FurniColors.brown,
            foregroundColor: Colors.white,
            flexibleSpace: FlexibleSpaceBar(
              title: Text(
                guide.name,
                style: const TextStyle(
                  color: Colors.white,
                  fontWeight: FontWeight.w800,
                ),
              ),
              background: Stack(
                fit: StackFit.expand,
                children: [
                  Image.asset(guide.image, fit: BoxFit.cover),
                  DecoratedBox(
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        begin: Alignment.topCenter,
                        end: Alignment.bottomCenter,
                        colors: [
                          Colors.black.withAlpha(20),
                          Colors.black.withAlpha(150),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
          SliverPadding(
            padding: const EdgeInsets.all(20),
            sliver: SliverList(
              delegate: SliverChildListDelegate([
                Text(
                  guide.tagline,
                  style: Theme.of(context).textTheme.headlineSmall,
                ),
                const SizedBox(height: 8),
                Text(guide.description),
                const SizedBox(height: 20),
                SectionCard(
                  title: 'Cleaning instructions',
                  icon: Icons.cleaning_services_outlined,
                  color: FurniColors.brown,
                  items: guide.cleaning,
                ),
                SectionCard(
                  title: 'Maintenance tips',
                  icon: Icons.build_outlined,
                  color: FurniColors.success,
                  items: guide.maintenance,
                ),
                SectionCard(
                  title: 'Things to avoid',
                  icon: Icons.block,
                  color: FurniColors.danger,
                  items: guide.avoid,
                ),
              ]),
            ),
          ),
        ],
      ),
    );
  }
}
