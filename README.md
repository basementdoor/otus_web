# UI-тесты Wishlist

## Требования

- JDK 21 и Apache Maven. Команда `mvn -version` должна показывать, что Maven использует Java 21.
- Google Chrome и графическая сессия. Тесты открывают окно браузера, поэтому для запуска на виртуальной машине понадобится рабочий стол или виртуальный дисплей, например Xvfb на Linux.
- Сетевой доступ к Maven Central, сервису Chrome for Testing и тестовому стенду `wishlist.otus.kartushin.su` с API на `api.wishlist.otus.kartushin.su`.

Maven скачивает зависимости и плагины из `pom.xml` при первом запуске. Selenium Manager подбирает и скачивает ChromeDriver автоматически. IntelliJ IDEA и её плагины для запуска не требуются.

## Запуск из консоли

Откройте терминал в корне проекта, где находится `pom.xml`, и выполните:

```bash
mvn clean test
```

Чтобы запустить один тестовый класс, укажите его имя в параметре `-Dtest`:

```bash
mvn clean test -Dtest=WaitUsersListLoadTest
```

Результаты отображаются в консоли, отчёты Maven Surefire сохраняются в `target/surefire-reports/`.

Для полной проверки с Checkstyle, тестами и SpotBugs выполните:

```bash
mvn clean verify
```

Чтобы запустить проверки сборки без браузерных тестов, выполните `mvn clean verify -DskipTests`.
