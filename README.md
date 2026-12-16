# OneR VPN

[Все релизы](https://github.com/Sitymax230/OneR-VPN/releases) · [Android ARM64](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.0.14) · [Сборки Windows x64](https://github.com/Sitymax230/OneR-VPN/releases)

## Android: как выглядит приложение

Интерфейс OneR VPN **2.0.14**. На изображениях показаны демонстрационные данные. Нажмите на изображение, чтобы открыть его в полном размере.

<table>
<tr>
<td align="center"><a href="docs/android/01-vpn.jpg"><img src="docs/android/01-vpn.jpg" width="215" alt="Подключение"></a><br><b>Подключение</b></td>
<td align="center"><a href="docs/android/02-servers.jpg"><img src="docs/android/02-servers.jpg" width="215" alt="Серверы"></a><br><b>Серверы</b></td>
<td align="center"><a href="docs/android/03-routing.jpg"><img src="docs/android/03-routing.jpg" width="215" alt="Раздельное туннелирование"></a><br><b>Раздельное туннелирование</b></td>
</tr>
<tr>
<td align="center"><a href="docs/android/04-statistics.jpg"><img src="docs/android/04-statistics.jpg" width="215" alt="Статистика"></a><br><b>Статистика</b></td>
<td align="center"><a href="docs/android/05-security.jpg"><img src="docs/android/05-security.jpg" width="215" alt="Настройки защиты"></a><br><b>Настройки защиты</b></td>
<td align="center"><a href="docs/android/06-themes.jpg"><img src="docs/android/06-themes.jpg" width="215" alt="Четыре темы"></a><br><b>Четыре темы</b></td>
</tr>
</table>

## Установка

- **Android 10 и новее (ARM64):** скачайте `OneR-arm64.apk` из раздела **Assets** на странице [релиза 2.0.14](https://github.com/Sitymax230/OneR-VPN/releases/tag/v2.0.14) и подтвердите установку.
- **Windows x64:** скачайте `OneR-Windows.zip` из релиза, где этот архив есть. Распакуйте всю папку перед запуском `OneR.exe`.

Для первого входа понадобится действующая подписка OneR. Установка обновления требует подтверждения.

## iOS 17+

[Исходники iOS](work/v14/ios) · [Сборки GitHub Actions](https://github.com/Sitymax230/OneR-VPN/actions/workflows/ios.yml)

Приложение-компаньон показывает серверы, открывает кабинет и экспортирует журнал. VPN-туннель на iOS пока не реализован. Архив симулятора предназначен для Xcode на Mac. Для физического iPhone откройте проект в Xcode, выберите свою команду подписи и устройство.

Для локальной сборки в каталоге work/v14/ios выполните `xcodegen generate` и откройте OneR.xcodeproj.

## Исходники Android и Windows

[Опубликованные исходники версии 1.4](work/v14) используют sing-box, HEV и WebView2. Потребуются Windows, PowerShell, JDK 21, Android SDK 36 и .NET Framework. Проверьте пути в build.ps1. В каталоге work выполните команды по порядку.

    ./v14/fetch.ps1
    ./v14/build.ps1

Храните ссылки подписок и ключи подписи отдельно от репозитория. Не прикладывайте их к сообщениям об ошибках.
