CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(254) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    CONSTRAINT email_normalized CHECK (email = lower(email))
);
CREATE TABLE people (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    name VARCHAR(120) NOT NULL CHECK (length(trim(name)) > 0)
);
CREATE INDEX people_owner_name_idx ON people(user_id, lower(name));
CREATE TABLE occasions (
    id UUID PRIMARY KEY,
    person_id UUID NOT NULL REFERENCES people(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL CHECK (type IN ('BIRTHDAY', 'ANNIVERSARY', 'CUSTOM')),
    title VARCHAR(100) NOT NULL CHECK (length(trim(title)) > 0),
    month INTEGER NOT NULL CHECK (month BETWEEN 1 AND 12),
    day INTEGER NOT NULL,
    original_year INTEGER CHECK (original_year BETWEEN 1 AND 9998),
    category VARCHAR(40) NOT NULL CHECK (length(trim(category)) > 0),
    notes VARCHAR(2000) NOT NULL DEFAULT '',
    CONSTRAINT valid_month_day CHECK (day BETWEEN 1 AND EXTRACT(DAY FROM
        (make_date(2000, month, 1) + interval '1 month - 1 day'))),
    CONSTRAINT valid_original_date CHECK (original_year IS NULL OR month <> 2 OR day <> 29
        OR (original_year % 4 = 0 AND (original_year % 100 <> 0 OR original_year % 400 = 0)))
);
CREATE INDEX occasions_person_idx ON occasions(person_id);
CREATE INDEX occasions_category_month_idx ON occasions(category, month);

-- Clamping to the month's final day makes Feb 29 recur on Feb 28 in non-leap years.
CREATE FUNCTION annual_date(m INTEGER, d INTEGER, y INTEGER) RETURNS DATE
LANGUAGE SQL IMMUTABLE STRICT AS $$
    SELECT make_date(y, m, LEAST(d, EXTRACT(DAY FROM
        (make_date(y, m, 1) + interval '1 month - 1 day'))::integer));
$$;
CREATE FUNCTION next_occurrence(m INTEGER, d INTEGER, ref DATE) RETURNS DATE
LANGUAGE SQL IMMUTABLE STRICT AS $$
    SELECT CASE WHEN annual_date(m, d, EXTRACT(YEAR FROM ref)::integer) >= ref
      THEN annual_date(m, d, EXTRACT(YEAR FROM ref)::integer)
      ELSE annual_date(m, d, EXTRACT(YEAR FROM ref)::integer + 1) END;
$$;
