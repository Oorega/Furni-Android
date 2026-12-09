import 'package:flutter_test/flutter_test.dart';
import 'package:furni_care/main.dart';

void main() {
  testWidgets('shows five materials and opens details', (tester) async {
    await tester.pumpWidget(const FurniCareApp());
    expect(find.text('Wood'), findsOneWidget);
    expect(find.text('Leather'), findsOneWidget);

    await tester.tap(find.text('Wood'));
    await tester.pumpAndSettle();
    expect(find.text('Cleaning instructions'), findsOneWidget);
  });

  testWidgets('switches to care tips', (tester) async {
    await tester.pumpWidget(const FurniCareApp());
    await tester.tap(find.text('Care Tips'));
    await tester.pumpAndSettle();
    expect(find.text('Dust regularly'), findsOneWidget);
  });
}
