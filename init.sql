-- =====================================================================
-- 图书管理系统：一键建库建表 + 插入测试数据
-- 适用数据库：MySQL 8.0+
-- =====================================================================

-- 0. 创建数据库 books（如果不存在）
CREATE DATABASE IF NOT EXISTS books DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE books;

-- =====================================================================
-- 1. 用户表 user
-- =====================================================================
DROP TABLE IF EXISTS borrow_records;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS user;

CREATE TABLE IF NOT EXISTS user (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（未加密，便于演示敏感信息泄露漏洞）',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入测试账号（3个，密码全是 123456）
INSERT INTO user (username, password) VALUES
('user1', '123456'),
('user2', '123456'),
('admin', '123456');

-- =====================================================================
-- 2. 图书表 books
-- =====================================================================
CREATE TABLE IF NOT EXISTS books (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    book_name VARCHAR(200) NOT NULL COMMENT '图书名称',
    book_type VARCHAR(50) DEFAULT NULL COMMENT '图书类型',
    publishing_house VARCHAR(100) DEFAULT NULL COMMENT '出版社',
    author VARCHAR(50) DEFAULT NULL COMMENT '作者',
    INDEX idx_book_name (book_name),
    INDEX idx_author (author)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 插入 12 本测试图书
INSERT INTO books (book_name, book_type, publishing_house, author) VALUES
('红楼梦',            '古典文学', '人民文学出版社', '曹雪芹'),
('三国演义',          '古典文学', '人民文学出版社', '罗贯中'),
('水浒传',            '古典文学', '人民文学出版社', '施耐庵'),
('西游记',            '古典文学', '人民文学出版社', '吴承恩'),
('三体1',             '科幻小说', '重庆出版社',     '刘慈欣'),
('三体2：黑暗森林',    '科幻小说', '重庆出版社',     '刘慈欣'),
('三体3：死神永生',    '科幻小说', '重庆出版社',     '刘慈欣'),
('活着',              '当代文学', '作家出版社',     '余华'),
('百年孤独',          '外国文学', '南海出版公司',   '加西亚·马尔克斯'),
('深入理解计算机系统', '计算机',   '机械工业出版社', 'Randal E. Bryant'),
('Java编程思想',       '计算机',   '机械工业出版社', 'Bruce Eckel'),
('算法导论',           '计算机',   '机械工业出版社', 'Thomas H. Cormen');

-- =====================================================================
-- 3. 借阅记录表 borrow_records
-- =====================================================================
CREATE TABLE IF NOT EXISTS borrow_records (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id INT NOT NULL COMMENT '用户ID',
    book_id INT NOT NULL COMMENT '图书ID',
    borrow_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
    return_time DATETIME DEFAULT NULL COMMENT '归还时间',
    status VARCHAR(20) DEFAULT '借阅中' COMMENT '状态：借阅中/已归还/逾期',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- 插入 5 条测试借阅记录
INSERT INTO borrow_records (user_id, book_id, borrow_time, status) VALUES
(1, 1,  DATE_SUB(NOW(), INTERVAL 7 DAY),  '借阅中'),
(1, 5,  DATE_SUB(NOW(), INTERVAL 3 DAY),  '借阅中'),
(2, 6,  DATE_SUB(NOW(), INTERVAL 10 DAY), '借阅中'),
(2, 9,  DATE_SUB(NOW(), INTERVAL 20 DAY), '已归还'),
(3, 11, DATE_SUB(NOW(), INTERVAL 5 DAY),  '借阅中');
