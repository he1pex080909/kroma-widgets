# Пошаговая инструкция: публикация KROMA на GitHub

Ваш проект уже полностью подготовлен к выкладке на GitHub: настроены `.gitignore` (чтобы приватный ключ подписи `.jks`, `build/` и `node_modules/` не попали в публичный доступ), оформлен `README.md` с логотипом, собран готовый архив репозитория **`KromaWidgets-GitHub-Repo.zip`**, настроен автосборщик **GitHub Actions** (`.github/workflows/android-build.yml`) и подписан релизный APK **`KromaWidgets-OriginOS7-v1.0.apk`**.

Ниже — **3 способа выкладки** (от самого простого прямо через браузер до продвинутого через Git + GitHub Releases + автосборку).

---

## Способ 1. Самый быстрый (через сайт GitHub в браузере, без установки Git)

1. **Скачайте два файла из рабочей области на свой ПК / смартфон**:
   - `KromaWidgets-GitHub-Repo.zip` *(готовый чистый архив всех исходников, `.gitignore`, `README.md` и GitHub Actions)*
   - `KromaWidgets-OriginOS7-v1.0.apk` *(подписанный установочный APK)*
   *(А также сохраните у себя в надёжном личном месте файл ключа `android-app/keystore/he1pex-release.jks` — он нужен для будущих обновлений с той же подписью).*
