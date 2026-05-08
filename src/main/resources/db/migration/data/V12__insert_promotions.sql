INSERT INTO promotions (id, name, type, discount_percentage, start_date, end_date, is_active, catalog_id)
VALUES
    (gen_random_uuid(), 'Spring Paper Fest', 'CATEGORY_BASED', 15.00, '2026-05-01 00:00:00', '2026-05-31 23:59:59', true, 'a2222222-2222-2222-2222-222222222222'),
    (gen_random_uuid(), 'May Global Sale', 'TIME_BASED', 10.00, '2026-05-01 00:00:00', '2026-05-15 23:59:59', true, NULL),
    (gen_random_uuid(), 'Back to School - Writing', 'CATEGORY_BASED', 20.00, '2026-08-15 00:00:00', '2026-09-15 23:59:59', true, 'a1111111-1111-1111-1111-111111111111'),
    (gen_random_uuid(), 'Office Essentials Clearance', 'CATEGORY_BASED', 25.00, '2026-01-01 00:00:00', '2026-12-31 23:59:59', false, 'a3333333-3333-3333-3333-333333333333');
