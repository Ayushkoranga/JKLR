package org.bisag.JKRevenue.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            log.info("Running automatic database schema validation for jm_khasra_detail...");
            
            // Self-healing: If old column 'modification_createdby' (no underscore) exists, rename it to 'modification_created_by' (with underscore)
            jdbcTemplate.execute(
                "DO $$\n" +
                "BEGIN\n" +
                "    IF EXISTS (\n" +
                "        SELECT 1 \n" +
                "        FROM information_schema.columns \n" +
                "        WHERE table_name='jm_khasra_detail' AND column_name='modification_createdby'\n" +
                "    ) THEN\n" +
                "        ALTER TABLE jm_khasra_detail RENAME COLUMN modification_createdby TO modification_created_by;\n" +
                "    END IF;\n" +
                "END $$;"
            );

            // Safe ALTER statements to add missing columns with standard snake_case naming
            jdbcTemplate.execute(
                "ALTER TABLE jm_khasra_detail " +
                "ADD COLUMN IF NOT EXISTS modification_status VARCHAR(20), " +
                "ADD COLUMN IF NOT EXISTS modification_created_by VARCHAR(255), " +
                "ADD COLUMN IF NOT EXISTS update_by VARCHAR(10), " +
                "ADD COLUMN IF NOT EXISTS update_date TIMESTAMP WITHOUT TIME ZONE"
            );

            log.info("Cleaning up redundant workflow columns from quantum tables...");
            jdbcTemplate.execute(
                "ALTER TABLE khewat_quantum " +
                "DROP COLUMN IF EXISTS status, " +
                "DROP COLUMN IF EXISTS created_by"
            );
            jdbcTemplate.execute(
                "ALTER TABLE khata_quantum " +
                "DROP COLUMN IF EXISTS status, " +
                "DROP COLUMN IF EXISTS created_by"
            );
            log.info("Cleaning up redundant status columns from soil_type and mutation_type tables...");
            jdbcTemplate.execute(
                "ALTER TABLE soil_type " +
                "DROP COLUMN IF EXISTS status"
            );
            jdbcTemplate.execute(
                "ALTER TABLE mutation_type " +
                "DROP COLUMN IF EXISTS status"
            );
            log.info("Database schema validation and cleanup completed successfully.");

            log.info("Ensuring ROLE_SDM and user sdm_name exist...");
            Integer sdmRoleCount = jdbcTemplate.queryForObject("SELECT count(*) FROM roles WHERE name = 'ROLE_SDM'", Integer.class);
            if (sdmRoleCount == 0) {
                jdbcTemplate.update("INSERT INTO roles (name) VALUES ('ROLE_SDM')");
                log.info("ROLE_SDM successfully created.");
            }
            Integer roleId = jdbcTemplate.queryForObject("SELECT id FROM roles WHERE name = 'ROLE_SDM'", Integer.class);

            Integer userCount = jdbcTemplate.queryForObject("SELECT count(*) FROM users WHERE username = 'sdm_name'", Integer.class);
            if (userCount == 0) {
                String encodedPassword = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12).encode("Revenue@123");
                String uuid = java.util.UUID.randomUUID().toString();
                jdbcTemplate.update(
                    "INSERT INTO users (firstname, lastname, name, isactive, mobile, email, masked_email, username, password, uuid, creator_id, email_verified, mobile_verified, locale, is_dashboard_visible, profile_updated) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS uuid), ?, ?, ?, ?, ?, ?)",
                    "SDM", "Officer", "SDM Officer", true, "9999999999", "sdm@jk.gov.in", "sdm@jk.gov.in", "sdm_name", encodedPassword, uuid, 0L, true, true, "EN", true, true
                );
                Long userId = jdbcTemplate.queryForObject("SELECT id FROM users WHERE username = 'sdm_name'", Long.class);
                jdbcTemplate.update("INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)", userId, roleId);
                log.info("User sdm_name with ROLE_SDM successfully initialized.");
            }
        } catch (Exception e) {
            log.error("Failed to execute automatic database schema validation: {}", e.getMessage());
        }
    }
}
