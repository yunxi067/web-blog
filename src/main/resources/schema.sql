-- 数据库初始化脚本：个人空间管理系统
-- 请先根据实际需求修改数据库名与字符集

DROP DATABASE IF EXISTS `space_system`;
CREATE DATABASE `space_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `space_system`;

-- 1. 用户表：包括游客、普通用户、管理员
CREATE TABLE IF NOT EXISTS `sys_user` (
    `uid`           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `stu_no`        VARCHAR(32) NOT NULL UNIQUE COMMENT '学号/登录账号',
    `uname`         VARCHAR(64) NOT NULL COMMENT '用户姓名',
    `password`      VARCHAR(128) NOT NULL COMMENT '密码（加密存储）',
    `email`         VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `role`          ENUM('VISITOR','USER','ADMIN') NOT NULL DEFAULT 'USER' COMMENT '角色',
    `status`        ENUM('ACTIVE','FROZEN','DELETED') NOT NULL DEFAULT 'ACTIVE' COMMENT '用户状态',
    `created_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `updated_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB COMMENT='用户表';

-- 2. 空间表：与用户 1:1，对应物理文件夹
CREATE TABLE IF NOT EXISTS `user_space` (
    `sid`           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '空间ID',
    `uid`           BIGINT UNSIGNED NOT NULL UNIQUE COMMENT '关联用户ID',
    `sname`         VARCHAR(128) NOT NULL COMMENT '空间名称',
    `path`          VARCHAR(256) NOT NULL COMMENT '物理路径/相对路径',
    `size_total`    BIGINT UNSIGNED NOT NULL DEFAULT 5242880 COMMENT '总空间大小，默认5MB',
    `size_used`     BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '已用空间大小',
    `status`        ENUM('ACTIVE','FROZEN') NOT NULL DEFAULT 'ACTIVE' COMMENT '空间状态',
    `visit_count`   BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '空间访问次数',
    `download_total`BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '空间下载总量',
    `created_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_space_user FOREIGN KEY (`uid`) REFERENCES `sys_user`(`uid`)
) ENGINE=InnoDB COMMENT='用户空间表';

-- 3. 文件表：记录上传文件及分类信息
CREATE TABLE IF NOT EXISTS `space_file` (
    `fid`           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '文件ID',
    `sid`           BIGINT UNSIGNED NOT NULL COMMENT '所属空间ID',
    `uid`           BIGINT UNSIGNED NOT NULL COMMENT '所属用户ID',
    `file_name`     VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `stored_name`   VARCHAR(255) NOT NULL COMMENT '实际存储名(含UUID)',
    `file_type`     VARCHAR(64) DEFAULT NULL COMMENT '文件类型(MIME)',
    `category`      VARCHAR(64) DEFAULT NULL COMMENT '一级分类',
    `sub_category`  VARCHAR(64) DEFAULT NULL COMMENT '二级分类',
    `file_path`     VARCHAR(512) NOT NULL COMMENT '存储路径',
    `file_size`     BIGINT UNSIGNED NOT NULL COMMENT '文件大小（字节）',
    `download_count`INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '下载次数',
    `status`        ENUM('NORMAL','FROZEN','DELETED') NOT NULL DEFAULT 'NORMAL' COMMENT '文件状态',
    `is_public`     TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否对游客可见',
    `created_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_file_space FOREIGN KEY (`sid`) REFERENCES `user_space`(`sid`),
    CONSTRAINT fk_file_user FOREIGN KEY (`uid`) REFERENCES `sys_user`(`uid`)
) ENGINE=InnoDB COMMENT='空间文件表';

-- 4. 扩容申请表：记录用户扩容申请及审批
CREATE TABLE IF NOT EXISTS `space_expand_apply` (
    `apply_id`      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    `sid`           BIGINT UNSIGNED NOT NULL COMMENT '空间ID',
    `uid`           BIGINT UNSIGNED NOT NULL COMMENT '申请用户ID',
    `download_count`INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '当前下载次数(冗余保存)',
    `current_size`  BIGINT UNSIGNED NOT NULL COMMENT '当前总空间大小',
    `apply_size`    BIGINT UNSIGNED NOT NULL COMMENT '申请扩容后的总大小',
    `reason`        VARCHAR(255) DEFAULT NULL COMMENT '申请理由',
    `status`        ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '审批状态',
    `reviewer_id`   BIGINT UNSIGNED DEFAULT NULL COMMENT '审批管理员ID',
    `review_remark` VARCHAR(255) DEFAULT NULL COMMENT '审批备注',
    `created_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `reviewed_at`   TIMESTAMP NULL DEFAULT NULL COMMENT '审批时间',
    CONSTRAINT fk_apply_space FOREIGN KEY (`sid`) REFERENCES `user_space`(`sid`),
    CONSTRAINT fk_apply_user FOREIGN KEY (`uid`) REFERENCES `sys_user`(`uid`),
    CONSTRAINT fk_apply_reviewer FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user`(`uid`)
) ENGINE=InnoDB COMMENT='空间扩容申请表';

-- 5. 关注表：关注某个空间以获取通知
CREATE TABLE IF NOT EXISTS `space_follow` (
    `id`            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `follower_uid`  BIGINT UNSIGNED NOT NULL COMMENT '关注者用户ID',
    `space_sid`     BIGINT UNSIGNED NOT NULL COMMENT '被关注空间ID',
    `created_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_follow (`follower_uid`,`space_sid`),
    CONSTRAINT fk_follow_user FOREIGN KEY (`follower_uid`) REFERENCES `sys_user`(`uid`),
    CONSTRAINT fk_follow_space FOREIGN KEY (`space_sid`) REFERENCES `user_space`(`sid`)
) ENGINE=InnoDB COMMENT='空间关注表';

-- 6. 通知表：站内消息（托盘/邮件模拟）
CREATE TABLE IF NOT EXISTS `notification` (
    `id`            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `uid`           BIGINT UNSIGNED NOT NULL COMMENT '接收用户ID',
    `type`          VARCHAR(32) NOT NULL COMMENT '通知类型',
    `title`         VARCHAR(128) NOT NULL COMMENT '标题',
    `content`       VARCHAR(512) NOT NULL COMMENT '内容',
    `is_read`       TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
    `created_at`    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (`uid`) REFERENCES `sys_user`(`uid`)
) ENGINE=InnoDB COMMENT='通知表';

-- 7. 示例管理员账号（密码需替换为加密后的）
INSERT INTO `sys_user` (`stu_no`, `uname`, `password`, `email`, `role`)
VALUES ('admin', '系统管理员', '{bcrypt}admin123', 'admin@example.com', 'ADMIN');


