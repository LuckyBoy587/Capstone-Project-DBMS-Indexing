select * from placement_drive;
SELECT * FROM PLACEMENT_DRIVE d
WHERE NOT EXISTS (
    SELECT 1 FROM DRIVE_ROUND r 
    WHERE r.drive_id = d.drive_id
);
