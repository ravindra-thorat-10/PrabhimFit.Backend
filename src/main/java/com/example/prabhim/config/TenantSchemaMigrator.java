package com.example.prabhim.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

/**
 * Safely drops legacy single-column global UNIQUE constraints on PostgreSQL so separate
 * gym accounts (tenants) can independently use identical member codes, trainer codes,
 * trainer emails, member emails, or membership plan names.
 */
@Component
public class TenantSchemaMigrator {

    private final JdbcTemplate jdbcTemplate;

    public TenantSchemaMigrator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    void dropLegacyGlobalUniqueConstraints() {
        try (Connection conn = jdbcTemplate.getDataSource() != null ? jdbcTemplate.getDataSource().getConnection() : null) {
            if (conn == null) {
                return;
            }
            DatabaseMetaData meta = conn.getMetaData();
            if (!"PostgreSQL".equalsIgnoreCase(meta.getDatabaseProductName())) {
                return;
            }
            dropSingleColumnUniqueConstraints("members", "email");
            dropSingleColumnUniqueConstraints("members", "member_code");
            dropSingleColumnUniqueConstraints("trainers", "email");
            dropSingleColumnUniqueConstraints("trainers", "trainer_code");
            dropSingleColumnUniqueConstraints("membership_plans", "name");
        } catch (Exception ignored) {
        }
    }

    private void dropSingleColumnUniqueConstraints(String tableName, String columnName) {
        String sql = """
                SELECT con.conname
                FROM pg_constraint con
                JOIN pg_class rel ON rel.oid = con.conrelid
                JOIN pg_namespace nsp ON nsp.oid = rel.relnamespace
                JOIN pg_attribute att ON att.attrelid = rel.oid AND att.attnum = ANY(con.conkey)
                WHERE con.contype = 'u'
                  AND nsp.nspname = current_schema()
                  AND rel.relname = ?
                  AND array_length(con.conkey, 1) = 1
                  AND att.attname = ?
                """;
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, tableName, columnName);
        for (Map<String, Object> row : rows) {
            Object constraintName = row.get("conname");
            if (constraintName != null) {
                String safeName = constraintName.toString().replace("\"", "\"\"");
                jdbcTemplate.execute("ALTER TABLE \"" + tableName + "\" DROP CONSTRAINT IF EXISTS \"" + safeName + "\"");
            }
        }
    }
}
