UPDATE users u
JOIN user_roles ur ON u.id = ur.user_id
JOIN roles r ON ur.role_id = r.id
SET u.loyalty_tier = 'GOLD'
WHERE r.name = 'ADMIN';