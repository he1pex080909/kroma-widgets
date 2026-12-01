<!-- Code Digital Signature: created by he1pex -->
# KROMA · Dark Bento Widget & Icon Studio (OriginOS 7 Edition)

<p align="left">
  <img src="kroma-logo.svg" width="96" alt="Kroma Logo" />
</p>

Кастомный конструктор виджетов и паков иконок для Android в эстетике **Dark Bento / Matte Monochrome Minimalism**, вдохновлённый *Color Widgets* и оптимизированный под **vivo / iQOO OriginOS 7**.

## Возможности
- **50+ пресетов во всех 8 категориях** (*OriginOS 7*, *Часы*, *X-Panel*, *Календарь*, *Погода*, *Фото*, *Отсчёт*, *Цитаты и Заметки*).
- **Чистые фоновые виджеты (без текста) под КАЖДУЮ размерную сетку**:
  - `Чистый Фон · 2×1 Капсула` (`PILL`)
  - `Чистый Фон · 2×2` (`SMALL`)
  - `Чистый Фон · 4×2 Баннер` (`MEDIUM`)
  - `Чистый Фон · 4×4 Полотно` (`LARGE`)
  Позволяют разместить чистую фоновую карточку со своим фото, матовым градиентом, монохромом или поверхностью *Liquid Glass* без лишнего текста.
- **Монохромная серия и бархатные матовые градиенты**:
  - 8 матовых градиентов: *Матовый Обсидиан*, *Матовый Графит*, *Титан Шёлк*, *Матовый Фарфор*, *Северный Туман*, *Матовый Шалфей*, *Тёплый Мокко Мат*, *Бархатный Индиго*.
  - Отдельная линейка монохромных виджетов и тем (*Monochrome · Матовый Обсидиан*, *Matte Titanium & Фарфор*).
- **Свой фон в любое оформление**: загрузка собственной фотографии или обоев в любую тему рабочего стола и внутрь любого виджета.
- **Вкладка «Паки и Перекрас Иконок»**:
  - **7 готовых паков иконок в 1 касание**: *Lawnicons Mono*, *Arcticons Line (тонкий контур 1.5px без подложки)*, *Whicons Pure*, *Delta Matte Pastel*, *N-Thing Dot Mono*, *Porcelain Ink*, *Titanium Frosted*.
  - Гибкий перекрас (единый для всех или индивидуальный по одной иконке + *Авто-микс*), 7 режимов поверхности, режим *Без подложки* и реальное закрепление ярлыков на рабочий стол Android (`ShortcutManager`).
- **Оптимизация под OriginOS 7**: поверхность **Liquid Glass (Light & Shadow)**, радиус **Atomic Squircle 28dp**, нулевые отступы `0dp`, сетка **Klotski** и быстрые переходы в `vivo iManager`.

## Структура репозитория
- `android-app/` — нативный проект для Android Studio (**Kotlin + Jetpack Compose + Material 3 + `AppWidgetProvider` + `ShortcutManager`**).
- `web-demo/` — интерактивное веб-превью конструктора, студии паков иконок и симулятор рабочего стола OriginOS 7 (**React + Vite**).
- `kroma-logo.svg` — векторный логотип KROMA.
- `.github/workflows/android-build.yml` — автосборка Android APK через GitHub Actions.

## Сборка Android APK
```bash
cd android-app
./gradlew assembleRelease
```
Готовый подписанный установочный файл создаётся по пути `android-app/app/build/outputs/apk/release/app-release.apk`.

## Запуск интерактивного веб-демо
```bash
cd web-demo
npm install
npm run dev
```
