INSERT IGNORE INTO sys_user(username, password, nickname, role, banned, create_time, update_time)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '系统管理员', 'ADMIN', 0, NOW(), NOW());

INSERT INTO course(title, intro, cover_url, difficulty, category, published, sort_order, create_time, update_time)
VALUES ('Java 入门到实践', '面向新手的 Java 基础课程', '', '初级', '后端开发', 1, 1, NOW(), NOW()),
       ('算法思维训练', '包含排序与查找核心思想', '', '中级', '算法', 1, 2, NOW(), NOW());

INSERT INTO chapter(course_id, title, content_type, content_value, sort_order, create_time, update_time)
VALUES (1, 'Java 环境与基础语法', 'article', '本章介绍 Java 环境搭建与基础语法。', 1, NOW(), NOW()),
       (1, '面向对象核心概念', 'video', 'https://example.com/java-oop.mp4', 2, NOW(), NOW()),
       (2, '冒泡排序可视化入口', 'algorithm_lab', '/algorithm-lab?algo=bubble', 1, NOW(), NOW());
