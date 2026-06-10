package org.bisag.JKRevenue.common;

import jakarta.persistence.PrePersist;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class EntityIdListener {

    @Autowired
    JdbcTemplate jdbcTemplate;

    @PrePersist
    public void generateId(Object entity) {
        Class<?> clazz = entity.getClass();
        if (!clazz.isAnnotationPresent(GenerateId.class)) {
            return;
        }
        GenerateId config = clazz.getAnnotation(GenerateId.class);
        String prefix = config.prefix();
        String idField = config.idField();
        String idDb = config.idDb();
        String table = config.table();
        String sequence = config.sequence();
        BeanWrapper wrapper = new BeanWrapperImpl(entity);
        Object existingId = wrapper.getPropertyValue(idField);
        if (existingId != null && !existingId.toString().isEmpty()) {
            return; // Already has ID
        }

        String newId;

        if (!sequence.isEmpty()) {
            Long nextVal = jdbcTemplate.queryForObject(
                String.format("SELECT nextval('%s')", sequence),
                Long.class
            );

            String alphaPrefix = prefix.replaceAll("[^a-zA-Z]", "");
            int numberWidth = 15 - alphaPrefix.length();
            newId = alphaPrefix + String.format("%0" + numberWidth + "d", nextVal);
            if (newId.length() > 15) {
                throw new RuntimeException(
                    "Generated ID '" + newId + "' exceeds column length 15. Sequence: " + sequence
                );
            }
        } else {
            // Query for max numeric part of ID
            String sql = String.format("""
                        SELECT MAX(CAST(SUBSTRING(%s, %d, %d) AS BIGINT))
                        FROM %s
                        WHERE %s LIKE '%s%%'
                    """, idDb, prefix.length() + 1, 15 - prefix.length(), table, idDb, prefix);
            // System.out.println("SQL: " + sql);
            Long max = jdbcTemplate.queryForObject(sql, Long.class);
            if (max == null) {
                max = 1000000L;
            } else {
                max += 1;
            }
            newId = prefix + String.format("%0" + (15 - prefix.length()) + "d", max);
        }
        wrapper.setPropertyValue(idField, newId);
    }
}
