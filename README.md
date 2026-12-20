# UI- и API-тесты Wishlist

Корневой `pom.xml` объединяет два независимых Maven-модуля. Оба наследуют JUnit Jupiter, настройки Java 21, Surefire, Checkstyle, SpotBugs и адрес API.

- `ui-tests` содержит браузерные тесты, страницы и подготовку данных через API. Модуль использует Selenium, Guice, Java Faker, Lombok и AssertJ.
- `api-tests` содержит тесты REST API на REST Assured и Jackson. Для проверки JSON-схем подключён JSON Schema Validator. Новые тесты добавляйте в `api-tests/src/test/java/otus/api`.

## Требования

- JDK 21 и Apache Maven. Проверьте версию Java командой `mvn -version`.
- Доступ к Maven Central при первой сборке и к тестовому API `api.wishlist.otus.kartushin.su` при запуске тестов.
- Для UI-тестов дополнительно нужны Google Chrome, графическая сессия и доступ к `wishlist.otus.kartushin.su`. Selenium Manager автоматически скачивает ChromeDriver из Chrome for Testing. На Linux можно использовать виртуальный дисплей Xvfb.

## Запуск из корня проекта

| Задача | Команда |
| --- | --- |
| Все тесты | `mvn clean test` |
| Только UI | `mvn -pl ui-tests test` |
| Только API | `mvn -pl api-tests test` |
| Один тестовый класс | `mvn -pl ui-tests -Dtest=WaitUsersListLoadTest test` |
| Сборка с тестами, Checkstyle и SpotBugs | `mvn clean verify` |
| Сборка без запуска тестов | `mvn clean verify -DskipTests` |

Адрес API для обоих модулей можно переопределить параметром `-Dapi.base.url=http://localhost:8080`. Для UI также доступен параметр `-Dbase.url`.

Surefire сохраняет отчёты в `ui-tests/target/surefire-reports/` и `api-tests/target/surefire-reports/`.
