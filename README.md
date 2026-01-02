# PlannerOk Test App (Android)

Тестовое приложение по ТЗ:

- Авторизация по телефону: `/api/v1/users/send-auth-code/` → `/api/v1/users/check-auth-code/`
- Регистрация: `/api/v1/users/register/`
- JWT: `access_token` (10 минут) + авто-refresh через `/api/v1/users/refresh-token/` при 401
- Экраны: Авторизация, Регистрация, Чаты (верстка), Чат (верстка), Профиль, Редактирование профиля
- Кэш профиля на устройстве (DataStore)

- К сожалению, `/api/v1/users/check-auth-code/` так и не удалось запустить. На отправку `phone = +79285553366`
и `code = 133337` возвращает `404 Not Found` и `"message": "Not valid auth code"`. В связи с этим я реализовал
сетевой слой, как и требовалось, но в gradle файле добавил переменную на переход на моки


## Быстрый старт

1. Откройте проект в Android Studio
2. Запустите на устройстве/эмуляторе.
3. На экране кода используйте тестовый код **133337**.

## Архитектура

- UI: Jetpack Compose + Navigation Compose
- DI: Hilt
- Network: Retrofit + OkHttp (interceptor + authenticator)
- Storage: DataStore (tokens + cached profile)

> Базовый URL: `https://plannerok.ru` (см. `ApiConfig.BASE_URL`)
