# OnlineTest (Android)

Мобильное приложение для прохождения онлайн-тестов с двумя ролями: **Ученик** и **Учитель**.

## Стек
- Kotlin
- Jetpack Compose
- MVVM + StateFlow
- Firebase Authentication (Email/Password)
- Firebase Firestore (пользователи/вопросы/результаты)

## Возможности
### Ученик
- Регистрация и вход
- Выбор предмета
- Прохождение теста (вопросы по одному, выбор ответа)
- Экран результата

### Учитель
- Вход как учитель
- Управление вопросами (добавление/редактирование)
- Просмотр результатов учеников

## Как запустить проект
1. Склонируйте репозиторий:https://github.com/ramoktulebek/OnlineTest.git
2. 2. Откройте проект в Android Studio и дождитесь Sync.
3. Создайте проект в Firebase и добавьте Android-приложение с package name:
- `com.example.onlinetest`
4. Скачайте файл **google-services.json** и положите его в:
- `app/google-services.json`
5. В Firebase Console включите:
- **Authentication → Sign-in providers → Email/Password → Enable**
6. Создайте базу:
- **Firestore Database → Create database**
7. Запустите приложение на эмуляторе или реальном устройстве.

## Примечания по безопасности
Файл `google-services.json` не хранится в репозитории. Для запуска нужно добавить свой конфиг Firebase.

## Автор
Ramazan Tulebek
