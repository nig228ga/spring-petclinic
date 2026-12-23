# Spring PetClinic: модуль нормализации телефонов владельцев

Производственная практика ПП.02.01, ПМ.02. Вариант 18.

- Автор: [Фамилия Имя Отчество], студент группы И9-23г
- Специальность: 09.02.07 «Информационные системы и программирование»
- Основа: форк [spring-projects/spring-petclinic](https://github.com/spring-projects/spring-petclinic)

## Возможности

- Нормализация телефона при создании и редактировании владельца.
- Страница проверки всех карточек: `/owners/phones/normalization`.
- Массовое исправление только после подтверждения (POST).

## Запуск

Требуется Java 17 или новее.

```bash
./mvnw spring-boot:run
```

Приложение: <http://localhost:8080>. Русский интерфейс: <http://localhost:8080/?lang=ru>.

Запуск с «грязными» номерами для демонстрации (база H2 в памяти, из корня проекта):

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.sql.init.data-locations=classpath:db/h2/data.sql,file:test-data/demo-phones.sql"
```

## Документация

[TASK.md](TASK.md), [BASELINE.md](BASELINE.md), [TESTING.md](TESTING.md), [docs/CHANGES.md](docs/CHANGES.md)

## Лицензия

Apache License 2.0, см. [LICENSE.txt](LICENSE.txt).
