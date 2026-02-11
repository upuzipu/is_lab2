-- =============================================
-- ПОЛНЫЙ СКРИПТ ДЛЯ ДОБАВЛЕНИЯ ТЕСТОВОГО ДРАКОНА В POSTGRESQL
-- =============================================

-- 1. НАЧАЛО ТРАНЗАКЦИИ
BEGIN;

-- 2. СОЗДАНИЕ ВРЕМЕННОЙ ТАБЛИЦЫ ДЛЯ ID ПЕЩЕРЫ
DROP TABLE IF EXISTS temp_cave_ids;
CREATE TEMP TABLE temp_cave_ids (cave_id BIGINT);

-- 3. ПРОВЕРКА СУЩЕСТВУЮЩИХ ПЕЩЕР
DO $$
DECLARE
existing_cave_id BIGINT;
    new_cave_id BIGINT;
BEGIN
    -- Проверяем, есть ли подходящая пещера
SELECT id INTO existing_cave_id
FROM dragon_caves
WHERE depth = 15.0 AND number_of_treasures = 200
    LIMIT 1;

IF existing_cave_id IS NULL THEN
        -- Создаем новую пещеру
        INSERT INTO dragon_caves (depth, number_of_treasures, created_date)
        VALUES (15.0, 200, NOW())
        RETURNING id INTO new_cave_id;

INSERT INTO temp_cave_ids (cave_id) VALUES (new_cave_id);
RAISE NOTICE 'Создана новая пещера с ID: %', new_cave_id;
ELSE
        -- Используем существующую пещеру
        INSERT INTO temp_cave_ids (cave_id) VALUES (existing_cave_id);
        RAISE NOTICE 'Используется существующая пещера с ID: %', existing_cave_id;
END IF;
END $$;

-- 4. ДОБАВЛЕНИЕ ТЕСТОВОГО ДРАКОНА
WITH dragon_insert AS (
INSERT INTO dragons (
    name,
    x,
    y,
    creation_date,
    cave_id,
    age,
    character,
    color,
    type,
    head_id,
    killer_id
)
SELECT
    -- Генерируем уникальное имя с timestamp
    'SQL_Inserted_Dragon_' || TO_CHAR(NOW(), 'YYYYMMDD_HH24MISS_MS'),
    25.75,                          -- координата X (real)
    100,                            -- координата Y (integer)
    NOW(),                          -- дата создания
    tci.cave_id,                    -- ID пещеры из временной таблицы
    175,                            -- возраст (> 0)
    'CHAOTIC_EVIL',                 -- характер
    'GOLDEN',                       -- цвет
    'FIRE_BREATH',                  -- тип
    NULL,                           -- head_id (может быть NULL)
    NULL                            -- killer_id (может быть NULL)
FROM temp_cave_ids tci
    RETURNING
        id,
        name,
        age,
        character,
        color,
        type,
        x,
        y,
        creation_date,
        cave_id
)
SELECT
    'ДРАКОН УСПЕШНО ДОБАВЛЕН' as status,
    di.id as dragon_id,
    di.name as dragon_name,
    di.age as dragon_age,
    di.character as dragon_character,
    di.color as dragon_color,
    di.type as dragon_type,
    di.x as coordinate_x,
    di.y as coordinate_y,
    TO_CHAR(di.creation_date, 'DD.MM.YYYY HH24:MI:SS') as creation_date_formatted,
    dc.depth as cave_depth,
    dc.number_of_treasures as cave_treasures
INTO TEMP TABLE insertion_result
FROM dragon_insert di
    JOIN dragon_caves dc ON di.cave_id = dc.id;

-- 5. ПРОВЕРКА ОГРАНИЧЕНИЙ
DO $$
BEGIN
    -- Проверка возраста (должен быть > 0)
    IF EXISTS (SELECT 1 FROM insertion_result WHERE dragon_age <= 0) THEN
        RAISE EXCEPTION 'Нарушение ограничения: возраст должен быть > 0';
END IF;

    -- Проверка обязательных полей
    IF EXISTS (
        SELECT 1 FROM dragons d
        JOIN insertion_result ir ON d.id = ir.dragon_id
        WHERE d.name IS NULL OR d.character IS NULL OR d.age IS NULL
           OR d.x IS NULL OR d.y IS NULL OR d.cave_id IS NULL
    ) THEN
        RAISE EXCEPTION 'Нарушение NOT NULL ограничений';
END IF;

    RAISE NOTICE 'Все ограничения проверены успешно';
END $$;

-- 6. ВЫВОД РЕЗУЛЬТАТОВ
SELECT * FROM insertion_result;

-- 7. ДОПОЛНИТЕЛЬНАЯ ПРОВЕРКА: ПОСЛЕДНИЕ 5 ДРАКОНОВ В БАЗЕ
SELECT
    'ПОСЛЕДНИЕ ДРАКОНЫ В БАЗЕ' as section,
    d.id,
    d.name,
    d.age,
    d.character,
    d.color,
    d.type,
    ROUND(d.x::numeric, 2) as x,
    d.y,
    TO_CHAR(d.creation_date, 'DD.MM.YYYY HH24:MI') as created,
    dc.depth as cave_depth
FROM dragons d
    JOIN dragon_caves dc ON d.cave_id = dc.id
ORDER BY d.creation_date DESC
    LIMIT 5;

-- 8. ПРОВЕРКА ИНДЕКСОВ И СВЯЗЕЙ
SELECT
    'ПРОВЕРКА СВЯЗЕЙ' as section,
    COUNT(d.id) as total_dragons,
    COUNT(DISTINCT d.cave_id) as unique_caves_used,
    MIN(d.age) as min_age,
    MAX(d.age) as max_age,
    AVG(d.age)::integer as avg_age
FROM dragons d;

-- 9. СОЗДАНИЕ ДОПОЛНИТЕЛЬНОГО ДРАКОНА ДЛЯ JMETER ТЕСТОВ
INSERT INTO dragons (
    name, x, y, creation_date, cave_id, age, character, color, type
)
SELECT
    'JMeter_TestDragon_' || EXTRACT(EPOCH FROM NOW())::integer,
        77.77,
    88,
    NOW(),
    cave_id,
    99,
    'NEUTRAL',
    'SILVER',
    'WATER'
FROM temp_cave_ids
         RETURNING id as jmeter_dragon_id, name as jmeter_dragon_name;

-- 10. ИНФОРМАЦИЯ О ДОБАВЛЕННЫХ ДРАКОНАХ
SELECT
    'ИТОГОВАЯ ИНФОРМАЦИЯ' as section,
    (SELECT COUNT(*) FROM dragons WHERE name LIKE 'SQL_Inserted_Dragon%') as sql_dragons_count,
    (SELECT COUNT(*) FROM dragons WHERE name LIKE 'JMeter_TestDragon%') as jmeter_dragons_count,
    (SELECT COUNT(*) FROM dragons) as total_dragons_in_db,
    (SELECT COUNT(*) FROM dragon_caves) as total_caves_in_db;

-- 11. ФИКСАЦИЯ ТРАНЗАКЦИИ
COMMIT;

-- 12. ФИНАЛЬНЫЙ ВЫВОД (после коммита)
SELECT
    '✅ СКРИПТ УСПЕШНО ВЫПОЛНЕН' as result,
    CURRENT_TIMESTAMP as execution_time,
    version() as postgres_version;