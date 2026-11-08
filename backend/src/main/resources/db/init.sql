-- 数据库初始化脚本
-- 数据库：tech_share_platform

CREATE DATABASE IF NOT EXISTS tech_share_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE tech_share_platform;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username` VARCHAR(64) NOT NULL COMMENT '登录账号',
    `password` VARCHAR(128) NOT NULL COMMENT '密码（MD5）',
    `nickname` VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `role` VARCHAR(16) NOT NULL DEFAULT 'user' COMMENT '角色：user / admin',
    `avatar` VARCHAR(256) DEFAULT NULL COMMENT '头像地址',
    `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 后续：资源表、文章表、收藏表、点赞表、评论表、搜索日志表、浏览记录表，按概要设计继续建
