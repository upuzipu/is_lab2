# Как зайти в БД и добавить колонку team_name

В проекте используется PostgreSQL. Параметры подключения берутся из настройки datasource в WildFly/Payara (обычно хост, порт **5432**, база **studs**, пользователь и пароль, которые вы задавали при создании источника данных).

## Способ 1: Терминал (psql)

1. Установите клиент PostgreSQL, если его ещё нет:
   - **macOS:** `brew install libpq` или `brew install postgresql@15`
   - **Linux:** `sudo apt install postgresql-client` (Ubuntu/Debian)
   - **Windows:** установщик с https://www.postgresql.org/download/windows/ (в комплекте есть psql)

2. Подключитесь к базе (подставьте свои **хост**, **пользователя**, **базу** и при запросе введите пароль):

   ```bash
   psql -h localhost -p 5432 -U dragon_user -d studs
   ```

   Если база на другом сервере (например, `pg`), замените `localhost` на `pg`:

   ```bash
   psql -h pg -p 5432 -U ваш_логин -d studs
   ```

3. В консоли `psql` выполните:

   ```sql
   ALTER TABLE persons ADD COLUMN IF NOT EXISTS team_name VARCHAR(255);
   ```

4. Выйти: `\q`

## Способ 2: Выполнить SQL-файл из терминала

Из корня проекта (или укажите полный путь к файлу):

```bash
psql -h localhost -p 5432 -U dragon_user -d studs -f src/main/resources/db/add_team_name.sql
```

Пароль запросит интерактивно (если не задан переменной `PGPASSWORD`).

## Способ 3: GUI (pgAdmin, DBeaver, DataGrip и т.п.)

1. Установите программу, например:
   - **DBeaver:** https://dbeaver.io/ (бесплатно)
   - **pgAdmin:** https://www.pgadmin.org/

2. Создайте подключение:
   - Host: `localhost` (или ваш хост, например `pg`)
   - Port: `5432`
   - Database: `studs`
   - Username / Password: те же, что в datasource приложения

3. Откройте окно выполнения SQL (Query Tool / SQL Editor) и выполните:

   ```sql
   ALTER TABLE persons ADD COLUMN IF NOT EXISTS team_name VARCHAR(255);
   ```

---

**Откуда взять хост, пользователя и базу:**  
Они заданы в datasource вашего сервера приложений (WildFly или Payara). В документации проекта по умолчанию указаны: база `studs`, пользователь `dragon_user`, хост `localhost` или `pg`. Если вы настраивали свой URL и логин — используйте их.
