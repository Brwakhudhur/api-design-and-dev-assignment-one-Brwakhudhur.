-- ============================================
-- Fix Discount Code Expiry Dates
-- Run this to make all discount codes valid for testing
-- Current Date: March 5, 2026
-- ============================================

USE pettopia_api;

-- Update PETLOVE10 to expire on Dec 31, 2026
UPDATE discount_codes
SET expiry_date = '2026-12-31',
    updated_at = NOW()
WHERE code = 'PETLOVE10';

-- Update BOWHAUS5 to expire on Jan 31, 2027
UPDATE discount_codes
SET expiry_date = '2027-01-31',
    updated_at = NOW()
WHERE code = 'BOWHAUS5';

-- Update FIRSTORDER15 to expire on Dec 31, 2027
UPDATE discount_codes
SET expiry_date = '2027-12-31',
    updated_at = NOW()
WHERE code = 'FIRSTORDER15';

-- Update LOYALTY25 to expire on Mar 1, 2027
UPDATE discount_codes
SET expiry_date = '2027-03-01',
    updated_at = NOW()
WHERE code = 'LOYALTY25';

-- Reactivate SUMMER2025 for testing (valid June-Aug 2026)
UPDATE discount_codes
SET active = 1,
    expiry_date = '2026-08-31',
    start_date = '2026-06-01',
    updated_at = NOW()
WHERE code = 'SUMMER2025';

-- Verify the updates
SELECT
    code,
    start_date,
    expiry_date,
    active,
    CASE
        WHEN expiry_date < CURDATE() THEN '❌ EXPIRED'
        WHEN start_date > CURDATE() THEN '⏳ NOT YET STARTED'
        WHEN active = 0 THEN '❌ INACTIVE'
        ELSE '✅ VALID'
    END AS status
FROM discount_codes
ORDER BY discount_id;

