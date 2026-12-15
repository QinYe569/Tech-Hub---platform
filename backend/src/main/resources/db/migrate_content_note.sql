-- 链接型资源详情页“内容速览”字段
-- 执行：mysql -uroot -p tech_share_platform < migrate_content_note.sql
ALTER TABLE article
    ADD COLUMN content_note TEXT NULL COMMENT '内容速览：链接型资源详情页要点解读' AFTER source_url;