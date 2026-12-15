-- 站外搜索来源扩充：菜鸟教程、OI Wiki、腾讯云开发者社区
-- 执行：mysql -uroot -p tech_share_platform < migrate_source_more.sql
INSERT INTO content_source
    (source_name, source_domain, source_type, base_url, search_url, description,
     sort_no, allow_auto_fetch, policy_note, status)
VALUES
    ('菜鸟教程', 'runoob.com', 1, 'https://www.runoob.com',
     'https://www.runoob.com/?s={keyword}',
     '入门向图文教程站，覆盖前后端、数据库、Linux 与工具链', 15, 0,
     '仅提供检索跳转，不镜像站内教程内容', 1),
    ('OI Wiki', 'oi-wiki.org', 1, 'https://oi-wiki.org',
     'https://oi-wiki.org/search?q={keyword}',
     '算法竞赛向知识库，适合查数据结构与算法模板', 16, 0,
     '仅提供检索跳转，引用时保留原站署名', 1),
    ('腾讯云开发者社区', 'cloud.tencent.com', 1, 'https://cloud.tencent.com/developer',
     'https://cloud.tencent.com/developer/search/article-{keyword}',
     '云原生、后端与运维方向的实践类技术文章', 17, 0,
     '仅提供检索跳转，不抓取正文', 1)
ON DUPLICATE KEY UPDATE
    search_url = VALUES(search_url),
    description = VALUES(description),
    sort_no = VALUES(sort_no),
    status = VALUES(status);