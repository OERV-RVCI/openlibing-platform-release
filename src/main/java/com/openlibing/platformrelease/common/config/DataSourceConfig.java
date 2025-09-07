package com.openlibing.platformrelease.common.config;

import com.openlibing.common.security.security.SecurityUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    @Value("${spring.datasource.username}")
    private String username;

    @Value("${spring.datasource.password}")
    private String password;

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.driver-class-name}")
    private String driverClassName;

    @Value("${spring.datasource.hikari.minimum-idle}")
    private String minimumIdle;

    @Value("${spring.datasource.hikari.idle-timeout}")
    private String ideleTimeout;

    @Value("${spring.datasource.hikari.maximum-pool-size}")
    private String maximumPoolSize;

    @Value("${spring.datasource.hikari.auto-commit}")
    private String autoCommit;

    @Value("${spring.datasource.hikari.pool-name}")
    private String poolName;

    @Value("${spring.datasource.hikari.max-lifetime}")
    private String maxLifetime;

    @Value("${spring.datasource.hikari.connection-timeout}")
    private String connectionTimeout;

    @Value("${spring.datasource.hikari.connection-test-query}")
    private String connectionTestQuery;

    @Value("${security.part1}")
    private String part1;

    @Value("${security.part2}")
    private String part2;

    @Bean
    public DataSource dataSource() {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(url);
        hikariConfig.setUsername(username);
        hikariConfig.setPassword(SecurityUtil.decrypt(password, part1));
        hikariConfig.setDriverClassName(driverClassName);
        hikariConfig.setMinimumIdle(Integer.valueOf(minimumIdle));
        hikariConfig.setPoolName(poolName);
        hikariConfig.setAutoCommit(Boolean.valueOf(autoCommit));
        hikariConfig.setMaximumPoolSize(Integer.valueOf(maximumPoolSize));
        hikariConfig.setConnectionTimeout(Integer.valueOf(connectionTimeout));
        hikariConfig.setIdleTimeout(Integer.valueOf(ideleTimeout));
        hikariConfig.setMaxLifetime(Integer.valueOf(maxLifetime));
        hikariConfig.setConnectionTestQuery(connectionTestQuery);
        
        return new HikariDataSource(hikariConfig);
    }
}
