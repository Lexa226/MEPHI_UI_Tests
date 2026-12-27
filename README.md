# UI-тесты The Internet и Wikipedia

Итоговый проект по курсу «Тестирование сервисов и приложений». Для веб-части я выбрал [The Internet](https://the-internet.herokuapp.com/). На одном сайте можно проверить фильтрацию, работу с формами и диалогами браузера, а также поведение элементов, которые меняются с задержкой.

В мобильной части проверяются локальные функции Wikipedia. Содержимое ленты и порядок статей в выдаче меняются, поэтому от них не зависят ожидаемые результаты.

## Быстрый запуск

Нужны JDK 17 или 21, Maven 3.9 и Google Chrome. При первом запуске нужен доступ к Maven Central и к серверам загрузки ChromeDriver. Драйвер подбирает Selenium Manager. Команды выполняются из каталога с `pom.xml`.

| Команда | Что запускается |
| --- | --- |
| `mvn clean test` | Веб-тесты в фоновом режиме |
| `mvn test -Dheadless=false` | Веб-тесты с окном браузера |
| `mvn clean test -Pmobile` | Wikipedia на подготовленном эмуляторе |
| `mvn clean test -Pall` | Оба набора |

Для запуска только веб-тестов Android SDK и Appium не нужны.

## Сценарии сайта

| Действие | Ожидаемый результат |
| --- | --- |
| Ввести `dynamic controls` или `ALERTS javascript` в фильтр | Остаётся только соответствующий пример. Регистр и порядок слов не влияют на результат |
| Ввести несуществующее название, затем очистить поле | Появляется сообщение об отсутствии совпадений, после очистки восстанавливается исходный список |
| Перейти по ссылке Dropdown | Путь страницы равен `/dropdown`, заголовок — Dropdown List |
| Последовательно выбрать Option 2 и Option 1 | Значение списка меняется с пустого на `2`, затем на `1` |
| Разблокировать поле, ввести текст и снова заблокировать | Значение сохраняется в недоступном для ввода поле |
| Удалить и вернуть флажок в Dynamic Controls | Флажок исчезает из DOM, после восстановления его можно отметить |
| Отменить JS Confirm | На странице отображается `You clicked: Cancel` |
| Подтвердить JS Prompt с кириллицей | Страница показывает введённый текст без искажений |

Первый сценарий получает два набора данных из `@DataProvider`. Всего получается 9 проверок. Каждый метод открывает новую сессию Chrome.

## Wikipedia для Android

**Используйте отдельный тестовый эмулятор.** Перед каждым методом Appium очищает данные пакета `org.wikipedia`, включая историю, настройки и сохранённые списки. На устройстве с личными данными эти тесты запускать нельзя.

1. В Android Studio через SDK Manager установите Android SDK Platform-Tools, Build-Tools и Android Emulator. В Device Manager создайте телефон с Android 9 (API 28, образ x86 на Intel или AMD), запустите его и выберите язык системы English (United States). Оставьте экран разблокированным.
2. Укажите `JAVA_HOME` и `ANDROID_HOME`, добавьте `platform-tools` в `PATH`. Проверьте `java -version`, `mvn -version` и `adb devices`. У эмулятора должен быть статус `device`.
3. Скачайте [официальный APK Wikipedia 2.7.50538](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50538-r-2025-06-24.apk). Установите его на эмулятор. Если идентификатор отличается, замените `emulator-5554` во всех командах.

```bash
curl -fL https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-2.7.50538-r-2025-06-24.apk -o wikipedia.apk
adb -s emulator-5554 install -r wikipedia.apk
adb -s emulator-5554 shell pm path org.wikipedia
```

4. Установите Node.js 24 с npm. В отдельном терминале установите Appium и драйвер UiAutomator2, затем запустите сервер. Установка нужна один раз.

```bash
npm install -g appium@3.2.0
appium driver install uiautomator2@6.7.1
appium driver doctor uiautomator2
appium --address 127.0.0.1 --port 4723
```

5. Оставьте сервер работающим. Во втором терминале проверьте его доступность и запустите тесты.

```bash
curl http://127.0.0.1:4723/status
mvn clean test -Pmobile -Dandroid.udid=emulator-5554
```

| Сценарий | Что проверяется |
| --- | --- |
| Первый запуск | При переходе между экранами меняются заголовки. После завершения доступен поиск на вкладке Explore |
| Очистка запроса | После ввода Mars, нажатия на крестик и ввода Jupiter остаётся только второй запрос |
| История | У нового профиля нет просмотренных статей. При возврате на Explore доступен поиск |
| Список для чтения | Пустое название нельзя сохранить. При сохранении названия Astronomy удаляются пробелы по краям |

## Структура и настройки

В `src/test/java/ru/mephi/ui` находятся пакеты `pages.web` и `pages.mobile` с локаторами и действиями, `tests.web` и `tests.mobile` с проверками, `config` с чтением параметров. Для синхронизации используется `WebDriverWait`.

Версии Java-библиотек зафиксированы в [pom.xml](pom.xml). Selenium 4.40.0 и Appium Java Client 10.1.0 работают с TestNG 7.11.0. Selenium BOM задаёт единую версию модулей WebDriver.

Значения из [config.properties](src/test/resources/config.properties) можно переопределить ключами `-D`. Таймауты задаются в секундах.

```bash
mvn test -Dtest=InternetTest#restoredCheckboxCanBeSelected -Dweb.timeout=25
mvn test -Pmobile -Dappium.url=http://127.0.0.1:4723 -Dmobile.timeout=90
```

Для нестандартной установки Chrome задайте `-Dchrome.binary=/путь/к/chrome`. Если ChromeDriver установлен вручную, путь к нему можно передать в `-Dwebdriver.chrome.driver`.

## Результаты и отчёты

После запуска откройте `target/surefire-reports/index.html`. В `emailable-report.html` находится краткий отчёт, а в файлах `TEST-*.xml` — результаты для CI. Команда `mvn clean` удаляет предыдущие результаты.

**[Общий прогон на JDK 17](reports/all.html) — 13 из 13, без ошибок и пропусков.** В этом запуске использовался профиль `-Pall` со стандартными таймаутами. Отчёты TestNG можно скачать и открыть в браузере.

| Набор | Окружение | Результат |
| --- | --- | --- |
| [Сайт](reports/web.html) | Chrome for Testing и ChromeDriver 159.0.8154.112, Linux x86_64 | Три запуска по 9 из 9, два на OpenJDK 21 и один на Temurin 17 |
| [Wikipedia](reports/mobile.html) | Эмулятор Android 9 (API 28, x86, en-US), Wikipedia 2.7.50538, OpenJDK 21 | 4 из 4, без пропусков |

Все прогоны выполнены с Maven 3.9.9. В отдельном мобильном запуске на эмуляторе без аппаратного ускорения использовался параметр `-Dmobile.timeout=180`.

[GitHub Actions](.github/workflows/ui.yml) запускает задания для сайта и Wikipedia при изменении `main`, при создании или обновлении pull request и вручную через Run workflow. Отчёты сохраняются в артефактах `web-testng` и `wikipedia-testng`.
