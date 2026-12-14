# OneR VPN

[Все загрузки](https://github.com/Sitymax230/OneR-VPN/releases/latest) · [Android ARM64](https://github.com/Sitymax230/OneR-VPN/releases/latest/download/OneR-arm64.apk) · [Windows x64](https://github.com/Sitymax230/OneR-VPN/releases/latest/download/OneR-Windows.zip)

Версия 1.3 для тестирования. APK подписан тестовым ключом. На Windows распакуйте всю папку перед запуском OneR.exe. Для первого входа понадобится действующая подписка OneR. Проверка новых релизов автоматическая, установка ручная.

## iOS 17+

[Исходники iOS](work/v13/ios) · [Сборки GitHub Actions](https://github.com/Sitymax230/OneR-VPN/actions/workflows/ios.yml)

Приложение-компаньон показывает серверы, открывает кабинет и экспортирует журнал. VPN-туннель на iOS пока не реализован. Архив симулятора предназначен для Xcode на Mac. Для физического iPhone откройте проект в Xcode, выберите свою команду подписи и устройство.

Для локальной сборки в каталоге work/v13/ios выполните `xcodegen generate` и откройте OneR.xcodeproj.

## Android и Windows

[Код клиентов](work/v13) использует sing-box, HEV и WebView2. Потребуются Windows, PowerShell, JDK 21, Android SDK 36 и .NET Framework. Проверьте пути в build.ps1. В каталоге work выполните команды по порядку.

    ./v13/fetch.ps1
    ./v13/build.ps1

Храните ссылки подписок и ключи подписи отдельно от репозитория. Не прикладывайте их к сообщениям об ошибках.
