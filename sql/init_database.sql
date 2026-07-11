-- 1. 创建数据库
CREATE DATABASE IF NOT EXISTS library
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library;

-- 2. 创建图书表
CREATE TABLE IF NOT EXISTS book (
    id          INT AUTO_INCREMENT PRIMARY KEY COMMENT '图书ID',
    bookname    VARCHAR(200)  NOT NULL COMMENT '书名',
    author      VARCHAR(100)  NOT NULL COMMENT '作者',
    price       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格',
    isbn        VARCHAR(20)   DEFAULT '' COMMENT 'ISBN号',
    publisher   VARCHAR(100)  DEFAULT '' COMMENT '出版社',
    quantity    INT           NOT NULL DEFAULT 1 COMMENT '库存数量'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书信息表';

-- 3. 创建用户表
CREATE TABLE IF NOT EXISTS users (
    id              INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username        VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password_hash   VARCHAR(128) NOT NULL COMMENT '密码哈希(SHA-256)',
    email           VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    role            VARCHAR(20)  DEFAULT 'user' COMMENT '角色: admin/user',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 4. 插入默认管理员账户 (密码: admin123)
INSERT INTO users (username, password_hash, email, role) VALUES
('admin', 'af18d507c34be108307fba7a8f97ee0c1ad068493138de166c304856af992fdb', 'admin@library.com', 'admin');

-- 5. 插入示例图书数据
INSERT INTO book (bookname, author, price, isbn, publisher, quantity) VALUES
('红楼梦', '曹雪芹', 59.80, '978-7-02-000220-7', '人民文学出版社', 10),
('三国演义', '罗贯中', 45.00, '978-7-02-000221-4', '人民文学出版社', 8),
('水浒传', '施耐庵', 48.00, '978-7-02-000222-1', '人民文学出版社', 6),
('西游记', '吴承恩', 52.00, '978-7-02-000223-8', '人民文学出版社', 12),
('活着', '余华', 35.00, '978-7-5302-1966-0', '北京十月文艺出版社', 15),
('百年孤独', '加西亚·马尔克斯', 55.00, '978-7-5442-5399-4', '南海出版公司', 7),
('从你的全世界路过', '张嘉佳', 35.00, '978-7-5404-6383-3', '湖南文艺出版社', 20),
('三体', '刘慈欣', 68.00, '978-7-5366-9293-0', '重庆出版社', 25),
('围城', '钱钟书', 36.00, '978-7-02-002475-9', '人民文学出版社', 5),
('平凡的世界', '路遥', 78.00, '978-7-5302-1200-4', '北京十月文艺出版社', 9);
