package com.openlibing.platformrelease.openeuler.operation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 日志操作
 *
 * @since 2021-8-3
 */
@Component
public class LoggingOperation {
    @Autowired
    @Qualifier("platformReleaseMongoTemplate")
    private MongoTemplate mongoTemplate;

    /**
     * 插入日志信息
     *
     * @param logResult 日志信息
     * @param tableName 表名
     * @return Boolean 插入结果
     */
    public boolean insert(Map<String, Object> logResult, String tableName) {
        return mongoTemplate.save(logResult, tableName).size() > 0 ? true : false;
    }
}
