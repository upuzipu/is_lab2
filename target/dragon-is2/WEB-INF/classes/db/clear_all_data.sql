-- Очистка всех данных из таблиц.
-- Пример: psql -h localhost -U dragon_user -d studs -f src/main/resources/db/clear_all_data.sql
-- CASCADE очищает и dragons, т.к. она ссылается на persons, dragon_heads, dragon_caves.
-- import_operations — история импорта (ЛР2).

TRUNCATE TABLE persons, dragon_heads, dragon_caves, import_operations RESTART IDENTITY CASCADE;
