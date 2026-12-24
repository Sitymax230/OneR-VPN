<div align="center">
  <h1>OneR VPN</h1>
  <a href="#интерфейс"><img src="docs/showcase/orbi-windows-301-03-home.webp" width="100%" alt="Орби показывает OneR VPN для Windows"></a>
  <p>Клиент OneR VPN для телефона, ПК, телевизора и часов.</p>
  <p><a href="#скачать">Скачать</a> · <a href="#быстрый-старт">Быстрый старт</a> · <a href="#интерфейс">Интерфейс</a> · <a href="https://github.com/Sitymax230/OneR-VPN/releases">Все релизы</a></p>
</div>

## Скачать

| Платформа | Стабильная сборка | Бета / статус |
| --- | --- | --- |
| **Android** · телефон и планшет (Android 10+, ARM64) | [APK 3.0.1](https://github.com/Sitymax230/OneR-VPN/releases/download/phone-v3.0.1/OneR-arm64.apk) | [3.0.1 Beta 2](https://github.com/Sitymax230/OneR-VPN/releases/download/phone-v3.0.1-beta.2/OneR-arm64.apk) |
| **Android TV · OneR VPN** · обычное приложение | [APK 3.0.0](https://github.com/Sitymax230/OneR-VPN/releases/download/tv-v3.0.0/OneR-TV-3.0.0.apk) | [3.0.1 Beta 2](https://github.com/Sitymax230/OneR-VPN/releases/download/tv-v3.0.1-beta.2/OneR-TV-3.0.1.apk) |
| **Android TV · OneR TV Next** · отдельное приложение | [APK 3.0.0](https://github.com/Sitymax230/OneR-VPN/releases/download/tv-v3.0.0/OneR-TV-Next-3.0.0.apk) | [3.0.1 Beta 2](https://github.com/Sitymax230/OneR-VPN/releases/download/tv-v3.0.1-beta.2/OneR-TV-Next-3.0.1.apk) |
| **Wear OS** · часы | [APK 3.0.0](https://github.com/Sitymax230/OneR-VPN/releases/download/wear-v3.0.0/OneR-Wear-3.0.0.apk) | [3.0.1 Beta 2](https://github.com/Sitymax230/OneR-VPN/releases/download/wear-v3.0.1-beta.2/OneR-Wear-3.0.1.apk) |
| **Windows x64** · ПК | [Установщик EXE 3.0.2](https://github.com/Sitymax230/OneR-VPN/releases/download/pc-v3.0.2/OneR-Windows.exe) · [Портативный ZIP](https://github.com/Sitymax230/OneR-VPN/releases/download/pc-v3.0.2/OneR-Windows.zip) | [3.0.1 Beta 2](https://github.com/Sitymax230/OneR-VPN/releases/download/pc-v3.0.1-beta.2/OneR-Windows.zip) |
| **Droid TV Launcher** · домашний экран Android TV | — | [APK 3.0.1 Beta 4](https://github.com/Sitymax230/OneR-VPN/releases/download/launcher-v3.0.1-beta.4/Droid-TV-Launcher-3.0.1.apk) · отдельная установка |

Для повседневного использования выбирайте стабильную сборку из строки своего устройства. Метка GitHub **Latest** относится ко всему репозиторию, а не к каждой платформе. В разделе «Обновления» выберите **Стабильный** для обычных выпусков или **Бета** для тестовых. Если вы перешли с беты на стабильный канал, проверьте обновления вручную.

### Обновление со старых версий

- **Телефон и часы.** Если приложение ещё не видит теги `phone-v` или `wear-v`, установите APK своего устройства из [переходного выпуска 2.3.0](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.3.0) поверх установленной версии.
- **Обычный OneR VPN для Android TV.** Сначала установите [переходный APK 2.3.1](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.3.1/OneR-TV-2.3.1.apk) поверх старой версии, затем обновитесь до 3.0.0. Не удаляйте приложение. Android 9+ принимает новый сертификат по цепочке подписей; Android 8.1 сохраняет прежнюю подпись. Для **TV Next** выбирайте его отдельный APK; этот переход ему не нужен.
- **Windows.** Если старый клиент ещё не видит теги `pc-v`, доступен [переходный выпуск 2.3.1](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.3.1).

### Теги релизов по платформам

Для телефона, ТВ, ПК и часов используются соответственно `phone-v`, `tv-v`, `pc-v` и `wear-v`. Например, `tv-v3.0.0` — стабильный выпуск ТВ, `phone-v3.0.0-beta.1` — бета для телефона. Старые теги `v…` сохранены для перехода. `launcher-v`, `ios-v` и `macos-v` зарезервированы как отдельные префиксы; это не объявление новых сборок.

## Быстрый старт

1. Скачайте сборку для своего устройства. На Windows распакуйте **весь** ZIP и откройте `OneR.exe` из распакованной папки. Нужен Microsoft Edge WebView2 Runtime. `OneR.exe` не подписан Authenticode.
2. Войдите в OneR с действующей подпиской. На Windows можно использовать ссылку подписки, код Telegram или QR-код. Подписка и помощь со входом: [бот OneR VPN](https://t.me/OneRVPN_bot).
3. Подключитесь кнопкой на главном экране. В режиме «Авто» приложение выбирает сервер; при желании его можно выбрать вручную.

**Вход на ПК по QR:** подключите ПК и телефон Android к одной локальной сети. На ПК нажмите «Войти по QR-коду», на телефоне откройте «Настройки → Устройства» и запустите сканер OneR. Сверьте шесть цифр на обоих устройствах и подтвердите вход.

## Интерфейс

Орби показывает, что можно сделать на каждом экране. Нажмите на карточку, чтобы открыть её в полном размере.

### Android · 3.0.1

Интерфейс из релизного APK, снятый в предпросмотре с тестовыми данными, не на физическом телефоне.

<p align="center">
  <a href="docs/showcase/orbi-android-301-06-connecting.webp"><img src="docs/showcase/orbi-android-301-06-connecting.webp" width="185" alt="Время без догадок"></a>
  <a href="docs/showcase/orbi-android-301-02-servers.webp"><img src="docs/showcase/orbi-android-301-02-servers.webp" width="185" alt="Найди свой сервер"></a>
  <a href="docs/showcase/orbi-android-301-04-updates.webp"><img src="docs/showcase/orbi-android-301-04-updates.webp" width="185" alt="Обновляйся как удобно"></a>
</p>

<details>
<summary>Остальные экраны и исходные кадры</summary>

<p align="center">
  <a href="docs/showcase/orbi-android-301-01-home.webp"><img src="docs/showcase/orbi-android-301-01-home.webp" width="185" alt="VPN под рукой"></a>
  <a href="docs/showcase/orbi-android-301-03-settings.webp"><img src="docs/showcase/orbi-android-301-03-settings.webp" width="185" alt="Твой VPN, твои правила"></a>
  <a href="docs/showcase/orbi-android-301-05-sign-in.webp"><img src="docs/showcase/orbi-android-301-05-sign-in.webp" width="185" alt="Войди своим способом"></a>
</p>

Без обложек: [VPN под рукой](docs/showcase/android-301-01-home.webp) · [Время без догадок](docs/showcase/android-301-06-connecting.webp) · [Найди свой сервер](docs/showcase/android-301-02-servers.webp) · [Твой VPN, твои правила](docs/showcase/android-301-03-settings.webp) · [Обновляйся как удобно](docs/showcase/android-301-04-updates.webp) · [Войди своим способом](docs/showcase/android-301-05-sign-in.webp).

</details>

### Windows · 3.0.1

Кадры из работающего приложения в WebView2, без личного аккаунта и подписки.

<p align="center">
  <a href="docs/showcase/orbi-windows-301-03-home.webp"><img src="docs/showcase/orbi-windows-301-03-home.webp" width="250" alt="VPN на большом экране"></a>
  <a href="docs/showcase/orbi-windows-301-05-settings.webp"><img src="docs/showcase/orbi-windows-301-05-settings.webp" width="250" alt="Настройки без лабиринта"></a>
  <a href="docs/showcase/orbi-windows-301-06-updates.webp"><img src="docs/showcase/orbi-windows-301-06-updates.webp" width="250" alt="Два канала обновлений"></a>
</p>

<details>
<summary>Остальные экраны и исходные кадры</summary>

<p align="center">
  <a href="docs/showcase/orbi-windows-301-04-servers.webp"><img src="docs/showcase/orbi-windows-301-04-servers.webp" width="250" alt="Серверы под контролем"></a>
  <a href="docs/showcase/orbi-windows-301-02-sign-in.webp"><img src="docs/showcase/orbi-windows-301-02-sign-in.webp" width="250" alt="Три способа входа"></a>
</p>

Без обложек: [VPN на большом экране](docs/showcase/windows-301-03-home.webp) · [Серверы под контролем](docs/showcase/windows-301-04-servers.webp) · [Настройки без лабиринта](docs/showcase/windows-301-05-settings.webp) · [Два канала обновлений](docs/showcase/windows-301-06-updates.webp) · [Три способа входа](docs/showcase/windows-301-02-sign-in.webp) · [Первый запуск](docs/showcase/windows-301-01-welcome.webp).

</details>

### Droid TV Launcher · 2.2.43

Архивные кадры с MiTV. Это физические снимки тестовой сборки, не публичный релиз и не отдельное приложение OneR VPN для ТВ.

<p align="center">
  <a href="docs/showcase/orbi-launcher-2243-01-home.webp"><img src="docs/showcase/orbi-launcher-2243-01-home.webp" width="250" alt="Твой ТВ, твой экран"></a>
  <a href="docs/showcase/orbi-launcher-2243-02-apps.webp"><img src="docs/showcase/orbi-launcher-2243-02-apps.webp" width="250" alt="Приложения в одном месте"></a>
  <a href="docs/showcase/orbi-launcher-2243-04-vpn.webp"><img src="docs/showcase/orbi-launcher-2243-04-vpn.webp" width="250" alt="VPN прямо в лаунчере"></a>
</p>

<details>
<summary>Остальные экраны и исходные кадры</summary>

<p align="center">
  <a href="docs/showcase/orbi-launcher-2243-03-sources.webp"><img src="docs/showcase/orbi-launcher-2243-03-sources.webp" width="250" alt="Переключайся между входами"></a>
  <a href="docs/showcase/orbi-launcher-2243-05-settings.webp"><img src="docs/showcase/orbi-launcher-2243-05-settings.webp" width="250" alt="Настрой под себя"></a>
</p>

Без обложек: [Твой ТВ, твой экран](docs/showcase/launcher-2243-01-home.webp) · [Приложения в одном месте](docs/showcase/launcher-2243-02-apps.webp) · [Переключайся между входами](docs/showcase/launcher-2243-03-sources.webp) · [VPN прямо в лаунчере](docs/showcase/launcher-2243-04-vpn.webp) · [Настрой под себя](docs/showcase/launcher-2243-05-settings.webp).

</details>

### OneR TV, TV Next и Wear OS · концепты

Ниже дизайн-концепты, а не кадры текущих приложений. Подтверждённых снимков отдельных приложений OneR TV, TV Next и Wear OS в этой галерее пока нет.

<p align="center">
  <a href="docs/showcase/android-tv-concept.webp"><img src="docs/showcase/card-android-tv-concept.webp" width="370" alt="Android TV: дизайн-концепт, не скриншот"></a>
  <a href="docs/showcase/wear-os-concept.webp"><img src="docs/showcase/card-wear-os-concept.webp" width="370" alt="Wear OS: дизайн-концепт, не скриншот"></a>
</p>

<details>
<summary>Архив прежних интерфейсов и тем</summary>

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

</details>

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
