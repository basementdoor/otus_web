# UI- и API-тесты Wishlist

[Репозиторий на GitHub](https://github.com/basementdoor/otus_web). Домашнее задание по REST API находится в модуле `api-tests` ветки `rest`.

Корневой `pom.xml` объединяет два независимых Maven-модуля. Оба наследуют JUnit Jupiter, настройки Java 21, Surefire, Checkstyle, SpotBugs и адрес API.

- `ui-tests` содержит браузерные тесты, страницы и подготовку данных через API. Модуль использует Selenium, Guice, Java Faker, Lombok и AssertJ.
- `api-tests` содержит тесты REST API на REST Assured и Jackson. Для проверки JSON-схем подключён JSON Schema Validator. Новые тесты добавляйте в `api-tests/src/test/java/otus/api`.

## Требования

- JDK 21 и Apache Maven. Проверьте версию Java командой `mvn -version`.
- Доступ к Maven Central при первой сборке и к тестовому API `api.wishlist.otus.kartushin.su` при запуске тестов.
- Для UI-тестов дополнительно нужны Google Chrome, графическая сессия и доступ к `wishlist.otus.kartushin.su`. Selenium Manager автоматически скачивает ChromeDriver из Chrome for Testing. На Linux можно использовать виртуальный дисплей Xvfb.

## Запуск API-тестов

Из корня проекта выполните команду для проверки всех трёх групп, включая Checkstyle и SpotBugs. Браузер для этого не нужен.

```bash
mvn -pl api-tests clean verify
```

| Группа | Класс | Позитивные | Негативные |
| --- | --- | ---: | ---: |
| Списки желаний | `WishlistTest` | 3 | 2 |
| Подарки | `GiftTest` | 4 | 2 |
| Пользователи | `UserTest` | 2 | 2 |

Для запуска отдельного класса или метода используйте параметр `-Dtest`.

```bash
mvn -pl api-tests -Dtest=WishlistTest test
mvn -pl api-tests '-Dtest=GiftTest#reserveAndUnreserveGiftTest' test
```

### Адрес сервера и учётные записи

По умолчанию Maven берёт адрес учебного сервера из свойства `api.base.url` корневого `pom.xml`. Для другого стенда передайте его базовый адрес без пути `/api`.

```bash
mvn -pl api-tests -Dapi.base.url=http://localhost:8080 clean verify
```

По умолчанию JUnit регистрирует двух пользователей со случайными данными один раз за прогон. Чтобы использовать существующие учётные записи, задайте параметры в окружении процесса Maven или через `-D`. Параметры `-D` имеют приоритет. Для паролей предпочтительны переменные окружения, например из хранилища секретов CI.

| Назначение | Переменная окружения | Свойство Maven |
| --- | --- | --- |
| Логин первого пользователя | `API_USERNAME` | `api.username` |
| Пароль первого пользователя | `API_PASSWORD` | `api.password` |
| Логин второго пользователя | `API_SECOND_USERNAME` | `api.second.username` |
| Пароль второго пользователя | `API_SECOND_PASSWORD` | `api.second.password` |

Для каждой учётной записи задайте логин и пароль вместе. Если для одной из них оба параметра отсутствуют, тесты зарегистрируют только недостающего пользователя. Логины должны различаться. Для запуска из IntelliJ IDEA задайте `-Dapi.base.url` в VM options и при необходимости добавьте переменные окружения в конфигурацию JUnit.

### Подготовка и очистка данных

`APIExtension` подключается к каждому классу через `@ExtendWith`. Guice передаёт сервисы и пользователей в тесты. Для запросов используется общая конфигурация REST Assured `RequestSpecification`.

Расширение создаёт отдельный список для каждого пользователя и подарок в списке второго. Все сценарии выполняются от имени первого пользователя, кроме запроса без авторизации. Для подготовки и очистки второго списка используется токен его владельца.

После каждого теста JUnit удаляет созданные им подарки и списки. В конце прогона удаляются исходный подарок и оба подготовленных списка. Очистка опирается на ID из ответов на создание, поэтому ранее существовавшие данные сохраняются. Сами учётные записи остаются на сервере. При принудительном завершении JVM или потере соединения очистка может не завершиться.

## Остальные команды из корня проекта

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
