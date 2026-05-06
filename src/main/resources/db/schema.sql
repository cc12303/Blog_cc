-- =============================================
-- Blog CC Database Schema (MySQL 5.7 compatible)
-- Run manually: mysql -u root -p < schema.sql
-- Or auto-run by Spring Boot spring.sql.init
-- =============================================

-- =============================================
-- Role table: system roles
-- =============================================
CREATE TABLE IF NOT EXISTS `role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `role_name`   VARCHAR(50)  NOT NULL            COMMENT 'Role display name',
    `role_code`   VARCHAR(50)  NOT NULL            COMMENT 'Role code (e.g. ROLE_SUPER_ADMIN)',
    `description` VARCHAR(255) DEFAULT NULL        COMMENT 'Role description',
    `created_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `updated_at`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`     TINYINT(1)   DEFAULT 0           COMMENT 'Logical delete flag (0: normal, 1: deleted)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    UNIQUE KEY `uk_role_name` (`role_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='System role table';

-- =============================================
-- User table: system users
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `username`   VARCHAR(50)  NOT NULL            COMMENT 'Login username',
    `password`   VARCHAR(255) NOT NULL            COMMENT 'Encrypted password',
    `nickname`   VARCHAR(50)  DEFAULT NULL        COMMENT 'Display nickname',
    `email`      VARCHAR(100) DEFAULT NULL        COMMENT 'Email address',
    `avatar`     VARCHAR(255) DEFAULT NULL        COMMENT 'Avatar URL',
    `role_id`    BIGINT       DEFAULT NULL        COMMENT 'Associated role ID',
    `status`     TINYINT(1)   DEFAULT 1           COMMENT 'Account status (0: disabled, 1: enabled)',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`    TINYINT(1)   DEFAULT 0           COMMENT 'Logical delete flag (0: normal, 1: deleted)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='System user table';

-- =============================================
-- Post table: blog posts/articles
-- =============================================
CREATE TABLE IF NOT EXISTS `post` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'Primary key',
    `title`      VARCHAR(200) NOT NULL            COMMENT 'Post title',
    `content`    LONGTEXT     DEFAULT NULL        COMMENT 'Post content (HTML/Markdown)',
    `summary`    VARCHAR(500) DEFAULT NULL        COMMENT 'Post summary / excerpt',
    `author_id`  BIGINT       NOT NULL            COMMENT 'Author user ID',
    `status`     TINYINT(1)   DEFAULT 1           COMMENT 'Post status (0: draft, 1: published)',
    `view_count` INT          DEFAULT 0           COMMENT 'View count',
    `created_at` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    `updated_at` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    `deleted`    TINYINT(1)   DEFAULT 0           COMMENT 'Logical delete flag (0: normal, 1: deleted)',
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_created_at` (`created_at`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='Blog post table';

-- =============================================
-- Init default roles
-- =============================================
INSERT IGNORE INTO `role` (`role_name`, `role_code`, `description`) VALUES
('超级管理员', 'ROLE_SUPER_ADMIN', '拥有系统全部权限'),
('管理员',     'ROLE_ADMIN',       '拥有管理权限'),
('普通用户',   'ROLE_USER',        '普通注册用户');

-- =============================================
-- Default super admin user is created by DataInitializer at runtime
-- (username: admin, password: admin123456)
-- =============================================