2. **Распакуйте** архив `KromaWidgets-GitHub-Repo.zip` в отдельную папку на компьютере.
3. Перейдите на [github.com/new](https://github.com/new) и создайте новый репозиторий:
   - **Repository name**: например, `kroma-widgets`
   - **Visibility**: `Public` (чтобы пользователи могли скачивать APK из Releases) или `Private`
   - Галочки *Add a README file* и *Add .gitignore* **НЕ ставьте** (они уже готовы в проекте)
   - Нажмите **Create repository**.
4. На открывшейся странице нажмите ссылку **«uploading an existing file»**:
   - Перетащите в окно браузера все распакованные файлы и папки (`README.md`, `kroma-logo.svg`, `.gitignore`, папки `android-app`, `web-demo`, `.github`).
   - Внизу в поле Commit напишите `Initial release v1.0.0` и нажмите **Commit changes**.
5. **Опубликуйте готовый `.apk` во вкладке Releases** (чтобы пользователи скачивали приложение в 1 клик, а не искали его в коде):
   - Справа на главной странице вашего репозитория нажмите **Releases → Create a new release**.
   - Нажмите **Choose a tag**, введите `v1.0.0` и выберите **Create new tag: v1.0.0 on publish**.
   - **Release title**: `Kroma Widgets v1.0.0 (OriginOS 7 Edition)`
   - В блок **Attach binaries by dropping them here** перетащите ваш подписанный файл **`KromaWidgets-OriginOS7-v1.0.apk`**.
   - Нажмите зелёную кнопку **Publish release**. Готово!

---

## Способ 2. Классический профессиональный способ (через терминал `git`)

Если на компьютере установлен **Git**:

### Шаг 1. Создайте пустой репозиторий на GitHub
Откройте [github.com/new](https://github.com/new), назовите репозиторий `kroma-widgets` (без галочек README / .gitignore) и скопируйте ссылку вида `https://github.com/ВАШ_ЛОГИН/kroma-widgets.git`.

### Шаг 2. Инициализируйте Git в папке проекта и отправьте код
Откройте терминал (`PowerShell` / `Git Bash` / `Terminal`) в папке распакованного проекта и выполните команды по очереди:

```bash
git init
git branch -M main
git add .
git status
```
> Проверьте вывод `git status`: благодаря настроенному `.gitignore` файл `he1pex-release.jks` **не попадёт** в публичный коммит (ваш приватный ключ останется только у вас!).

Далее сделайте коммит и отправьте код на GitHub:

```bash
git commit -m "Initial commit: Kroma Widgets Studio (OriginOS 7 Edition)"
git remote add origin https://github.com/ВАШ_ЛОГИН/kroma-widgets.git
git push -u origin main
```
*(Если GitHub попросит авторизацию в терминале, войдите через браузер во всплывающем окне Git Credential Manager или используйте Personal Access Token).*

### Шаг 3. Выпустите релиз с `.apk` файлом (через GitHub CLI или сайт)
Через сайт: **Releases → Draft a new release → Tag `v1.0.0` → прикрепите `KromaWidgets-OriginOS7-v1.0.apk` → Publish release**.
Или одной командой, если установлен `gh` (GitHub CLI):
```bash
gh release create v1.0.0 KromaWidgets-OriginOS7-v1.0.apk \
  --title "Kroma Widgets v1.0.0 (OriginOS 7 Edition)" \
  --notes "Первый релиз Kroma Widgets с оптимизацией под OriginOS 7, Liquid Glass и 4 форматами виджетов (2x1, 2x2, 4x2, 4x4)."
```

---

## Способ 3. Выкладка прямо из Android Studio

1. Откройте папку `android-app` (или корень репозитория) в **Android Studio**.
2. В верхнем меню выберите **Git → GitHub → Share Project on GitHub**.
3. Войдите в свой аккаунт GitHub, укажите название репозитория `kroma-widgets` и нажмите **Share**.
4. Android Studio сама создаст репозиторий, сделает первый коммит и загрузит весь код. После этого прикрепите `KromaWidgets-OriginOS7-v1.0.apk` в раздел **Releases** на сайте GitHub.

---

## 🔐 Как подключить вашу скрытую подпись `by he1pex` к автосборке GitHub Actions

В проекте уже лежит готовый сценарий `.github/workflows/android-build.yml`. Чтобы серверы GitHub при каждом вашем изменении кода сами собирали APK и подписывали его вашим закрытым сертификатом **`by he1pex`**, не раскрывая ключ никому:

1. Закодируйте файл `android-app/keystore/he1pex-release.jks` в строку Base64:
   - **На Linux / macOS**:
     ```bash
     base64 -w 0 android-app/keystore/he1pex-release.jks
     ```
   - **На Windows (PowerShell)**:
     ```powershell
     [Convert]::ToBase64String([IO.File]::ReadAllBytes("android-app\keystore\he1pex-release.jks")) | Set-Clipboard
     ```
     *(Строка сразу скопируется в буфер обмена).*
2. Откройте ваш репозиторий на GitHub → **Settings → Secrets and variables → Actions → New repository secret** и добавьте 4 секрета:
   - `KEYSTORE_BASE64` — вставленная строка Base64 вашего файла `.jks`
   - `KROMA_KEYSTORE_PASSWORD` — `he1pex2026`
   - `KROMA_KEY_ALIAS` — `he1pex`
   - `KROMA_KEY_PASSWORD` — `he1pex2026`
3. Теперь при каждом `git push` во вкладке **Actions** на GitHub будет автоматически собираться свежий APK с вашей криптографической подписью X.509 `CN=by he1pex, OU=he1pex Studio, O=created by he1pex`!

---

## 🌐 Бонус: Как бесплатно опубликовать живое веб-демо на GitHub Pages / Vercel

Если вы хотите, чтобы пользователи могли покрутить конструктор виджетов прямо по ссылке в браузере до скачивания APK:
1. Зайдите на [vercel.com](https://vercel.com) (вход через GitHub в 1 клик) → **Add New Project** → выберите ваш репозиторий `kroma-widgets`.
2. В поле **Root Directory** выберите папку **`web-demo`**.
3. Нажмите **Deploy** — через 30 секунд у вас будет публичная ссылка на интерактивное демо, которую можно вставить в описание репозитория GitHub (поле *Website* в блоке *About* справа).

---

## 🔄 Как пошагово обновить УЖЕ существующий репозиторий (чистые фоны, матовые градиенты, монохром и паки иконок)

### Вариант А — Одной заменой через Git в терминале (рекомендуется, 1 минута)
1. Скачайте свежие файлы из рабочей области:
   - **`KromaWidgets-GitHub-Repo.zip`**
   - **`KromaWidgets-OriginOS7-v1.0.apk`**
2. Распакуйте `KromaWidgets-GitHub-Repo.zip` **с заменой файлов** поверх вашей локальной папки репозитория `kroma-widgets` (папка `.git` внутри вашего репозитория при этом сохранится).
3. Выполните в терминале внутри папки репозитория:
   ```bash
   git status
   git add README.md GITHUB_PUBLISH_GUIDE.md android-app/ web-demo/
   git commit -m "feat: pure backdrop widgets (all grid sizes), matte gradients, monochrome series & 7 icon packs"
   git push origin main
   ```
4. Обновите `.apk` в **Releases**:
   - Откройте на GitHub вкладку **Releases** → нажмите **Draft a new release** (например, тег `v1.1.0`) или нажмите **Edit** (карандаш) у текущего релиза.
   - Удалите старый `.apk` (если редактируете прошлый релиз) и перетащите свежий **`KromaWidgets-OriginOS7-v1.0.apk`**.
   - Нажмите **Publish release** / **Update release**.

### Вариант Б — Точечно через браузер на сайте GitHub (без консоли)
Если вы загружаете файлы вручную через кнопку **Add file → Upload files** на сайте GitHub:
1. В корне репозитория загрузите с заменой **`README.md`**.
2. Загрузите папку **`android-app`** (или точечно обновите внутри неё следующие 11 файлов):
   - `android-app/app/src/main/AndroidManifest.xml`
   - `android-app/app/src/main/java/app/kroma/widgets/data/WidgetRepository.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/model/WidgetModels.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/model/PresetCatalog.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/renderer/WidgetCanvasRenderer.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/renderer/IconPackRenderer.kt` *(новый)*
   - `android-app/app/src/main/java/app/kroma/widgets/ui/components/WidgetLivePreview.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/ui/screens/EditorScreen.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/ui/screens/ThemesScreen.kt`
   - `android-app/app/src/main/java/app/kroma/widgets/ui/screens/IconsStudioScreen.kt` *(новый)*
   - `android-app/app/src/main/java/app/kroma/widgets/ui/screens/MainShell.kt`
3. Загрузите папку **`web-demo/src`** (внутри обновляются 6 файлов):
   - `web-demo/src/data/presets.js`
   - `web-demo/src/components/WidgetRenderer.jsx`
   - `web-demo/src/components/WidgetCustomizerPanel.jsx`
   - `web-demo/src/components/IconTintStudio.jsx` *(новый)*
   - `web-demo/src/components/OriginHomeSimulator.jsx`
   - `web-demo/src/App.jsx`
4. Нажмите **Commit changes** и обновите прикреплённый **`KromaWidgets-OriginOS7-v1.0.apk`** в разделе **Releases**.

