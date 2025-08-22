-- garantir default e not null em attempts
ALTER TABLE email_verification_code
    ALTER COLUMN attempts SET DEFAULT 0;

UPDATE email_verification_code
SET attempts = 0
WHERE attempts IS NULL;

ALTER TABLE email_verification_code
    ALTER COLUMN attempts SET NOT NULL;

-- (opcional mas recomendável) defaults para datas
ALTER TABLE email_verification_code
    ALTER COLUMN created_at SET DEFAULT NOW();

-- Se houver linhas antigas com created_at NULL:
UPDATE email_verification_code
SET created_at = NOW()
WHERE created_at IS NULL;
