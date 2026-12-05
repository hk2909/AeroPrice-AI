package com.aeroprice.pricing.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/database")
public class DatabaseController {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/status")
    public Map<String, Object> getDatabaseStatus() {

        String sql = """
                SELECT
                    DB_NAME() AS database_name,
                    CURRENT_USER AS authenticated_user,
                    SYSUTCDATETIME() AS current_utc_time
                """;

        return jdbcTemplate.queryForMap(sql);
    }
}
