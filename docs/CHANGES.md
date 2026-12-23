# Изменения

## Добавлено

- `PhoneNormalizationService`, `PhoneCheckItem`
- `templates/owners/phoneNormalization.html`
- `PhoneNormalizationTests`
- `test-data/sample-phones.json`, `test-data/demo-phones.sql`
- `TASK.md`, `BASELINE.md`, `TESTING.md`, `docs/CHANGES.md`

## Изменено

- `Owner`: удалена `@Pattern` у `telephone`, оставлена `@NotBlank`.
- `OwnerController`: нормализация при сохранении, GET и POST `/owners/phones/normalization`.
- `layout.html`: пункт меню «Проверка телефонов».
- `messages*.properties`: новые ключи (русский перевод в `messages_ru`, в остальных английский текст).
- `OwnerControllerTests`: `@Import(PhoneNormalizationService.class)`.
- `README.md`.

## Решения

- Проверка формата находится в сервисе и вызывается контроллером. Сохранение напрямую через репозиторий формат не проверяет.
- При массовом исправлении значения заново вычисляются на сервере; данные из формы не используются.
- Неисправимые номера не изменяются.
