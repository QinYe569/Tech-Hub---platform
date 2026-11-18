package com.techshare.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 启动时自动补齐旧库缺失的列，避免手动执行 ALTER。
 * 已存在的列会跳过，可重复执行。
 */
@Component
public class DbInitRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DbInitRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        ensureColumn("content_source", "icon", "VARCHAR(500) DEFAULT NULL COMMENT '来源图标地址'");
        ensureColumn("content_source", "description", "VARCHAR(500) DEFAULT NULL COMMENT '来源描述'");
        ensureColumn("content_source", "sort_no", "INT NOT NULL DEFAULT 0 COMMENT '排序号'");
        ensureColumn("user_behavior", "duration", "INT NOT NULL DEFAULT 0 COMMENT '停留时长（秒）'");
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
}
