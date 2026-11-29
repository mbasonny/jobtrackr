-- Les horodatages sont manipulés en java.time.Instant : on les stocke avec fuseau horaire.
ALTER TABLE job_applications
    ALTER COLUMN created_at TYPE TIMESTAMP WITH TIME ZONE USING created_at AT TIME ZONE 'UTC',
    ALTER COLUMN updated_at TYPE TIMESTAMP WITH TIME ZONE USING updated_at AT TIME ZONE 'UTC';

