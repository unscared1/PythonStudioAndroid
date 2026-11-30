# Python Studio 1.1 — Android IDE

Свежий проект Android Studio с локальным Python 3.13 runtime через Chaquopy.

## Что реализовано
- Светлый интерфейс.
- Редактор Python-кода.
- Создание, сохранение и переключение между `.py` файлами.
- Запуск кода на Android.
- Вывод стандартного вывода и traceback в консоль.
- Рабочая папка приложения для файлов скриптов.

## Сборка на телефоне через GitHub Actions
1. Создай пустой репозиторий GitHub.
2. Загрузи содержимое этой папки в корень репозитория (не сам ZIP).
3. Вкладка Actions → Build Python Studio APK → Run workflow.
4. После успешной сборки открой запуск workflow и скачай artifact `Python-Studio-APK`.
5. Распакуй artifact ZIP — внутри `app-debug.apk`.

Файл workflow находится в `.github/workflows/build-apk.yml`.

## Сборка через Android Studio
Открой папку проекта, дождись Gradle Sync и выбери Build → Build APK(s).

## Ограничения
Это стартовая мобильная IDE, а не полный аналог PyCharm: пока нет автодополнения, полноценной подсветки, отладчика, интерактивного input() и универсальной установки pip-пакетов. Пакеты с native extensions требуют Android-совместимых wheels. Не запускай незнакомые скрипты.

Для Xiaomi 13 Ultra используется ABI arm64-v8a.
