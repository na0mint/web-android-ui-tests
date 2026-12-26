# UI-автотесты Demo Web Shop и Wikipedia Android

Проект проверяет публичный учебный магазин [Demo Web Shop](https://demowebshop.tricentis.com/) в Chrome и официальное Android-приложение Wikipedia на эмуляторе. Все сценарии выполняются через пользовательский интерфейс без учётных записей.

## Покрытие

| Набор | Сценарий | Что проверяем |
| --- | --- | --- |
| Web | Переход через меню в Books | URL, заголовок раздела и наличие книги Fiction |
| Web | Поиск товара, два набора данных | Запрос сохраняется, в выдаче есть Fiction или 14.1-inch Laptop |
| Web | Поиск неизвестного товара | Появляется сообщение об отсутствии результатов, карточек нет |
| Web | Отправка пустой формы поиска | Появляется предупреждение, браузер остаётся на главной |
| Web | Открытие карточки Fiction | URL, название товара и загруженное изображение |
| Web | Добавление Fiction в корзину | Появляется подтверждение, в корзине есть одна книга |
| Web | Удаление Fiction из корзины | После удаления появляется сообщение о пустой корзине |
| Android | Главный экран | Видны вкладки Home, Search и More |
| Android | Поиск статьи, два набора данных | Введённый запрос и точный результат для Mars и Saturn |
| Android | Открытие результата | В самой статье отображается заголовок Mars |
| Android | Прокрутка статьи | Заголовок Physical characteristics находится за пределами видимой области и появляется после прокрутки |
| Android | Поиск неизвестного заголовка | Wikipedia сообщает, что результаты отсутствуют |

Java 17, Maven 3.9, TestNG 7.12.0, Selenium WebDriver 4.50.0, WebDriverManager 6.4.1 и Appium Java Client 11.1.0. Maven загружает Java-зависимости из Maven Central.

## Запуск веб-тестов

1. Установите JDK 17 или новее, Maven и Google Chrome. Проверьте, что `java -version` и `mvn -version` показывают нужную версию JDK.
2. Клонируйте репозиторий и запустите веб-набор:

   ```bash
   git clone https://github.com/na0mint/web-android-ui-tests.git
   cd web-android-ui-tests
   mvn test
   ```

   WebDriverManager подберёт ChromeDriver для установленного Chrome. Для первого запуска нужен доступ к Maven Central, Chrome for Testing и тестируемому сайту.
3. Чтобы посмотреть выполнение в окне Chrome, запустите `mvn -Pweb -Dweb.headless=false test`. Без параметра Chrome стартует в headless-режиме.

## Запуск Android-тестов

### 1. Подготовьте устройство

Установите [Android Studio](https://developer.android.com/studio). Через SDK Manager установите Android SDK Platform 36, Platform-Tools, Build-Tools 36.0.0, Android Emulator и системный образ Android 16 (API 36). Подходит образ Google Play под архитектуру компьютера, например ARM64 для Apple Silicon. В Device Manager создайте профиль Medium Phone и запустите его. Дождитесь системного рабочего стола и проверьте, что Android открывает Wikipedia по сети.

Установите системный язык **English (United States)** и оставьте **English** основным языком Wikipedia. На свежей установке приложение берёт основной язык из настроек устройства. Используйте портретную ориентацию. Для запуска на реальном устройстве включите отладку по USB, разрешите подключение в диалоге Android и используйте его идентификатор вместо `emulator-5554`.

В терминалах, из которых запускаете Appium и Maven, настройте JDK и SDK. Пример для macOS:

```bash
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$PATH"
adb devices -l
adb -s emulator-5554 shell getprop sys.boot_completed
```

В Linux укажите фактические пути к JDK и SDK, например `$HOME/Android/Sdk` для SDK. Устройство должно иметь статус `device`, а `sys.boot_completed` на эмуляторе должен вернуть `1`. При использовании другого идентификатора замените его в командах ниже.

### 2. Установите проверенную версию Wikipedia

APK версии **50626-r-2026-12-16** доступен в [официальном архиве Wikimedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/).

```bash
mkdir -p .local-tools
curl -fL --retry 2 \
  https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk \
  -o .local-tools/wikipedia-50626-r-2026-12-16.apk
adb -s emulator-5554 install -r .local-tools/wikipedia-50626-r-2026-12-16.apk
adb -s emulator-5554 shell pm path org.wikipedia
```

Appium использует предустановленный пакет `org.wikipedia`. Тесты проходят экраны приветствия при первом запуске и закрывают подсказку поиска и сезонный экран Year in Review, когда они появляются. Если нужен другой вариант приложения, локаторы и тексты следует сверить с его интерфейсом.

### 3. Запустите локальный Appium Server

Установите Node.js 26 и npm 10 или новее. Выполните в корне проекта:

```bash
export APPIUM_HOME="$PWD/.local-tools/appium-home"
npm install --prefix .local-tools appium@4.1.0
.local-tools/node_modules/.bin/appium driver install uiautomator2@10.12.4
.local-tools/node_modules/.bin/appium --address 127.0.0.1 --port 4723
```

Установка сервера и драйвера нужна один раз. В следующих сеансах экспортируйте тот же `APPIUM_HOME` и повторите команду запуска сервера. Проверка готовности сервера из другого терминала:

```bash
curl -fsS http://127.0.0.1:4723/status
```

### 4. Запустите TestNG через Maven

Запустите из другого терминала, оставив Appium и устройство включёнными:

```bash
mvn -Pmobile -Dmobile.udid=emulator-5554 test
```

Для последовательного запуска обоих наборов используйте:

```bash
mvn -Pall -Dmobile.udid=emulator-5554 test
```

Наборы также можно открыть в IDE с TestNG из [src/test/resources/suites](src/test/resources/suites). Для веб-тестов выберите `web.xml`, для Android — `mobile.xml`, для совместного запуска — `all.xml`. Параметры `-D...` передаются через VM options конфигурации запуска.

## Параметры

Значения по умолчанию находятся в [config.properties](src/test/resources/config.properties). При запуске параметр `-Dимя=значение` имеет приоритет.

| Параметр | По умолчанию | Назначение |
| --- | --- | --- |
| `web.baseUrl` | `https://demowebshop.tricentis.com/` | Адрес магазина |
| `web.headless` | `true` | Запуск Chrome без окна |
| `web.waitSeconds` | `15` | Явное ожидание элементов сайта |
| `web.pageLoadSeconds` | `45` | Таймаут навигации Chrome |
| `mobile.serverUrl` | `http://127.0.0.1:4723` | Базовый URL Appium |
| `mobile.deviceName` | `Android` | Имя устройства в capabilities |
| `mobile.udid` | Пусто | Идентификатор из `adb devices`. Передавайте его, если подключено несколько устройств |
| `mobile.appPackage` | `org.wikipedia` | Пакет приложения |
| `mobile.appActivity` | `.main.MainActivity` | Стартовая Activity |
| `mobile.waitSeconds` | `30` | Явное ожидание элементов приложения |

Если сайт или приложение долго загружается, проверьте сеть отдельно на компьютере и в эмуляторе. Для диагностики Appium проверьте `adb devices -l`, путь предустановленного пакета и ответ `/status`. ChromeDriver при первом запуске загружается автоматически.

## Структура

- `src/test/java/portfolio/pages/{web,mobile}` — Page Object для страниц магазина и экранов Wikipedia. Здесь находятся локаторы, ожидания и действия.
- `src/test/java/portfolio/tests/{web,mobile}` — сценарии, проверки TestNG и данные для параметризации.
- `src/test/java/portfolio/{config,driver,reporting}` — настройки, создание сессий и скриншоты при падении.
- `src/test/resources/suites` — XML-наборы TestNG.

Для каждого теста создаётся отдельная сессия. В веб-тестах новый профиль Chrome изолирует гостевую корзину. Для мобильного теста Appium перезапускает Wikipedia, сохраняя настройки, а поиск каждый раз начинает с главного экрана. Ожидания привязаны к состоянию интерфейса.

## Результаты и отчёты

Локальное окружение проверки — macOS 26.2 на Apple Silicon, Temurin JDK 17.0.15 и Maven 3.9.13. Веб-набор выполнен в Chrome 159.0.8154.113. Мобильный набор проверялся на Medium Phone с Android 16 (API 36, ARM64), Appium 4.1.0, UiAutomator2 10.12.4 и Wikipedia 50626-r-2026-12-16.

Пример вывода успешного прогона веб-набора:

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

TestNG сохраняет HTML-отчёт `target/surefire-reports/<набор>/emailable-report.html` и XML `target/surefire-reports/<набор>/testng-results.xml`. Для CI доступен JUnit XML `target/surefire-reports/<набор>/TEST-TestSuite.xml`. При падении проверки скриншот записывается в `target/failure-artifacts/`, если сессия драйвера доступна.

[GitHub Actions](.github/workflows/web-tests.yml) запускает веб-тесты в Chrome при push и pull request. HTML-отчёт, XML и скриншоты доступны в артефакте `web-ui-test-results` на странице запуска. Android-набор запускается локально на подготовленном устройстве.
