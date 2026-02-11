-- Database functions for special operations
-- Note: These functions assume enum types are created by JPA/EclipseLink
-- If needed, create enum types manually:
-- CREATE TYPE color_enum AS ENUM ('BLACK', 'YELLOW', 'ORANGE', 'BROWN');
-- CREATE TYPE dragon_type_enum AS ENUM ('WATER', 'UNDERGROUND', 'AIR', 'FIRE');
-- CREATE TYPE dragon_character_enum AS ENUM ('CUNNING', 'EVIL', 'GOOD');

-- Function to delete one dragon by type
CREATE OR REPLACE FUNCTION delete_dragon_by_type(dragon_type VARCHAR)
RETURNS BOOLEAN AS $$
DECLARE
    dragon_id INTEGER;
BEGIN
    SELECT id INTO dragon_id
    FROM dragons
    WHERE type::VARCHAR = dragon_type
    LIMIT 1;
    
    IF dragon_id IS NULL THEN
        RETURN FALSE;
    END IF;
    
    DELETE FROM dragons WHERE id = dragon_id;
    RETURN TRUE;
END;
$$ LANGUAGE plpgsql;

-- Function to find dragons by name prefix
CREATE OR REPLACE FUNCTION find_dragons_by_name_prefix(prefix VARCHAR)
RETURNS TABLE (
    id INTEGER,
    name VARCHAR,
    age INTEGER,
    type VARCHAR,
    character VARCHAR,
    color VARCHAR,
    creation_date TIMESTAMP WITH TIME ZONE
) AS $$
BEGIN
    RETURN QUERY
    SELECT d.id, d.name, d.age, d.type::VARCHAR, d.character::VARCHAR, d.color::VARCHAR, d.creation_date
    FROM dragons d
    WHERE d.name LIKE prefix || '%'
    ORDER BY d.id;
END;
$$ LANGUAGE plpgsql;

-- Function to get unique character values
CREATE OR REPLACE FUNCTION get_unique_characters()
RETURNS TABLE (character VARCHAR) AS $$
BEGIN
    RETURN QUERY
    SELECT DISTINCT d.character::VARCHAR
    FROM dragons d
    WHERE d.character IS NOT NULL
    ORDER BY d.character::VARCHAR;
END;
$$ LANGUAGE plpgsql;

-- Function to kill a dragon (set killer)
CREATE OR REPLACE FUNCTION kill_dragon(dragon_id INTEGER, killer_id BIGINT)
RETURNS BOOLEAN AS $$
BEGIN
    UPDATE dragons
    SET killer_id = kill_dragon.killer_id
    WHERE id = dragon_id;
    
    RETURN FOUND;
END;
$$ LANGUAGE plpgsql;

-- Note: For creating killer teams, we'll use regular INSERT operations
-- as teams are just collections of Person entities

