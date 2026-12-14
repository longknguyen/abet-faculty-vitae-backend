ALTER TABLE professor ADD COLUMN vitae_started BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE professor
SET vitae_started = TRUE
WHERE id IN (
    SELECT professor_id FROM education
    UNION ALL SELECT professor_id FROM experience
    UNION ALL SELECT professor_id FROM credential
    UNION ALL SELECT professor_id FROM professional_development
    UNION ALL SELECT professor_id FROM contribution
    UNION ALL SELECT professor_id FROM faculty_cycle_record
        WHERE status <> 'DRAFT' OR content_revision > 1
    UNION ALL SELECT cycle_record.professor_id
        FROM cv_upload upload
        JOIN faculty_cycle_record cycle_record ON cycle_record.id = upload.faculty_cycle_record_id
);
