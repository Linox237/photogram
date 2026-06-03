# Photogram

Учебный проект **социальной сети на фотографиях** (аналог Instagram): Java **сервлеты** (Jakarta EE), **PostgreSQL**, простой фронтенд на **HTML / CSS / JavaScript**.

## Реализованные требования

| Модуль | Функции |
|--------|---------|
| **Аккаунт** | Регистрация, уникальность логина/email, вход, BCrypt-пароли, сессия, выход |
| **Профиль** | Аватар, имя, био, просмотр чужих профилей, статистика (посты / подписчики / подписки) |
| **Публикации** | Загрузка JPEG/PNG, описание, редактирование описания, удаление |
| **Взаимодействия** | Лайк/снять лайк, комментарии, удаление своих комментариев |
| **Подписки** | Follow / unfollow, списки подписчиков и подписок |
| **Лента** | Посты от подписок + свои, сортировка по дате, подгрузка при прокрутке |
| **Поиск** | Пользователи и публикации по тексту |

## Технологии

- Java 17, Maven, WAR
- Jakarta Servlet 6, JSP, JSTL
- PostgreSQL 14+
- Tomcat **10.1+** (поддержка Jakarta EE)

## Быстрый старт

### 1. PostgreSQL

```bash
psql -U postgres -f sql/schema.sql
```

Или вручную: создайте БД `photogram` и выполните таблицы из `sql/schema.sql` (без строк `CREATE DATABASE`, если БД уже есть).

### 2. Настройка подключения

Скопируйте пример и укажите пароль:

```bash
copy src\main\resources\db.properties.example src\main\resources\db.properties
```

### 3. Сборка

```bash
cd photogram
mvn clean package
```

WAR-файл: `target/photogram.war`

### 4. Запуск на Tomcat

1. Скачайте [Apache Tomcat 10.1](https://tomcat.apache.org/).
2. Скопируйте `photogram.war` в `tomcat/webapps/`.
3. Запустите Tomcat.
4. Откройте: `http://localhost:8080/photogram/`

## Структура проекта

```
photogram/
├── sql/schema.sql              — схема БД
├── src/main/java/com/photogram/
│   ├── dao/                    — работа с PostgreSQL
│   ├── model/                  — сущности
│   ├── servlet/                — сервлеты (контроллеры)
│   ├── filter/                 — проверка авторизации
│   └── util/                   — БД, пароли, сессия, загрузка файлов
└── src/main/webapp/
    ├── css/style.css
    ├── js/app.js               — бесконечная прокрутка ленты
    └── WEB-INF/jsp/            — страницы
```

## Роли пользователей

- **Гость** — регистрация, вход, просмотр профилей и публикаций, поиск.
- **Авторизованный** — лента, посты, лайки, комментарии, подписки, редактирование своего профиля.

## Для отчёта / защиты

Укажите в работе:

- сервлеты как слой обработки HTTP-запросов;
- JDBC без ORM (учебная прозрачность SQL);
- хеширование паролей BCrypt (ACC-4);
- `HttpSession` для ACC-5;
- каскадное удаление лайков и комментариев при удалении поста (внешние ключи в PostgreSQL).

## Ошибка 404 — что проверить

1. **Правильный адрес** — приложение открывается не с корня Tomcat, а с имени WAR:
   - ✅ `http://localhost:8080/photogram/`
   - ✅ `http://localhost:8080/photogram/login`
   - ❌ `http://localhost:8080/` (будет 404, если WAR называется `photogram.war`)

2. **Tomcat 10.1 или новее** — проект на Jakarta EE. Tomcat 9 и ниже **не подходят** (приложение не стартует или 404).

3. **WAR развернулся** — в `tomcat/webapps/` должна быть папка `photogram` или файл `photogram.war`. После копирования WAR перезапустите Tomcat и посмотрите `tomcat/logs/catalina.out` — не должно быть ошибок при старте.

4. **Пересоберите проект** после обновления кода:
   ```bash
   mvn clean package
   ```
   Снова скопируйте `target/photogram.war` в `webapps`.

5. **IntelliJ / IDE** — в конфигурации Tomcat укажите Application context: `/photogram` (или `/`, если деплоите как ROOT).

## Возможные проблемы

| Проблема | Решение |
|----------|---------|
| 404 на все URL | Открывайте `/photogram/`, не `/`; проверьте Tomcat 10+ |
| 404 только на стили | Пересоберите проект (исправлен конфликт сервлета с `/`) |
| Ошибка БД | Проверьте `db.properties`, запущен ли PostgreSQL |
| Не грузятся фото | Папки `uploads/avatars` и `uploads/posts` создаются при первой загрузке |
| `ClassNotFoundException: org.apache.jsp.WEB_002dINF.jsp.*_jsp` | JSP не скомпилировался: чаще всего нет `WEB-INF/lib` (JSTL). См. ниже |
| `Unable to get JAR resource [/WEB-INF/jsp/jakarta.tags.core]` | В JSP используй `uri="http://java.sun.com/jsp/jstl/core"`, не `jakarta.tags.core` (Tomcat ищет файл по относительному пути) |
| Кракозябры вместо русского (ÐÐ¾Ð¸ÑÐº…) | UTF-8: пересобери артефакт, удали `work` TomEE, в JSP есть `pageEncoding=UTF-8` и фильтр кодировки |

### ClassNotFoundException для `welcome_jsp` / других JSP

Tomcat генерирует класс вида `org.apache.jsp.WEB_002dINF.jsp.welcome_jsp` для файла `/WEB-INF/jsp/welcome.jsp`. Если в логе **ClassNotFoundException** на такой класс — JSP **не собрался** (часто из‑за отсутствия JSTL в деплое).

1. **Проверь `WEB-INF/lib`** в развёрнутом приложении (папка `photogram` у TomEE или `target/photogram`):
   - должны быть `jakarta.servlet.jsp.jstl-api-3.0.0.jar`, `jakarta.servlet.jsp.jstl-3.0.1.jar`, `postgresql-*.jar`, `jbcrypt-0.4.jar`
2. **IntelliJ:** *Build → Build Project*, затем *Build → Build Artifacts → photogram:war → Build*, перезапуск TomEE. В *Run → Edit Configurations → Deployment* — артефакт `photogram:war`, context `/photogram`. Если артефакт не собирается — используй Maven `mvn clean package` и деплой `target/photogram.war`.
3. **Maven:** `mvn clean package`, затем скопировать `target/photogram.war` в `webapps` или задеплоить exploded `target/photogram`.
4. **Очистить work TomEE** (каталог `work` рядом с TomEE) и перезапустить сервер — сброс кэша скомпилированных JSP.
5. **JDK 21+:** в VM options TomEE добавь (если JSP всё ещё падают):
   `--add-opens=java.base/java.lang=ALL-UNNAMED --add-opens=java.base/java.io=ALL-UNNAMED --add-opens=java.base/java.util=ALL-UNNAMED --add-opens=java.rmi/sun.rmi.transport=ALL-UNNAMED`

---

Учебный проект. Не используйте в production без доработки безопасности и инфраструктуры.
