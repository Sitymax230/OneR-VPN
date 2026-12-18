<div align="center">
  <img src="docs/showcase/oner-mark.png" width="92" height="92" alt="Логотип OneR VPN">
  <h1>OneR VPN</h1>
  <p><strong>Безопасный интернет на телефоне, телевизоре, часах и ПК.</strong></p>
  <p><a href="https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.0">Стабильная 2.2.0</a> · <a href="https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.3-beta.3">Android Beta 3</a> · <a href="https://github.com/Sitymax230/OneR-VPN/releases">Все релизы</a></p>
</div>

## Скачать

| Платформа | Стабильная версия | Бета |
| --- | --- | --- |
| **Android** · телефон и планшет | [APK 2.2.0](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.0/OneR-arm64.apk) | [APK 2.2.3 Beta 3](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.3-beta.3/OneR-arm64.apk) · Android 10+, ARM64 |
| **Android TV** · приставка и телевизор | [TV APK 2.2.0](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.0/OneR-TV-2.2.0.apk) | [TV Beta 3 для Mi Box 4](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.1-beta.3) |
| **Wear OS** · часы | [Wear APK 2.2.0](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.0/OneR-Wear-2.2.0.apk) | Не входит в мобильную Beta 3 |
| **Windows x64** · ПК | [ZIP 2.2.0](https://github.com/Sitymax230/OneR-VPN/releases/download/v2.2.0/OneR-Windows.zip) | [Windows 2.2.2 Beta 4](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.2.2-unstable.4) |

На Windows распакуйте весь архив, затем запустите `OneR.exe`. Для подключения понадобится действующая подписка OneR. APK телефона, телевизора и часов не взаимозаменяемы.

## Интерфейс

### Android · 2.2.3 Beta 3

В оформлении **«Новое»** главный экран показывает режим подключения, активный сервер и протокол. Для ручного выбора откройте «Серверы». **«Терминал»** включается отдельно: **Настройки → Тема и движение → Терминал**. Оформление по умолчанию не меняется.

<p align="center">
  <a href="docs/showcase/android-home.webp"><img src="docs/showcase/android-home.webp" width="174" alt="Android Beta 3: главный экран в новом оформлении"></a>
  <a href="docs/showcase/android-new-servers.webp"><img src="docs/showcase/android-new-servers.webp" width="174" alt="Android Beta 3: список серверов в новом оформлении"></a>
  <a href="docs/showcase/android-terminal.webp"><img src="docs/showcase/android-terminal.webp" width="174" alt="Android Beta 3: главный экран в оформлении Терминал"></a>
  <a href="docs/showcase/android-appearance.webp"><img src="docs/showcase/android-appearance.webp" width="174" alt="Android Beta 3: выбор между новым, классическим и терминальным оформлением"></a>
</p>

Снимки сделаны с интерфейса опубликованной Beta 3, с демонстрационными данными. Нажмите на изображение, чтобы увеличить.

### Windows · 2.2.2 Beta 4

Панель навигации слева, подключение и быстрые настройки на одном экране. Снимок сделан с интерфейса Windows-беты с демонстрационным профилем.

<p align="center">
  <a href="docs/showcase/windows-home.webp"><img src="docs/showcase/windows-home.webp" width="780" alt="OneR VPN для Windows: главный экран и быстрые настройки"></a>
</p>

### Android TV и Wear OS

Для ТВ и часов доступны отдельные сборки в таблице выше. Ниже показаны **дизайн-концепты**, а не снимки установленных приложений. На часах возможность VPN зависит от модели и прошивки; мобильная Beta 3 не добавляет передачу туннеля с телефона на часы.

| Android TV · концепт | Wear OS · концепт |
| --- | --- |
| [![Концепт OneR VPN для Android TV](docs/showcase/android-tv-concept.webp)](docs/showcase/android-tv-concept.webp) | [![Концепт OneR VPN для круглого экрана Wear OS](docs/showcase/wear-os-concept.webp)](docs/showcase/wear-os-concept.webp) |

## Обратная связь

При проблеме укажите платформу, модель устройства, версию ОС и приложения, шаги для повторения и текст ошибки. Не публикуйте ссылки подписок, пароли, коды входа или ключи. [Сообщить о проблеме](https://github.com/Sitymax230/OneR-VPN/issues/new/choose).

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
