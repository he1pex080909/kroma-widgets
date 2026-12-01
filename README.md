<!-- Code Digital Signature: created by he1pex -->
# KROMA · Dark Bento Widget Studio (OriginOS 7 Edition)

<p align="left">
  <img src="kroma-logo.svg" width="96" alt="Kroma Logo" />
</p>

Кастомный конструктор виджетов для Android в эстетике **Dark Bento Premium Minimalism**, вдохновлённый функциональностью *Color Widgets* и оптимизированный под **vivo / iQOO OriginOS 7**.

## Возможности
- **20+ шаблонов в 8 категориях**: *OriginOS 7 Liquid*, *Часы (Цифровые, Механический Flip, Швейцарский Хронограф, 5×7 Dot-Matrix)*, *X-Panel (Батарея, RAM, Память)*, *Календарь*, *Погода*, *Фото и Polaroid*, *Обратный отсчёт*, *Цитаты и Чек-лист*.
- **4 системных формата виджетов**: `2×1 Atomic Капсула`, `2×2 Маленький`, `4×2 Средний`, `4×4 Большой` со свободным масштабированием в сетке **Klotski**.
- **Оптимизация под OriginOS 7**: поверхность **Liquid Glass (Light & Shadow)** с двойным световым бликом, радиус **Atomic Squircle 28dp**, нулевые внешние отступы `0dp` и быстрые переходы в настройки энергопотребления и автозапуска `vivo iManager`.
- **Готовые Темы**: координированные наборы виджетов + установка обоев на рабочий стол Android в 1 касание.

## Структура репозитория
- `android-app/` — нативный проект для Android Studio (**Kotlin + Jetpack Compose + Material 3 + `AppWidgetProvider`**).
- `web-demo/` — интерактивное веб-превью конструктора и симулятор рабочего стола OriginOS 7 (**React + Vite**).
- `kroma-logo.svg` — векторный логотип KROMA.

## Сборка Android APK
```bash
cd android-app
./gradlew assembleRelease
```
Готовый установочный файл создаётся по пути `android-app/app/build/outputs/apk/release/app-release.apk`.

## Запуск интерактивного веб-демо
```bash
cd web-demo
npm install
npm run dev
```
