# "Разработка защищенного REST API с интеграцией в CI/CD"

## Описание проекта

RESTful веб-сервис для управления публикациями с системой аутентификации и авторизации. Реализован на Spring Boot 3 с использованием JWT для аутентификации и защитой от основных веб-уязвимостей.

## Технологический стек

- **Java 21**
- **Spring Boot 3.5.7**
- **Spring Security** - аутентификация и авторизация
- **Spring Data JPA** - работа с базой данных
- **PostgreSQL** - база данных
- **JWT (jjwt)** - токены аутентификации
- **Lombok** - сокращение boilerplate кода
- **Gradle** - система сборки

## API Endpoints

### Аутентификация

#### POST /auth/register
Регистрация нового пользователя.

**Тело запроса:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Ответ:**
```json
{
  "token": "jwt-token",
  "type": "Bearer",
  "username": "string"
}
```

#### POST /auth/login
Аутентификация пользователя.

**Тело запроса:**
```json
{
  "username": "string",
  "password": "string"
}
```

**Ответ:**
```json
{
  "token": "jwt-token",
  "type": "Bearer",
  "username": "string"
}
```

### Публикации (требуют аутентификации)

#### POST /api/publications
Создание новой публикации.

**Заголовок:**
```
Authorization: Bearer <jwt-token>
```

**Тело запроса:**
```json
{
  "title": "string",
  "content": "string"
}
```

**Ответ:**
```json
{
  "id": 1,
  "title": "string",
  "content": "string",
  "authorUsername": "string"
}
```

#### GET /api/publications
Получение всех публикаций.

**Заголовок:**
```
Authorization: Bearer <jwt-token>
```

**Ответ:**
```json
[
  {
    "id": 1,
    "title": "string",
    "content": "string",
    "authorUsername": "string"
  }
]
```

#### GET /api/publications/search
Поиск публикаций по тексту.

**Заголовок:**
```
Authorization: Bearer <jwt-token>
```

**Тело запроса:**
```json
{
  "q": "поисковый запрос"
}
```

**Ответ:**
```json
[
  {
    "id": 1,
    "title": "string",
    "content": "string",
    "authorUsername": "string"
  }
]
```

## Реализованные меры защиты

### 1. Защита от SQL-инъекций (SQLi)

- **Spring Data JPA** с параметризованными запросами
- Использование `@Query` с именованными параметрами для поиска:
```java
@Query("""
    SELECT p FROM Publication p
    WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
       OR LOWER(p.content) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
    """)
List<Publication> searchByText(@Param("searchTerm") String searchTerm);
```
- Автоматическое экранирование всех пользовательских входных данных через JPA
- Использование репозиториев Spring Data вместо нативных SQL-запросов

### 2. Защита от XSS (Cross-Site Scripting)

- **Автоматическое экранирование JSON** через кастомный `XssJsonSerializer`:
```java
@JsonComponent
public class XssJsonSerializer extends JsonSerializer<String> {
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws java.io.IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }
        String escaped = org.springframework.web.util.HtmlUtils.htmlEscape(value);
        gen.writeString(escaped);
    }
}
```
Этот сериализатор автоматически применяется ко всем строковым полям в JSON-ответах и экранирует HTML-символы:
- `<` преобразуется в `&lt;`
- `>` преобразуется в `&gt;`
- `"` преобразуется в `&quot;`
- `'` преобразуется в `&#39;`
- `&` преобразуется в `&amp;`

- **Валидация входных данных** с помощью `@Valid` и Bean Validation аннотаций:
```java
@NotBlank(message = "Заголовок обязателен")
private String title;

@NotBlank(message = "Поисковая строка не может быть пустой") 
private String q;
```

### 3. Безопасная аутентификация

#### JWT-токены
- Использование JWT для stateless аутентификации
- Секретный ключ подписи хранится в base64-encoded формате в конфигурации
- Время жизни токена: 24 часа 
- Алгоритм подписи: HMAC-SHA
- Валидация подписи и срока действия токена

#### Хэширование паролей
- **BCrypt** с cost factor 12 для надежного хэширования
- Пароли никогда не хранятся в открытом виде в базе данных
```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(12);
}
```

#### Защита эндпоинтов
- `JwtAuthFilter` для проверки токенов на защищенных маршрутах
- Разделение на публичные и защищенные эндпоинты в SecurityConfig:
```java
.requestMatchers("/auth/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
.requestMatchers("/api/**").authenticated()
.anyRequest().denyAll()
```
- Проверка существования пользователя при регистрации:
```java
if (userRepository.existsByUsername(credentials.getUsername())) {
    throw new UsernameAlreadyExistsException("Username already exists");
}
```

### 4. Дополнительные меры безопасности
- Отключение ненужных компонентов Spring Security (formLogin, httpBasic, logout)
- Stateless сессии: `SessionCreationPolicy.STATELESS`
- Глобальное отклонение всех запросов по умолчанию
- Валидация всех входящих DTO с помощью `@Valid`

## CI/CD Pipeline с Security Scanning

### Настройка безопасности в Gradle

В `build.gradle` настроены плагины для security testing:

```gradle
plugins {
    id 'org.owasp.dependencycheck' version '12.1.9'
    id 'com.github.spotbugs' version '6.4.5'
}

tasks.named('check') {
    dependsOn spotbugsMain, dependencyCheckAnalyze
}
```

### Инструменты безопасности

#### SAST (Static Application Security Testing)
- **SpotBugs** - статический анализ Java кода на потенциальные уязвимости
- Проверка кода на common security issues, null pointers, resource leaks

#### SCA (Software Composition Analysis)
- **OWASP Dependency-Check** - проверка зависимостей на известные уязвимости
- Автоматическое обновление базы уязвимостей NVD

### GitHub Actions Workflow

При каждом push/pull request автоматически запускаются:
1. Сборка проекта
2. Статический анализ кода (SpotBugs)
3. Проверка зависимостей (OWASP Dependency-Check)

## Скриншоты отчетов безопасности

### OWASP Dependency-Check Report
![Dependency Check Report](screenshots/dependency-check.png)
*Отчет показывает отсутствие критических уязвимостей в зависимостях*

### SpotBugs Report
![SpotBugs Report](screenshots/spotbugs-report.png)
*Статический анализ не выявил критических проблем в коде*

---

*Проект разработан в рамках учебного задания по информационной безопасности*
