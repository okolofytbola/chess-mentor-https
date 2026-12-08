package com.example.demo.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
public class DatabaseInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try (Connection conn = dataSource.getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            if (product == null || !product.toLowerCase().contains("postgresql")) {
                return;
            }
        } catch (Exception e) {
            log.warn("Could not inspect database metadata: {}", e.getMessage());
            return;
        }

        Long userCount = 0L;
        try {
            userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM \"user\"", Long.class);
        } catch (Exception e) {
            log.info("User table not populated yet ({}), initializing database from init-db.sql", e.getMessage());
        }

        if (userCount == null || userCount == 0L) {
            log.info("Database is empty. Running init-db.sql to seed tables, users, lessons and exercises...");
            ResourceDatabasePopulator populator = new ResourceDatabasePopulator(new ClassPathResource("init-db.sql"));
            populator.setSqlScriptEncoding("UTF-8");
            populator.execute(dataSource);
            log.info("Database initialization completed successfully.");
        }
    }
}
