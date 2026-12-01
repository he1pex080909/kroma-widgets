# KROMA · Dark Bento Widget Studio (OriginOS 7 Edition)

Нативное Android-приложение кастомных виджетов в духе **Color Widgets** с авторским дизайном **Dark Bento Premium Minimalism**, брендом и логотипом **KROMA**, полностью оптимизированное под **vivo / iQOO OriginOS 7**.

## Готовые файлы в рабочей области
- `/home/user/KromaWidgets-OriginOS7-v1.0.apk` — скомпилированный и подписанный (APK Signature Scheme v2) установочный пакет для Android 8.0 – Android 17 (OriginOS 7).
- `/home/user/KromaWidgets-Android-Source.zip` — полный архив исходного кода для Android Studio.
- `/home/user/kroma-logo.svg` — векторный логотип **KROMA** (Bento-K).
- `/home/user/web-demo/` — интерактивное веб-превью конструктора и симулятор рабочего стола OriginOS 7.

## Ключевые оптимизации под OriginOS 7
1. **Light & Shadow (Liquid Glass) движок** (`BgMode.LIQUID_GLASS` + `CardStyle.ORIGIN_SPECULAR`): многослойное стеклянное преломление, световой блик двойного контура и скругление **Atomic Squircle `28dp`**.
2. **Бесшовная сетка Klotski (`0dp` padding)** и 4 нативных провайдера виджетов:
   - `AtomicPillWidgetProvider` (`2×1` Atomic Капсула — фирменный формат OriginOS)
   - `SmallWidgetProvider` (`2×2`)
   - `MediumWidgetProvider` (`4×2`)
   - `LargeWidgetProvider` (`4×4`)
   Поддерживается свободное растягивание на сетке OriginOS 7 (`onAppWidgetOptionsChanged` перерисовывает битмап под точные пропорции без мыла и с защитой от переполнения буфера Binder IPC).
3. **Центр оптимизации vivo / iQOO (`OriginOsOptimizer.kt`)**:
   - Прямой вызов снятия фоновых ограничений батареи (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`).
   - Быстрый переход в автозапуск `vivo iManager` (`com.vivo.permissionmanager` / `com.iqoo.secure`).
   - Обновление виджетов при разблокировке экрана (`ACTION_USER_PRESENT`) с нулевым расходом заряда при выключенном дисплее.

## Сборка в Android Studio
1. Откройте папку `android-app` в Android Studio (Ladybug / Jellyfish или новее, JDK 17).
2. Выполните `./gradlew assembleRelease` или нажмите **Run 'app'**.
