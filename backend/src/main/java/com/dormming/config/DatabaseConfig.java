package com.dormming.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

/** The Postgres connection (Supabase), used only when the `postgres` profile is on. */
@Configuration
@Profile("postgres")
public class DatabaseConfig {

    @Bean(destroyMethod = "close")
    DataSource dataSource(@Value("${dormming.db.url}") String url,
            @Value("${dormming.db.username}") String username,
            @Value("${dormming.db.password}") String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setMaximumPoolSize(5);
        return new HikariDataSource(config);
    }

    @Bean
    JdbcClient jdbcClient(DataSource dataSource) {
        // Creates the tables if they're missing. Safe to run on every start.
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
        return JdbcClient.create(dataSource);
    }
}
