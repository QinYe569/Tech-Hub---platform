-- =============================================================================
-- 计算机技术知识聚合与创作分享平台 - 数据库初始化脚本
-- 数据库：tech_share_platform     字符集：utf8mb4
-- 版本：V2.0（P0 定稿：统一内容表 + 资源聚合模型）
--
-- 设计要点：
--   1. article 为「统一内容表」：同时承载站内原创与外部聚合资源
--      - content_type = 1 站内原创 / 2 外部聚合
--      - resource_mode = 1 全文入库 / 2 元数据 + 摘要 + 跳转原站
--   2. 外部资源去重依赖 dedupe_hash（= MD5(规范化原文 URL)），唯一索引兜底；
--      站内原创 dedupe_hash 为 NULL，MySQL 唯一索引允许多个 NULL，互不影响
--   3. role 统一为 TINYINT：0 普通用户 / 1 管理员（不再使用 user/admin 字符串）
--   4. 本脚本可重复执行：先 DROP 再 CREATE，末尾重灌种子数据
--
-- 执行方式：
--   mysql -u root -p < backend/src/main/resources/db/init.sql
-- =============================================================================

CREATE DATABASE IF NOT EXISTS `tech_share_platform`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `tech_share_platform`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `user_behavior`;
DROP TABLE IF EXISTS `article_comment`;
DROP TABLE IF EXISTS `article_like`;
DROP TABLE IF EXISTS `user_collect`;
DROP TABLE IF EXISTS `article`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `content_source`;
DROP TABLE IF EXISTS `user`;

SET FOREIGN_KEY_CHECKS = 1;

