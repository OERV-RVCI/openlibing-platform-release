/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2020-2020. All rights reserved.
 */

package com.openlibing.platformrelease.common.config.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoDatabase;
import com.openlibing.common.security.security.SecurityUtil;

import liquibase.Contexts;
import liquibase.Liquibase;
import liquibase.ext.mongodb.database.MongoConnection;
import liquibase.ext.mongodb.database.MongoLiquibaseDatabase;
import liquibase.resource.ClassLoaderResourceAccessor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Locale;

@Configuration
@DependsOn("liquibase")
public class MongoLiquibaseConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(MongoLiquibaseConfig.class);

    @Value("${security.part1}")
    private String part1;

    @Value("${mongodb.uri}")
    private String mongouri;

    @Value("${spring.liquibase.database-change-log-table}")
    private String liquibaseChangeLogTable;

    @Value("${spring.liquibase.database-change-log-lock-table}")
    private String liquibaseChangeLogLockTable;

    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    @Bean
    public Liquibase mongoLiquibase() throws Exception {
        String uri = SecurityUtil.decrypt(mongouri, part1);
        // 对特殊字符进行转义
        uri = uri.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
        uri = uri.replaceAll("\\+", "%2B");
        try {
            uri = URLDecoder.decode(uri, "utf-8");
        } catch (UnsupportedEncodingException e) {
            LOGGER.error(e.getMessage());
        }
        MongoDatabase mongoDatabase = mongoTemplate.getDb();
        MongoConnection conn = new MongoConnection();
        conn.setMongoDatabase(mongoDatabase);
        conn.setConnectionString(new ConnectionString(uri));
        MongoLiquibaseDatabase database = new MongoLiquibaseDatabase();
        database.setConnection(conn);
        database.setDatabaseChangeLogTableName(liquibaseChangeLogTable.toLowerCase(Locale.ROOT));
        database.setDatabaseChangeLogLockTableName(liquibaseChangeLogLockTable.toLowerCase(Locale.ROOT));
        Liquibase liquibase = new Liquibase(
            "db/changelog/db.mongodb.changelog.xml",
            new ClassLoaderResourceAccessor(),
            database);
        liquibase.update(new Contexts());
        return liquibase;
    }
}