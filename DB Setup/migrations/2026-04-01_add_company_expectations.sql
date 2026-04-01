-- Migration: 2026-04-01
-- Add company_expectations column to PLACEMENT_DRIVE table

ALTER TABLE PLACEMENT_DRIVE
    ADD COLUMN company_expectations TEXT NULL AFTER description;
