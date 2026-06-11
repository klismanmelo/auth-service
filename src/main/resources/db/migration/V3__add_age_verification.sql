-- Add role, birth_date, age_category, current_age to users table

ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(50) NOT NULL DEFAULT 'CLIENTE';

ALTER TABLE users ADD COLUMN IF NOT EXISTS birth_date DATE NOT NULL DEFAULT CURRENT_DATE;

ALTER TABLE users ADD COLUMN IF NOT EXISTS age_category VARCHAR(50) NOT NULL DEFAULT 'ADULTO';

ALTER TABLE users ADD COLUMN IF NOT EXISTS current_age INT;

CREATE INDEX IF NOT EXISTS idx_users_birth_date ON users(birth_date);
CREATE INDEX IF NOT EXISTS idx_users_age_category ON users(age_category);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);

-- Trigger to recalculate age_category automatically on INSERT/UPDATE
CREATE OR REPLACE FUNCTION calculate_age_category()
RETURNS TRIGGER AS $$
BEGIN
    NEW.age_category := CASE
        WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, NEW.birth_date)) < 13 THEN 'CRIANCA'
        WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, NEW.birth_date)) < 18 THEN 'ADOLESCENTE'
        WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, NEW.birth_date)) < 65 THEN 'ADULTO'
        ELSE 'SENIOR'
    END;
    NEW.current_age := EXTRACT(YEAR FROM AGE(CURRENT_DATE, NEW.birth_date))::INT;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trigger_calculate_age_category ON users;
CREATE TRIGGER trigger_calculate_age_category
    BEFORE INSERT OR UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION calculate_age_category();

-- Recalculate age_category for existing rows
UPDATE users SET age_category = CASE
    WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, birth_date)) < 13 THEN 'CRIANCA'
    WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, birth_date)) < 18 THEN 'ADOLESCENTE'
    WHEN EXTRACT(YEAR FROM AGE(CURRENT_DATE, birth_date)) < 65 THEN 'ADULTO'
    ELSE 'SENIOR'
END;
