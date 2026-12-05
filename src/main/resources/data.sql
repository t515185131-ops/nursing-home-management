INSERT INTO sys_role (id, role_name, role_code, description, status, created_at, updated_at)
SELECT 1, '系统管理员', 'ADMIN', '系统全部权限', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE id = 1);

INSERT INTO sys_role (id, role_name, role_code, description, status, created_at, updated_at)
SELECT 2, '护理主管', 'NURSE_MANAGER', '护工排班与老人护理管理', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE id = 2);

INSERT INTO sys_role (id, role_name, role_code, description, status, created_at, updated_at)
SELECT 3, '护工', 'CAREGIVER', '老人日常护理', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE id = 3);

INSERT INTO sys_user (id, username, password, real_name, phone, role_id, status, created_at, updated_at)
SELECT 1, 'admin', '$2a$10$zE0QjeoSVBjV7mYaUOFxYuQ8OqBkJ0AgTayws0duN/qsvyBeByJ1y', '系统管理员', '13800000000', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE id = 1);

INSERT INTO caregiver (id, name, phone, id_card, gender, age, level, specialty, status, hire_date, created_at, updated_at)
SELECT 1, '李秀英', '13900000001', '110101198501010021', 0, 41, '高级', '失能老人照护', 1, '2020-03-15', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM caregiver WHERE id = 1);

INSERT INTO caregiver (id, name, phone, id_card, gender, age, level, specialty, status, hire_date, created_at, updated_at)
SELECT 2, '王建国', '13900000002', '110101197806120033', 1, 48, '中级', '康复护理', 1, '2021-07-01', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM caregiver WHERE id = 2);

INSERT INTO elder (id, name, gender, age, phone, id_card, address, caregiver_id, health_status, room_no, check_in_date, status, created_at, updated_at)
SELECT 1, '张桂兰', 0, 78, '13700000001', '110101194805120045', '北京市海淀区中关村大街1号', 1, '需关注', 'A-101', '2022-05-10', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM elder WHERE id = 1);

INSERT INTO elder (id, name, gender, age, phone, id_card, address, caregiver_id, health_status, room_no, check_in_date, status, created_at, updated_at)
SELECT 2, '刘德福', 1, 82, '13700000002', '110101194402280052', '北京市海淀区中关村大街2号', 2, '健康', 'B-203', '2023-01-08', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM elder WHERE id = 2);
