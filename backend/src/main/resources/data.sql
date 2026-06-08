INSERT INTO users (username, password, first_name, last_name, email, role, status, created_at)
SELECT 'admin', '$2a$10$6cFEiz3TR2cptt7V18JFHOyvF39pQrSwjWuLtmmgWuMm5SQ0QuXM6',
       'Admin', 'System', 'admin@sitapp.com', 'ADMIN', 'ACTIVE', NOW()
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');