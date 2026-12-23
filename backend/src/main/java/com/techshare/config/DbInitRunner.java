package com.techshare.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 启动时自动补齐旧库缺失的列，并做幂等的数据迁移，避免手动执行 SQL。
 * 已存在的列与已迁移的数据会跳过，可重复执行。
 */
@Component
public class DbInitRunner implements CommandLineRunner {

    private static final Map<String, String> SEARCH_URL_TEMPLATES = new LinkedHashMap<>();

    static {
        SEARCH_URL_TEMPLATES.put("csdn.net", "https://so.csdn.net/so/search?q={keyword}");
        SEARCH_URL_TEMPLATES.put("juejin.cn", "https://juejin.cn/search?query={keyword}");
        SEARCH_URL_TEMPLATES.put("cnblogs.com", "https://zzk.cnblogs.com/s?w={keyword}");
        SEARCH_URL_TEMPLATES.put("spring.io", "https://spring.io/search?query={keyword}");
        SEARCH_URL_TEMPLATES.put("runoob.com", "https://www.runoob.com/?s={keyword}");
        SEARCH_URL_TEMPLATES.put("liaoxuefeng.com", "https://www.bing.com/search?q=site:liaoxuefeng.com+{keyword}");
        SEARCH_URL_TEMPLATES.put("developer.mozilla.org", "https://developer.mozilla.org/zh-CN/search?q={keyword}");
        SEARCH_URL_TEMPLATES.put("cn.vuejs.org", "https://www.bing.com/search?q=site:cn.vuejs.org+{keyword}");
        SEARCH_URL_TEMPLATES.put("baomidou.com", "https://www.bing.com/search?q=site:baomidou.com+{keyword}");
        SEARCH_URL_TEMPLATES.put("oi-wiki.org", "https://oi-wiki.org/search?q={keyword}");
        SEARCH_URL_TEMPLATES.put("cn.vitejs.dev", "https://www.bing.com/search?q=site:cn.vitejs.dev+{keyword}");
        SEARCH_URL_TEMPLATES.put("element-plus.org", "https://www.bing.com/search?q=site:element-plus.org+{keyword}");
        SEARCH_URL_TEMPLATES.put("es6.ruanyifeng.com", "https://www.bing.com/search?q=site:es6.ruanyifeng.com+{keyword}");
        SEARCH_URL_TEMPLATES.put("jalammar.github.io", "https://www.bing.com/search?q=site:jalammar.github.io+{keyword}");
    }

    private final JdbcTemplate jdbcTemplate;

    public DbInitRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        ensureColumn("content_source", "search_url", "VARCHAR(500) DEFAULT NULL COMMENT '来源站内检索链接模板，{keyword} 为关键词占位符'");
        ensureColumn("content_source", "icon", "VARCHAR(500) DEFAULT NULL COMMENT '来源图标地址'");
        ensureColumn("content_source", "description", "VARCHAR(500) DEFAULT NULL COMMENT '来源描述'");
        ensureColumn("content_source", "sort_no", "INT NOT NULL DEFAULT 0 COMMENT '排序号'");
        ensureColumn("user_behavior", "duration", "INT NOT NULL DEFAULT 0 COMMENT '停留时长（秒）'");
        ensureColumn("article", "content_note", "TEXT NULL COMMENT '内容速览：链接型资源详情页要点解读'");

        migrateCategories();
        migrateSearchUrls();
        executeScript("db/migrate_content_note_data.sql");
        seedArticlesV2();
    }

    private void ensureColumn(String table, String column, String ddl) {
        List<Map<String, Object>> cols = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM information_schema.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                table, column);
        if (cols.isEmpty()) {
            jdbcTemplate.execute("ALTER TABLE `" + table + "` ADD COLUMN `" + column + "` " + ddl);
        }
    }

    /**
     * 旧库分类为 1前端/2后端/3数据库/4算法/5运维/6人工智能，
     * 新版本统一为 13 个分类，这里把旧分类数据映射到新分类 ID。
     */
    private void migrateCategories() {
        List<String> names = jdbcTemplate.queryForList(
                "SELECT category_name FROM category WHERE category_id IN (3,4,5,6) ORDER BY category_id", String.class);
        boolean legacy = names.size() == 4
                && "数据库".equals(names.get(0))
                && "算法".equals(names.get(1))
                && "运维".equals(names.get(2))
                && "人工智能".equals(names.get(3));
        if (legacy) {
            jdbcTemplate.update("UPDATE category SET category_name = CONCAT('__tmp_', category_id) WHERE category_id IN (3,4,5,6)");
        }
        jdbcTemplate.update("INSERT INTO category (category_id, category_name, parent_id, sort_no, status) VALUES " +
                "(7,'软件工程',0,70,1),(8,'人工智能',0,80,1),(9,'大数据',0,90,1),(10,'云原生与运维',0,100,1)," +
                "(11,'信息安全',0,110,1),(12,'移动开发',0,120,1),(13,'测试与质量',0,130,1) " +
                "ON DUPLICATE KEY UPDATE category_name=VALUES(category_name), sort_no=VALUES(sort_no), status=1");
        if (legacy) {
            jdbcTemplate.update("UPDATE category SET category_name='操作系统', sort_no=30 WHERE category_id=3");
            jdbcTemplate.update("UPDATE category SET category_name='数据库', sort_no=40 WHERE category_id=4");
            jdbcTemplate.update("UPDATE category SET category_name='算法', sort_no=50 WHERE category_id=5");
            jdbcTemplate.update("UPDATE category SET category_name='计算机网络', sort_no=60 WHERE category_id=6");
            jdbcTemplate.update("UPDATE category SET sort_no=10 WHERE category_id=1");
            jdbcTemplate.update("UPDATE category SET sort_no=20 WHERE category_id=2");
            jdbcTemplate.update("UPDATE article SET category_id = 8 WHERE category_id = 6");
            jdbcTemplate.update("UPDATE article SET category_id = 10 WHERE category_id = 5");
            jdbcTemplate.update("UPDATE article SET category_id = 5 WHERE category_id = 4");
            jdbcTemplate.update("UPDATE article SET category_id = 4 WHERE category_id = 3");
        }
    }

    private void migrateSearchUrls() {
        for (Map.Entry<String, String> entry : SEARCH_URL_TEMPLATES.entrySet()) {
            jdbcTemplate.update(
                    "UPDATE content_source SET search_url = ? WHERE source_domain = ? " +
                            "AND (search_url IS NULL OR search_url = '')",
                    entry.getValue(), entry.getKey());
        }
    }

    private void seedArticlesV2() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM article WHERE title = ?",
                Integer.class, "Vue3 响应式原理：Proxy 到底拦截了什么");
        if (count == null || count == 0) {
            executeScript("db/seed_articles_v2.sql");
        }
    }

    private void executeScript(String path) {
        try (Connection connection = jdbcTemplate.getDataSource().getConnection()) {
            ScriptUtils.executeSqlScript(connection,
                    new EncodedResource(new ClassPathResource(path), StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("执行数据库脚本失败: " + path, e);
        }
    }
}