-- -----------------------------------------------------------------------------
-- 1. user 用户表
--    与现有代码字段对齐（id / username / password / nickname / email / role /
--    avatar / deleted / create_time / update_time），并补齐 account_status
-- -----------------------------------------------------------------------------
CREATE TABLE `user` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`       VARCHAR(64)  NOT NULL COMMENT '登录账号',
    `password`       VARCHAR(128) NOT NULL COMMENT '密码（MD5 密文，禁止明文）',
    `nickname`       VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    `email`          VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `avatar`         VARCHAR(256) DEFAULT NULL COMMENT '头像地址',
    `role`           TINYINT      NOT NULL DEFAULT 0 COMMENT '角色：0 普通用户，1 管理员',
    `account_status` TINYINT      NOT NULL DEFAULT 0 COMMENT '账号状态：0 启用，1 禁用',
    `deleted`        TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除，1 已删除',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role_status` (`role`, `account_status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- -----------------------------------------------------------------------------
-- 2. content_source 内容源字典表
--    记录聚合来源（CSDN / 掘金 / 博客园 / 官方文档 / 团队原创）
--    allow_auto_fetch 为合规开关，课程项目默认全部 0（只做人工录入，不写自动爬虫）
-- -----------------------------------------------------------------------------
CREATE TABLE `content_source` (
    `source_id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '来源ID',
    `source_name`       VARCHAR(50)  NOT NULL COMMENT '来源名称：CSDN / 掘金 / 博客园 …',
    `source_domain`     VARCHAR(100) NOT NULL COMMENT '来源主域名：csdn.net / juejin.cn …',
    `source_type`       TINYINT      NOT NULL DEFAULT 1 COMMENT '来源类型：1 技术社区，2 官方文档，3 其他',
    `base_url`          VARCHAR(500) DEFAULT NULL COMMENT '来源站点首页',
    `search_url`        VARCHAR(500) DEFAULT NULL COMMENT '来源站内检索链接模板，{keyword} 为关键词占位符',
    `icon`              VARCHAR(500) DEFAULT NULL COMMENT '来源图标地址',
    `description`       VARCHAR(500) DEFAULT NULL COMMENT '来源描述',
    `sort_no`           INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    `allow_auto_fetch`  TINYINT      NOT NULL DEFAULT 0 COMMENT '是否允许自动抓取：0 禁止（仅人工录入），1 允许',
    `policy_note`       VARCHAR(500) DEFAULT NULL COMMENT '合规说明：robots / 服务条款 / 授权情况',
    `status`            TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0 停用，1 启用',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`source_id`),
    UNIQUE KEY `uk_domain` (`source_domain`),
    KEY `idx_source_status` (`status`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '内容源字典表';

-- -----------------------------------------------------------------------------
-- 3. category 技术分类字典表（一级分类即可，标签表留作后续扩展）
-- -----------------------------------------------------------------------------
CREATE TABLE `category` (
    `category_id`   BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称：前端 / 后端 / 数据库 / 算法 …',
    `parent_id`     BIGINT      NOT NULL DEFAULT 0 COMMENT '父分类ID，0 为一级分类',
    `sort_no`       INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    `status`        TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：0 停用，1 启用',
    PRIMARY KEY (`category_id`),
    UNIQUE KEY `uk_name_parent` (`category_name`, `parent_id`),
    KEY `idx_sort` (`sort_no`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '技术分类字典表';

-- -----------------------------------------------------------------------------
-- 4. article 统一内容表（站内原创 + 外部聚合资源共用）
--    关键约束：
--      - uk_dedupe：外部资源按 dedupe_hash 去重，原创为 NULL 不受影响
--      - idx_feed：首页/列表主查询（status + visibility + create_time）
--      - idx_cat_diff：分类 + 难度筛选
-- -----------------------------------------------------------------------------
CREATE TABLE `article` (
    `article_id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '内容ID',
    `title`               VARCHAR(200) NOT NULL COMMENT '标题',
    `summary`             VARCHAR(500) DEFAULT NULL COMMENT '卡片摘要：原创自动截取正文，外部资源取原文摘要',
    `content`             LONGTEXT     DEFAULT NULL COMMENT '正文：原创必填；resource_mode=2 时为 NULL',
    `content_format`      TINYINT      NOT NULL DEFAULT 1 COMMENT '正文格式：1 HTML，2 Markdown，3 纯文本',
    `content_type`        TINYINT      NOT NULL DEFAULT 1 COMMENT '内容类型：1 站内原创，2 外部聚合',
    `resource_mode`       TINYINT      NOT NULL DEFAULT 1 COMMENT '资源形态：1 全文入库，2 元数据+摘要+跳转原站',
    `source_id`           BIGINT       DEFAULT NULL COMMENT '来源ID，站内原创为 NULL',
    `source_url`          VARCHAR(1000) DEFAULT NULL COMMENT '原文链接，站内原创为 NULL',
    `source_author`       VARCHAR(100) DEFAULT NULL COMMENT '原文作者',
    `source_publish_time` DATETIME     DEFAULT NULL COMMENT '原文发布时间',
    `fetch_time`          DATETIME     DEFAULT NULL COMMENT '采集/录入时间',
    `dedupe_hash`         CHAR(32)     DEFAULT NULL COMMENT '去重键：MD5(规范化URL)，站内原创为 NULL',
    `author_id`           BIGINT       DEFAULT NULL COMMENT '站内作者ID，外部资源为 NULL',
    `status`              TINYINT      NOT NULL DEFAULT -1 COMMENT '审核状态：-1 草稿，0 待审核，1 审核通过，2 驳回',
    `reject_reason`       VARCHAR(500) DEFAULT NULL COMMENT '驳回理由',
    `visibility`          TINYINT      NOT NULL DEFAULT 1 COMMENT '可见性：0 私密，1 公开',
    `category_id`         BIGINT       DEFAULT NULL COMMENT '技术分类ID',
    `difficulty`          TINYINT      DEFAULT NULL COMMENT '学习难度：1 入门，2 进阶，3 高阶',
    `is_featured`         TINYINT      NOT NULL DEFAULT 0 COMMENT '平台精选：0 否，1 是（未登录首页兜底）',
    `view_count`          INT          NOT NULL DEFAULT 0 COMMENT '浏览量（冗余计数）',
    `like_count`          INT          NOT NULL DEFAULT 0 COMMENT '点赞数（冗余计数）',
    `collect_count`       INT          NOT NULL DEFAULT 0 COMMENT '收藏数（冗余计数）',
    `comment_count`       INT          NOT NULL DEFAULT 0 COMMENT '评论数（冗余计数）',
    `deleted`             TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除，1 已删除',
    `create_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交/录入时间',
    `update_time`         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`article_id`),
    UNIQUE KEY `uk_dedupe` (`dedupe_hash`),
    KEY `idx_feed` (`status`, `visibility`, `create_time`),
    KEY `idx_cat_diff` (`category_id`, `difficulty`),
    KEY `idx_author` (`author_id`, `status`),
    KEY `idx_source` (`source_id`, `fetch_time`),
    KEY `idx_featured` (`is_featured`, `status`),
    KEY `idx_type_mode` (`content_type`, `resource_mode`),
    KEY `idx_title` (`title`(64)),
    KEY `idx_source_url` (`source_url`(191)),
    CONSTRAINT `fk_article_source` FOREIGN KEY (`source_id`) REFERENCES `content_source` (`source_id`),
    CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`category_id`),
    CONSTRAINT `fk_article_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '统一内容表（站内原创 + 外部聚合资源）';

-- -----------------------------------------------------------------------------
-- 5. user_collect 用户收藏表（多对多中间表）
-- -----------------------------------------------------------------------------
CREATE TABLE `user_collect` (
    `collect_id`   BIGINT   NOT NULL AUTO_INCREMENT COMMENT '收藏记录ID',
    `user_id`      BIGINT   NOT NULL COMMENT '收藏用户ID',
    `article_id`   BIGINT   NOT NULL COMMENT '被收藏内容ID',
    `collect_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`collect_id`),
    UNIQUE KEY `uk_user_article` (`user_id`, `article_id`),
    KEY `idx_article` (`article_id`),
    CONSTRAINT `fk_collect_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_collect_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`article_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户收藏表';

-- -----------------------------------------------------------------------------
-- 6. article_like 文章点赞表（多对多中间表）
-- -----------------------------------------------------------------------------
CREATE TABLE `article_like` (
    `like_id`    BIGINT   NOT NULL AUTO_INCREMENT COMMENT '点赞记录ID',
    `user_id`    BIGINT   NOT NULL COMMENT '点赞用户ID',
    `article_id` BIGINT   NOT NULL COMMENT '被点赞内容ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    PRIMARY KEY (`like_id`),
    UNIQUE KEY `uk_user_article` (`user_id`, `article_id`),
    KEY `idx_article` (`article_id`),
    CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_like_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`article_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '文章点赞表';

-- -----------------------------------------------------------------------------
-- 7. article_comment 文章评论表
--    status 为管理员评论审核/屏蔽提供依据（SRS US-105）
-- -----------------------------------------------------------------------------
CREATE TABLE `article_comment` (
    `comment_id`  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `article_id`  BIGINT       NOT NULL COMMENT '所属内容ID',
    `user_id`     BIGINT       NOT NULL COMMENT '评论用户ID',
    `content`     VARCHAR(500) NOT NULL COMMENT '评论内容（纯文本，入库前已转义与敏感词过滤）',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0 待审核，1 正常，2 已屏蔽',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删除，1 已删除',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    PRIMARY KEY (`comment_id`),
    KEY `idx_article_status` (`article_id`, `status`, `create_time`),
    KEY `idx_user` (`user_id`),
    CONSTRAINT `fk_comment_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`article_id`),
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '文章评论表';

-- -----------------------------------------------------------------------------
-- 8. user_behavior 用户行为日志表
--    behavior_type：1 浏览，2 搜索，3 收藏，4 外链跳转（聚合资源点击原文）
--    未登录用户 user_id 可为 NULL（匿名浏览也计入访问量）
-- -----------------------------------------------------------------------------
CREATE TABLE `user_behavior` (
    `behavior_id`    BIGINT       NOT NULL AUTO_INCREMENT COMMENT '行为ID',
    `user_id`        BIGINT       DEFAULT NULL COMMENT '操作用户ID，未登录为 NULL',
    `article_id`     BIGINT       DEFAULT NULL COMMENT '关联内容ID，搜索行为可为 NULL',
    `source_id`      BIGINT       DEFAULT NULL COMMENT '关联来源ID，便于统计来源贡献',
    `behavior_type`  TINYINT      NOT NULL COMMENT '行为类型：1 浏览，2 搜索，3 收藏，4 外链跳转',
    `duration`       INT          NOT NULL DEFAULT 0 COMMENT '停留时长（秒），浏览行为使用',
    `search_keyword` VARCHAR(200) DEFAULT NULL COMMENT '搜索关键词，仅搜索行为使用',
    `behavior_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '行为发生时间',
    PRIMARY KEY (`behavior_id`),
    KEY `idx_user_type_time` (`user_id`, `behavior_type`, `behavior_time`),
    KEY `idx_article` (`article_id`),
    KEY `idx_keyword_time` (`search_keyword`, `behavior_time`),
    KEY `idx_time` (`behavior_time`),
    CONSTRAINT `fk_behavior_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
    CONSTRAINT `fk_behavior_article` FOREIGN KEY (`article_id`) REFERENCES `article` (`article_id`),
    CONSTRAINT `fk_behavior_source` FOREIGN KEY (`source_id`) REFERENCES `content_source` (`source_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户行为日志表';

-- =============================================================================
-- 种子数据
-- =============================================================================

-- 技术分类（7 个，与开题报告的分类口径一致）
INSERT INTO `category` (`category_id`, `category_name`, `parent_id`, `sort_no`) VALUES
(1, '前端',       0, 10),
(2, '后端',       0, 20),
(3, '操作系统',   0, 30),
(4, '数据库',     0, 40),
(5, '算法',       0, 50),
(6, '计算机网络', 0, 60),
(7, '软件工程',   0, 70);

-- 内容来源（12 个，全部禁止自动抓取，仅人工录入；search_url 供“站外搜索”跳转原站检索）
INSERT INTO `content_source` (`source_id`, `source_name`, `source_domain`, `source_type`, `base_url`, `search_url`, `allow_auto_fetch`, `policy_note`) VALUES
(1,  'CSDN',           'csdn.net',             1, 'https://www.csdn.net',                  'https://so.csdn.net/so/search?q={keyword}',             0, '仅人工录入标题/摘要/链接，不抓取正文，不绕过登录与风控'),
(2,  '掘金',           'juejin.cn',            1, 'https://juejin.cn',                     'https://juejin.cn/search?query={keyword}',              0, '仅人工录入标题/摘要/链接，不抓取正文'),
(3,  '博客园',         'cnblogs.com',          1, 'https://www.cnblogs.com',               'https://zzk.cnblogs.com/s?w={keyword}',                 0, '仅人工录入标题/摘要/链接，不抓取正文'),
(4,  '官方文档',       'spring.io',            2, 'https://docs.spring.io',                'https://spring.io/search?query={keyword}',              0, '官方文档可全文引用，保留来源与原文链接'),
(5,  '团队原创',       'techshare.local',      3, 'http://localhost',                       NULL,                                                   0, '课程小组原创内容，全文入库'),
(6,  '知乎',           'zhihu.com',            1, 'https://www.zhihu.com',                 'https://www.zhihu.com/search?type=content&q={keyword}', 0, '仅收录标题/摘要/链接，正文需登录查看时不抓取'),
(7,  '简书',           'jianshu.com',          1, 'https://www.jianshu.com',               'https://www.jianshu.com/search?q={keyword}',            0, '仅人工录入标题/摘要/链接，不抓取正文'),
(8,  'InfoQ',          'infoq.cn',             1, 'https://www.infoq.cn',                  'https://www.infoq.cn/search?q={keyword}',               0, '仅人工录入标题/摘要/链接，不抓取正文'),
(9,  '开源中国',       'oschina.net',          1, 'https://www.oschina.net',               'https://www.oschina.net/search?scope=all&q={keyword}',  0, '仅人工录入标题/摘要/链接，不抓取正文'),
(10, 'SegmentFault',   'segmentfault.com',     1, 'https://segmentfault.com',              'https://segmentfault.com/search?q={keyword}',           0, '仅人工录入标题/摘要/链接，不抓取正文'),
(11, '51CTO',          '51cto.com',            1, 'https://www.51cto.com',                 'https://so.51cto.com/?keywords={keyword}',              0, '仅人工录入标题/摘要/链接，不抓取正文'),
(12, '阿里云开发者社区', 'developer.aliyun.com', 1, 'https://developer.aliyun.com',          'https://developer.aliyun.com/search?q={keyword}',       0, '仅人工录入标题/摘要/链接，不抓取正文');

-- 账号（密码为 MD5 密文，与 Md5Util.md5() 结果一致）
--   admin / admin123   -> 0192023a7bbd73250516f069df18b500   （管理员，role=1）
--   demo  / 123456     -> e10adc3949ba59abbe56e057f20f883e   （普通用户，role=0）
INSERT INTO `user` (`id`, `username`, `password`, `nickname`, `email`, `role`, `account_status`) VALUES
(1, 'admin', '0192023a7bbd73250516f069df18b500', '平台管理员', 'admin@techshare.local', 1, 0),
(2, 'demo',  'e10adc3949ba59abbe56e057f20f883e', '演示用户',   'demo@techshare.local',  0, 0);

-- -----------------------------------------------------------------------------
-- 演示内容 28 条：
--   22 条 resource_mode=2（外部聚合：元数据 + 摘要 + 跳转原站）
--    6 条 resource_mode=1（全文入库：4 条站内原创 + 2 条官方文档）
--   其中 content_type=2 的外部聚合共 24 条，content_type=1 的站内原创 4 条
--   覆盖 6 个分类 × 3 个难度，状态均为审核通过、公开
-- -----------------------------------------------------------------------------

-- 一、外部聚合资源（resource_mode=2，content_type=2，author_id=NULL）
INSERT INTO `article`
(`title`, `summary`, `content`, `content_format`, `content_type`, `resource_mode`, `source_id`, `source_url`, `source_author`, `source_publish_time`, `fetch_time`, `dedupe_hash`, `author_id`, `status`, `visibility`, `category_id`, `difficulty`, `is_featured`, `view_count`, `like_count`, `collect_count`, `comment_count`) VALUES
('Vue3 组合式 API 从入门到实战', '从 ref/reactive 到生命周期，用一组可运行示例讲清 Vue3 组合式 API 的写法与常见坑。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000001', '前端小周', '2026-03-12 09:20:00', '2026-10-05 10:00:00', MD5('https://juejin.cn/post/7000000000000000001'), NULL, 1, 1, 1, 1, 1, 328, 42, 61, 0),
('CSS Grid 布局完全指南', '一文讲透 Grid 的行列定义、区域命名与响应式适配，附 12 个真实业务布局示例。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000001', '张工', '2026-01-18 14:05:00', '2026-10-05 10:05:00', MD5('https://blog.csdn.net/example/article/details/100000001'), NULL, 1, 1, 1, 2, 0, 512, 66, 88, 0),
('Element Plus 表单校验最佳实践', '整理 el-form 的 rules 写法、动态校验、跨字段校验与错误提示统一处理方案。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000002', '阿蛮', '2026-05-06 11:30:00', '2026-10-06 09:10:00', MD5('https://juejin.cn/post/7000000000000000002'), NULL, 1, 1, 1, 2, 0, 205, 18, 30, 0),
('Spring Boot 自动装配原理剖析', '从 @SpringBootApplication 出发，拆解自动配置类的加载流程与条件注解生效顺序。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000003', '架构笔记', '2026-02-22 20:15:00', '2026-10-06 09:20:00', MD5('https://juejin.cn/post/7000000000000000003'), NULL, 1, 1, 2, 3, 1, 890, 120, 156, 0),
('MyBatis-Plus 分页插件踩坑记录', '记录分页失效、count 语句异常、多数据源下分页插件冲突的定位与修复过程。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000002', '码农老李', '2025-12-09 16:40:00', '2026-10-06 09:25:00', MD5('https://blog.csdn.net/example/article/details/100000002'), NULL, 1, 1, 2, 2, 0, 431, 39, 52, 0),
('JWT 鉴权在前后端分离项目中的落地', '讲清 token 生成、请求头携带、过期续期、无感刷新与登出黑名单的取舍。', NULL, 1, 2, 2, 3, 'https://www.cnblogs.com/example/p/100000003.html', '江南一点雨', '2026-04-11 08:50:00', '2026-10-07 14:00:00', MD5('https://www.cnblogs.com/example/p/100000003.html'), NULL, 1, 1, 2, 2, 1, 276, 33, 40, 0),
('RESTful 接口设计规范清单', '从 URL 命名、状态码、幂等性到版本管理，给出一份可对照检查的接口设计清单。', NULL, 1, 2, 2, 3, 'https://www.cnblogs.com/example/p/100000004.html', '浮生', '2026-06-02 10:10:00', '2026-10-07 14:05:00', MD5('https://www.cnblogs.com/example/p/100000004.html'), NULL, 1, 1, 7, 1, 0, 158, 12, 21, 0),
('MySQL 索引失效的 8 种典型场景', '结合执行计划逐条演示隐式转换、前导模糊、函数运算等导致索引失效的写法。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000005', 'DBA 手记', '2026-01-30 19:00:00', '2026-10-07 14:10:00', MD5('https://blog.csdn.net/example/article/details/100000005'), NULL, 1, 1, 4, 2, 1, 673, 88, 95, 0),
('InnoDB 事务隔离级别与 MVCC', '用一张版本链示意图说明 RC/RR 下快照读与当前读的差异，以及幻读的真实表现。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000004', '存储引擎笔记', '2026-03-28 21:40:00', '2026-10-08 09:00:00', MD5('https://juejin.cn/post/7000000000000000004'), NULL, 1, 1, 4, 3, 0, 744, 97, 110, 0),
('Redis 缓存穿透、击穿、雪崩的应对方案', '对比布隆过滤器、空值缓存、互斥锁、逻辑过期与随机过期时间的适用场景。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000006', '缓存实战', '2026-05-19 13:15:00', '2026-10-08 09:05:00', MD5('https://blog.csdn.net/example/article/details/100000006'), NULL, 1, 1, 4, 2, 1, 921, 143, 168, 0),
('SQL 慢查询定位与优化流程', '从慢日志采集、explain 分析到改写 SQL 与加索引，给出可复用的排查步骤。', NULL, 1, 2, 2, 3, 'https://www.cnblogs.com/example/p/100000006.html', '数据库小课堂', '2025-11-25 15:25:00', '2026-10-08 09:10:00', MD5('https://www.cnblogs.com/example/p/100000006.html'), NULL, 1, 1, 4, 2, 0, 366, 27, 44, 0),
('动态规划入门：从爬楼梯到背包', '用五步法拆解 DP 的状态定义与转移方程，配 10 道由浅入深的练习题。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000007', '算法小站', '2026-02-14 09:00:00', '2026-10-08 09:15:00', MD5('https://blog.csdn.net/example/article/details/100000007'), NULL, 1, 1, 5, 1, 1, 1204, 210, 240, 0),
('二分查找的 4 种写法与边界陷阱', '对比左右闭开区间写法，重点讲死循环与边界溢出的成因。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000005', '刷题日记', '2026-04-03 22:10:00', '2026-10-08 09:20:00', MD5('https://juejin.cn/post/7000000000000000005'), NULL, 1, 1, 5, 2, 0, 487, 51, 63, 0),
('图论最短路算法对比：Dijkstra 与 SPFA', '结合复杂度与适用图类型，说明两种算法的选择依据与实现细节。', NULL, 1, 2, 2, 3, 'https://www.cnblogs.com/example/p/100000007.html', 'ACM 退役选手', '2025-10-08 18:30:00', '2026-10-08 09:25:00', MD5('https://www.cnblogs.com/example/p/100000007.html'), NULL, 1, 1, 5, 3, 0, 233, 19, 28, 0),
('Docker 入门：镜像、容器与数据卷', '用一条命令跑起第一个容器，理解镜像分层与数据持久化的基本用法。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000008', '运维笔记', '2026-03-01 07:45:00', '2026-10-09 09:00:00', MD5('https://blog.csdn.net/example/article/details/100000008'), NULL, 1, 1, 3, 1, 0, 402, 31, 47, 0),
('Nginx 反向代理与负载均衡配置', '给出最小可用的 upstream 配置，说明轮询、权重、ip_hash 的差异。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000006', '后端搬运工', '2026-05-22 12:00:00', '2026-10-09 09:05:00', MD5('https://juejin.cn/post/7000000000000000006'), NULL, 1, 1, 6, 2, 0, 289, 24, 35, 0),
('Linux 常用排查命令速查表', '整理 top、iostat、netstat、ss、lsof、jstack 等命令的高频用法与判读方法。', NULL, 1, 2, 2, 3, 'https://www.cnblogs.com/example/p/100000008.html', '运维老张', '2026-06-18 10:35:00', '2026-10-09 09:10:00', MD5('https://www.cnblogs.com/example/p/100000008.html'), NULL, 1, 1, 3, 2, 0, 615, 72, 90, 0),
('大模型应用开发：RAG 流程拆解', '从文档切分、向量化、召回、重排到提示词拼装，梳理一条最小可运行的 RAG 链路。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000007', 'AI 工程笔记', '2026-07-04 16:20:00', '2026-10-09 09:15:00', MD5('https://juejin.cn/post/7000000000000000007'), NULL, 1, 1, 5, 2, 1, 1056, 176, 205, 0),
('机器学习中的过拟合与正则化', '用一张训练/验证曲线说明过拟合现象，并对比 L1、L2、Dropout 的作用。', NULL, 1, 2, 2, 1, 'https://blog.csdn.net/example/article/details/100000009', '算法工程师小王', '2026-02-08 09:40:00', '2026-10-09 09:20:00', MD5('https://blog.csdn.net/example/article/details/100000009'), NULL, 1, 1, 5, 2, 0, 344, 28, 41, 0),
('Transformer 注意力机制图解', '从 QKV 矩阵运算的角度解释自注意力，并说明多头注意力为何有效。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000008', '深度学习笔记', '2026-06-29 20:00:00', '2026-10-09 09:25:00', MD5('https://juejin.cn/post/7000000000000000008'), NULL, 1, 1, 5, 3, 1, 1388, 246, 278, 0),
('Python 数据分析：Pandas 常用操作清单', '按数据读取、清洗、分组聚合、透视表四类整理最常用的 Pandas 写法。', NULL, 1, 2, 2, 3, 'https://www.cnblogs.com/example/p/100000009.html', '数据小课堂', '2026-01-12 11:15:00', '2026-10-09 09:30:00', MD5('https://www.cnblogs.com/example/p/100000009.html'), NULL, 1, 1, 5, 1, 0, 197, 15, 22, 0),
('前端工程化：Vite 构建原理解析', '解释 Vite 开发期基于 ESM 的按需编译与生产期 Rollup 打包的差异。', NULL, 1, 2, 2, 2, 'https://juejin.cn/post/7000000000000000009', '构建工具研究所', '2026-04-25 15:00:00', '2026-10-09 09:35:00', MD5('https://juejin.cn/post/7000000000000000009'), NULL, 1, 1, 1, 3, 0, 522, 58, 71, 0);

-- 二、全文入库：站内原创（resource_mode=1，content_type=1，author_id=2）
INSERT INTO `article`
(`title`, `summary`, `content`, `content_format`, `content_type`, `resource_mode`, `source_id`, `source_url`, `source_author`, `source_publish_time`, `fetch_time`, `dedupe_hash`, `author_id`, `status`, `visibility`, `category_id`, `difficulty`, `is_featured`, `view_count`, `like_count`, `collect_count`, `comment_count`) VALUES
('手把手搭建 Spring Boot + MyBatis-Plus 项目骨架', '记录课程项目中从零搭建后端骨架的完整步骤：依赖、配置、分层、连通性验证。', '<h2>一、依赖引入</h2><p>在 pom.xml 中引入 spring-boot-starter-web、mybatis-plus-boot-starter、mysql-connector-j、spring-boot-starter-data-redis。</p><h2>二、配置数据源</h2><p>在 application.yml 中配置 MySQL 与 Redis 连接，注意 serverTimezone 与字符集。</p><h2>三、分层结构</h2><pre><code>controller / service / mapper / entity / config / common / utils</code></pre><h2>四、连通性验证</h2><p>编写 /api/health 接口，前端请求成功即说明前后端已打通。</p>', 1, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 2, 1, 1, 2, 1, 1, 96, 14, 20, 0),
('JWT 登录鉴权的完整实现思路', '从登录签发 token 到拦截器校验，梳理课程项目里可落地的最简鉴权方案。', '<h2>一、登录签发</h2><p>校验用户名密码后，将 userId、username、role 写入 claims，设置过期时间并签名。</p><h2>二、请求携带</h2><p>前端 Axios 请求拦截器统一在 Authorization 头写入 token。</p><h2>三、拦截校验</h2><p>后端拦截器解析 token，放入 ThreadLocal 上下文；解析失败返回 401。</p><h2>四、权限区分</h2><p>管理端接口额外校验 role = 1，否则返回 403。</p>', 1, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 2, 1, 1, 2, 2, 1, 148, 22, 33, 0),
('课程项目数据库设计复盘：从 3 张表到 8 张表', '记录统一内容表拆分与聚合字段补充过程中的取舍，包括去重键与索引设计。', '<h2>一、最初的 3 张表</h2><p>user、article、comment 三张表能跑通最小闭环，但无法承载聚合与互动。</p><h2>二、引入统一内容表</h2><p>用 content_type 与 resource_mode 区分原创和外部资源，避免双表 UNION 查询。</p><h2>三、去重键</h2><p>dedupe_hash 取规范化 URL 的 MD5，唯一索引天然防重复导入。</p><h2>四、索引取舍</h2><p>首页查询走 (status, visibility, create_time) 联合索引，筛选走 (category_id, difficulty)。</p>', 1, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 2, 1, 1, 4, 2, 0, 87, 9, 16, 0),
('Redis 热门搜索排行榜的实现记录', '用 ZSet 按天累计搜索关键词，取近 7 天 Top10，并处理同一用户短时重复搜索。', '<h2>一、数据结构选择</h2><p>使用 ZSet，member 为关键词，score 为搜索次数，按天一个 key。</p><h2>二、累加逻辑</h2><p>搜索命中后 ZINCRBY 加一，并设置 7 天过期，避免无限增长。</p><h2>三、去重</h2><p>同一用户同一关键词 10 分钟内只计一次，用 SETNX 临时 key 实现。</p><h2>四、读取</h2><p>合并多个日期 key 的 TopN 后再次排序，返回前 10 条。</p>', 1, 1, 1, NULL, NULL, NULL, NULL, NULL, NULL, 2, 1, 1, 4, 2, 0, 121, 17, 26, 0);

-- 三、全文入库：官方文档（resource_mode=1，content_type=2，source_id=4）
INSERT INTO `article`
(`title`, `summary`, `content`, `content_format`, `content_type`, `resource_mode`, `source_id`, `source_url`, `source_author`, `source_publish_time`, `fetch_time`, `dedupe_hash`, `author_id`, `status`, `visibility`, `category_id`, `difficulty`, `is_featured`, `view_count`, `like_count`, `collect_count`, `comment_count`) VALUES
('Spring Boot 官方文档：自动配置与起步依赖', '官方文档中关于自动配置机制与 starter 依赖组织的说明，适合作为入门索引。', '<h2>Auto-configuration</h2><p>Spring Boot auto-configuration attempts to automatically configure your Spring application based on the jar dependencies that you have added.</p><h2>Starters</h2><p>Starters are a set of convenient dependency descriptors that you can include in your application.</p>', 1, 2, 1, 4, 'https://docs.spring.io/spring-boot/docs/current/reference/html/using.html', 'Spring 官方', '2026-05-01 00:00:00', '2026-10-05 10:30:00', MD5('https://docs.spring.io/spring-boot/docs/current/reference/html/using.html'), NULL, 1, 1, 2, 2, 1, 402, 46, 58, 0),
('MySQL 8.0 官方文档：索引与执行计划', '官方文档对索引使用条件与 EXPLAIN 输出字段的权威说明，排查慢查询必备。', '<h2>Indexes</h2><p>Most MySQL indexes (PRIMARY KEY, UNIQUE, INDEX, and FULLTEXT) are stored in B-trees.</p><h2>EXPLAIN Output</h2><p>The EXPLAIN statement provides information about how MySQL executes statements.</p>', 1, 2, 1, 4, 'https://dev.mysql.com/doc/refman/8.0/en/optimization-indexes.html', 'MySQL 官方', '2026-04-15 00:00:00', '2026-10-05 10:35:00', MD5('https://dev.mysql.com/doc/refman/8.0/en/optimization-indexes.html'), NULL, 1, 1, 4, 2, 0, 355, 40, 49, 0);

-- =============================================================================
-- 数据校验（可手工执行确认）
--   SELECT COUNT(*) FROM article;                          -- 期望 28
--   SELECT resource_mode, COUNT(*) FROM article GROUP BY resource_mode;  -- 1:6 / 2:22
--   SELECT content_type, COUNT(*) FROM article GROUP BY content_type;    -- 1:4 / 2:24
--   SELECT category_id, difficulty, COUNT(*) FROM article GROUP BY category_id, difficulty;
-- =============================================================================

-- -----------------------------------------------------------------------------
-- 演示评论（19 条，供文章详情与后台评论管理展示）
-- -----------------------------------------------------------------------------
INSERT INTO `article_comment` (`article_id`, `user_id`, `content`) VALUES
(1, 2,  '组合式 API 这一段讲得很清楚，setup 里的依赖收集终于理顺了。'),
(1, 1,  '跟着示例改完，逻辑复用确实比选项式舒服。'),
(2, 2,  'CSS Grid 的隐式网格部分能再展开讲讲吗？'),
(2, 1,  'grid-template-areas 的写法很好用，已收藏。'),
(3, 2,  '表单校验按文章配置后一次通过，感谢分享。'),
(4, 1,  '自动装配的流程图很直观，比看源码快多了。'),
(4, 2,  '建议再补一段条件装配的执行顺序。'),
(5, 1,  '分页插件那个坑我也遇到过，改配置就好了。'),
(6, 2,  'JWT 过期刷新这块我们也是这么处理的。'),
(6, 1,  '把令牌存 localStorage 的风险点分析得到位。'),
(7, 1,  '接口规范这份清单可以直接拿去评审用。'),
(8, 2,  '索引失效第 5 条踩过，隐式类型转换太隐蔽。'),
(8, 1,  'EXPLAIN 的 type 字段终于看懂含义了。'),
(9, 2,  '事务隔离级别能不能再补一个案例？'),
(10, 1, 'B+ 树讲得比教材好懂，页分裂那节印象很深。'),
(11, 2, '死锁排查思路实用，先看 innodb status 就对了。'),
(12, 1, 'TCP 三次握手的配图很清楚，复习正好用上。'),
(13, 2, 'HTTP/2 多路复用部分有收获，队头阻塞讲明白了。'),
(14, 1, '动态规划的状态定义总结得很到位，适合入门。');

UPDATE `article` a
SET a.`comment_count` = (
    SELECT COUNT(*) FROM `article_comment` c
    WHERE c.`article_id` = a.`article_id` AND c.`deleted` = 0 AND c.`status` = 1
);
