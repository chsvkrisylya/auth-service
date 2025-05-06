 'dbuser@mail.ru', '$2y$10$Ce4L3LI78U0x9Qvr9VUUn.tN0U3OQOQAXUwt83nuzTmqKlGsfqLEe'), -- password

Подгрузка окружения для тестов:

Для выполнения тестов с подгрузкой нужного .env файла используй команду в терминале:
    ENV=<тип_окружения> ./gradlew test

По умолчанию: Если параметр envFile не указан, будет подгружен .env.test:
    ./gradlew test

 Примеры:
    ENV=dev ./gradlew test — подгрузит переменные из .env.dev.
    ENV=prod ./gradlew test — подгрузит переменные из .env.prod.