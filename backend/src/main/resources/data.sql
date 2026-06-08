INSERT INTO users (username, password, first_name, last_name, email, role, status, created_at)
SELECT 'admin', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.',
       'Admin', 'System', 'admin@sitapp.com', 'ADMIN', 'ACTIVE', NOW()
    WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');