INSERT INTO catalogs (id, name, description)
VALUES ('a1111111-1111-1111-1111-111111111111', 'Writing Instruments', 'High-quality pens, pencils, markers, and highlighters.'),
       ('a2222222-2222-2222-2222-222222222222', 'Paper Products', 'Notebooks, copy paper, sticky notes, and envelopes.'),
       ('a3333333-3333-3333-3333-333333333333', 'Office Essentials', 'Staplers, paper clips, hole punches, and desk organizers.');

INSERT INTO products (id, name, description, price, stock_quantity, catalog_id)
VALUES
    (gen_random_uuid(), 'Classic Blue Ballpoint Pen', 'Smooth-writing pen with 0.7mm tip and ergonomic grip.', 1.50, 1000, 'a1111111-1111-1111-1111-111111111111'),
    (gen_random_uuid(), 'Graphite Pencil Set (12pcs)', 'Premium HB pencils, perfect for sketching and writing.', 5.99, 250, 'a1111111-1111-1111-1111-111111111111'),
    (gen_random_uuid(), 'Permanent Marker Black', 'Water-resistant ink, suitable for most surfaces.', 2.25, 400, 'a1111111-1111-1111-1111-111111111111'),
    (gen_random_uuid(), 'A4 Copy Paper (500 Sheets)', 'High-brightness 80gsm paper for laser and inkjet printers.', 7.50, 100, 'a2222222-2222-2222-2222-222222222222'),
    (gen_random_uuid(), 'Spiral Notebook A5', '96 sheets of ruled paper with a durable plastic cover.', 3.49, 300, 'a2222222-2222-2222-2222-222222222222'),
    (gen_random_uuid(), 'Neon Sticky Notes', 'Set of 4 colors, 100 sheets per pad.', 4.20, 150, 'a2222222-2222-2222-2222-222222222222'),
    (gen_random_uuid(), 'Heavy Duty Stapler', 'Metal construction, staples up to 25 sheets at once.', 12.99, 60, 'a3333333-3333-3333-3333-333333333333'),
    (gen_random_uuid(), 'Desktop Hole Punch', 'Adjustable 2-hole punch with waste collection tray.', 8.50, 45, 'a3333333-3333-3333-3333-333333333333'),
    (gen_random_uuid(), 'Steel Paper Clips (100pk)', 'Corrosion-resistant smooth finish, standard size.', 0.99, 500, 'a3333333-3333-3333-3333-333333333333');