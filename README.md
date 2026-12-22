<div align="center">
  <h1>OneR VPN</h1>
  <a href="#интерфейс"><img src="docs/showcase/card-cover.webp" width="100%" alt="OneR VPN на Android, Windows, Android TV и Wear OS: снимки и дизайн-концепты"></a>
  <p>Клиент OneR VPN для телефона, ПК, телевизора и часов.</p>
  <p><a href="#скачать">Скачать</a> · <a href="#быстрый-старт">Быстрый старт</a> · <a href="#интерфейс">Интерфейс</a> · <a href="https://github.com/Sitymax230/OneR-VPN/releases">Все релизы</a></p>
</div>

## Скачать

| Платформа | Стабильная сборка | Тестовая сборка / статус |
| --- | --- | --- |
| **Android** · телефон и планшет (Android 10+, ARM64) | [APK 2.2.8](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.8/OneR-arm64.apk) | [APK 2.2.8 Beta 1](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.8-beta.1/OneR-arm64.apk) |
| **Android TV · OneR TV Next** · отдельная новая установка | [APK 2.3.0](https://github.com/Sitymax230/OneR-VPN/releases/download/tv-v2.3.0/OneR-TV-Next-2.3.0.apk) | [О выпуске и переходе](https://github.com/Sitymax230/OneR-VPN/releases/tag/tv-v2.3.0) |
| **Android TV** · прежний OneR VPN | [TV APK 2.2.0](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.0/OneR-TV-2.2.0.apk) | [OneR VPN TV 2.2.1 Beta 4](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.1-beta.4) |
| **Droid TV Launcher** · домашний экран Android TV со встроенным OneR VPN | — | Сборка со встроенным VPN пока не опубликована |
| **Wear OS** · часы | [Wear APK 2.2.0](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.0/OneR-Wear-2.2.0.apk) | Отдельной новой беты нет |
| **Windows x64** · ПК | [ZIP 2.2.7](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.7/OneR-Windows.zip) · [EXE 2.2.7](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.7/OneR-Windows.exe) | [Windows 2.2.8 Beta 1](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.8-beta.1) |

Для повседневного использования выбирайте стабильную сборку из строки своего устройства. Метка GitHub **Latest** относится ко всему репозиторию, а не к каждой платформе: [2.2.8](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.8) выпущена только для телефонов Android. Старые теги и прямые ссылки сохраняются для совместимости с установленными версиями.

### Теги релизов по платформам

Для новых тегов после переходного обновления используются `phone-v`, `tv-v`, `pc-v`, `launcher-v`, `wear-v`, `ios-v` и `macos-v`, затем версия `X.Y.Z`; например `tv-v2.2.3` или `tv-v2.2.3-beta.1`. В новых тегах `X`, `Y`, `Z` и номер беты — цифры от 0 до 9. Существующие `v…` и `v…-beta.N` не удаляются, не переименовываются и остаются доступными старым клиентам. До проверки переходного обновления конкретной платформы обычные релизы продолжают использовать прежний формат тегов.

## Быстрый старт

1. Скачайте сборку для своего устройства. На Windows запустите EXE-установщик или распакуйте **весь** ZIP и откройте `OneR.exe`. Для запуска нужен Microsoft Edge WebView2 Runtime; EXE не подписан Authenticode.
2. Войдите в OneR с действующей подпиской. На Windows можно использовать ссылку подписки, код Telegram или QR-код. Подписка и помощь со входом: [бот OneR VPN](https://t.me/OneRVPN_bot).
3. Подключитесь кнопкой на главном экране. В режиме «Авто» приложение выбирает сервер; при желании его можно выбрать вручную.

**Вход на ПК по QR:** подключите ПК и телефон Android к одной локальной сети. На ПК нажмите «Войти по QR-коду», на телефоне откройте «Настройки → Устройства» и запустите сканер OneR. Сверьте шесть цифр на обоих устройствах и подтвердите вход.

## Интерфейс

Нажмите на карточку, чтобы открыть исходное изображение. На снимках Android и Windows используются демонстрационные данные.

### Android · версия 2.2.5

В версии 2.2.5 главный экран возвращён к оформлению 2.2.3 Beta 4. Отдельный виджет OneR VPN 4×2 для рабочего стола позволяет подключать и отключать VPN, выбирать «Авто» и сервер; при активном туннеле показывает фактический сервер и протокол, если их сообщает сервис. Добавление: удерживайте рабочий стол Android → Виджеты → OneR VPN. Проверка на физическом телефоне ещё предстоит.

В Android 2.2.3 в карточках серверов появились панорамы нескольких городов Германии, Канады, Нидерландов, Польши и Финляндии. Если подписка не указывает город, панорама иллюстрирует страну и не означает, что сервер находится в этом городе. Финские серверы появятся в списке только при наличии в подписке. VPN пытается восстановить активное подключение после выгрузки сервиса Android, но не запускается снова после ручного отключения.

Скриншоты ниже сняты на Beta 3. Новое оформление включено по умолчанию. На главной видны активный сервер и протокол, в том числе в режиме «Авто». **«Терминал»** включается отдельно: **Настройки → Тема и движение → Терминал**.

<p align="center">
  <a href="docs/showcase/android-home.webp"><img src="docs/showcase/card-android-home.webp" width="195" alt="Android Beta 3: главный экран"></a>
  <a href="docs/showcase/android-new-servers.webp"><img src="docs/showcase/card-android-new-servers.webp" width="195" alt="Android Beta 3: выбор сервера"></a>
  <a href="docs/showcase/android-terminal.webp"><img src="docs/showcase/card-android-terminal.webp" width="195" alt="Android Beta 3: оформление Терминал"></a>
  <a href="docs/showcase/android-appearance.webp"><img src="docs/showcase/card-android-appearance.webp" width="195" alt="Android Beta 3: темы и оформление"></a>
</p>

### Темы и цвета · Android

Все пять цветовых тем Beta 3: **Светлая · Тёмная · AMOLED · Матрица · Пикми**. Ниже один и тот же главный экран в каждом из трёх вариантов оформления. Нажмите на палитру, чтобы увеличить.

#### Новое оформление

[![Новое оформление: Светлая, Тёмная, AMOLED, Матрица и Пикми](docs/showcase/themes-prism.webp)](docs/showcase/themes-prism.webp)

#### Классическое оформление

[![Классическое оформление: Светлая, Тёмная, AMOLED, Матрица и Пикми](docs/showcase/themes-classic.webp)](docs/showcase/themes-classic.webp)

#### Терминал

[![Терминал: Светлая, Тёмная, AMOLED, Матрица и Пикми](docs/showcase/themes-terminal.webp)](docs/showcase/themes-terminal.webp)

### Windows · версия 2.2.3

В стабильной сборке можно обновлять подписку без отключения VPN. В режиме «Авто» приложение показывает фактический сервер и протокол, если их сообщает туннель. На снимке ниже показан интерфейс Windows 2.2.2 Beta 4.

<p align="center">
  <a href="docs/showcase/windows-home.webp"><img src="docs/showcase/card-windows-home.webp" width="780" alt="Windows Beta 4: подключение и быстрые настройки"></a>
</p>

### Android TV и Wear OS

Здесь показаны **дизайн-концепты**, а не снимки текущих сборок. OneR VPN для Android TV — отдельное приложение, доступное к скачиванию. Droid TV Launcher заменяет домашний экран и будет отдельной сборкой. Возможность VPN на часах зависит от модели и прошивки; мобильное приложение не передаёт свой VPN-туннель на часы.

<p align="center">
  <a href="docs/showcase/android-tv-concept.webp"><img src="docs/showcase/card-android-tv-concept.webp" width="390" alt="Android TV: дизайн-концепт интерфейса"></a>
  <a href="docs/showcase/wear-os-concept.webp"><img src="docs/showcase/card-wear-os-concept.webp" width="390" alt="Wear OS: дизайн-концепт интерфейса"></a>
</p>

## Обратная связь

[Новости проекта](https://t.me/oner_news) · [Бот OneR VPN](https://t.me/OneRVPN_bot) · [Сообщить об ошибке](https://github.com/Sitymax230/OneR-VPN/issues/new/choose)

В отчёте об ошибке укажите устройство, версии ОС и OneR, шаги для повторения и текст ошибки. Не публикуйте ссылки подписок, пароли, коды входа или ключи.

<details>
<summary>Исходники и iOS</summary>

[Опубликованные исходники Android и Windows версии 1.4](work/v14) используют sing-box, HEV и WebView2. Потребуются Windows, PowerShell, JDK 21, Android SDK 36 и .NET Framework. Проверьте пути в `build.ps1`. Из каталога `work` выполните:

```powershell
./v14/fetch.ps1
./v14/build.ps1
```

[Исходники iOS 17+](work/v14/ios) · [Сборки GitHub Actions](https://github.com/Sitymax230/OneR-VPN/actions/workflows/ios.yml)

Опубликованный iOS-компаньон не поднимает VPN-туннель. Для локальной сборки выполните `xcodegen generate` в `work/v14/ios` и откройте `OneR.xcodeproj`. Для физического iPhone потребуется подпись Xcode.

[Архив скриншотов Android 2.0.14](docs/android)

</details>
