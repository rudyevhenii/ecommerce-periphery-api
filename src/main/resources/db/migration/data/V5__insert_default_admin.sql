-- password: admin123
INSERT INTO users (id, email, password, first_name, last_name, created_at)
VALUES ('22222222-2222-2222-2222-222222222222',
        'admin@system.com',
        '{bcrypt}$2a$10$.Msxhb8QIz6xQbmEiY1NUOebNDIu4mOVOgCbUFkbn1M1etwysGL3S',
        'System',
        'Admin',
        CURRENT_TIMESTAMP);

INSERT INTO user_roles (user_id, role_id)
VALUES ('22222222-2222-2222-2222-222222222222',
        '00000000-0000-0000-0000-000000000000');
