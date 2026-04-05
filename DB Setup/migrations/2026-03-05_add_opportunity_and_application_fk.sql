-- Migration: Filter Published Placement Drives without Application Rounds
-- This script demonstrates the SQL equivalent of the provided JPQL query.

SELECT 
    d.* 
FROM 
    placement_drive d
WHERE 
    d.is_published = TRUE 
    AND d.status = 'PUBLISHED'
    AND (d.application_deadline IS NULL OR d.application_deadline > CURRENT_TIMESTAMP)
    AND NOT EXISTS (
        SELECT 
            1 
        FROM 
            drive_round r 
        WHERE 
            r.drive_id = d.drive_id
    );

SELECT * from application;

select * from drive_round;

SELECT * from placement_drive;

SELECT * FROM student;

SELECT * FROM faculty_mentor;