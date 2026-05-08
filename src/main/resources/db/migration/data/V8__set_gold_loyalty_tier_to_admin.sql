UPDATE users
SET loyalty_tier = 'GOLD'
WHERE id IN (
    SELECT user_id
    FROM user_roles
    WHERE role_id IN (
        SELECT id
        FROM roles
        WHERE name = 'ADMIN'
    )
);