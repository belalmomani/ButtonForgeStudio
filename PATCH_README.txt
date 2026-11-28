تحديث 2: بناء الأزرار المدوّرة
================================

يضيف:
- مستطيلًا مدوّر الزوايا (قرص / دائرة / زوايا حادة) كنقاط قابلة للتعديل.
- لوحة "زر جديد" فيها العرض والارتفاع ونصف قطر الزاوية وأزرار جاهزة (مدوّر، قرص، حاد، دائرة).

الملفات (تُنسخ بمساراتها):
1) geometry/src/main/kotlin/studio/buttonforge/geometry/primitives/RoundedRectangle.kt   (جديد)
2) geometry/src/test/kotlin/studio/buttonforge/geometry/RoundedRectangleTest.kt           (جديد)
3) editor-ui/src/main/kotlin/studio/buttonforge/editorui/ButtonPanel.kt                   (جديد)
4) editor-ui/src/main/kotlin/studio/buttonforge/editorui/ColorPanel.kt                    (يستبدل ملف التحديث السابق)

لا تعديل يدوي جديد: يفترض أنك أضفت سابقًا السطر
    ColorPanel(host)
في الدالة ControlPanel داخل EditorScreen.kt (من التحديث الأول).
اللوحة الجديدة تظهر داخل اللوحة نفسها: "زر جديد" ثم "اللون".

اختياري: غيّر BUILD_TAG إلى "12ب" لتتأكد من النسخة.
