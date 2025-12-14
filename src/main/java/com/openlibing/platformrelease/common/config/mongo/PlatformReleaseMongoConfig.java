package com.openlibing.platformrelease.common.config.mongo;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.openlibing.common.security.security.SecurityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/**
 * mongoDB配置类
 *
 * @author duanxuehai
 * @since 2020-12-04
 */
@Configuration
public class PlatformReleaseMongoConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlatformReleaseMongoConfig.class);

    @Value("${mongo.db}")
    private String dbName;

    @Value("${security.part1}")
    private String part1;

    @Value("${mongodb.uri}")
    private String mongouri;

    @Autowired()
    @Qualifier("platformReleaseMongoClient")
    private MongoClient mongoClient;

    /**
     * mongoDB客户端
     *
     * @return MongoClient mongodb连接对象
     */
    @Bean("platformReleaseMongoClient")
    public MongoClient mongoClient() {
        String uri = SecurityUtil.decrypt(mongouri, part1);
        String temp = SecurityUtil.decrypt("nIxpnuicAplIaZFVSwcvyigNDtTkbRuGWG/b6vLtfnVAmLFChTObA6eH2Da+BZa38ncZzAMtHy33eiUc", part1);
        // 对特殊字符进行转义
        uri = uri.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
        uri = uri.replaceAll("\\+", "%2B");
        try {
            uri = URLDecoder.decode(uri, "utf-8");
        } catch (UnsupportedEncodingException e) {
            LOGGER.error(e.getMessage());
        }
        ConnectionString connectionString = new ConnectionString(uri);
        MongoClientSettings settings = MongoClientSettings.builder().applyConnectionString(connectionString)
            .retryWrites(true).build();
        return MongoClients.create(settings);
    }

    /**
     * 注册mongodb操作类
     *
     * @param context 环境
     * @param beanFactory 工厂
     * @return MongoTemplate
     */
    @Bean("platformReleaseMongoTemplate")
    public MongoTemplate mongoTemplate(MongoMappingContext context, BeanFactory beanFactory) {
        SimpleMongoClientDatabaseFactory simpleMongoClientDatabaseFactory =
            new SimpleMongoClientDatabaseFactory(mongoClient, dbName);
        DbRefResolver dbRefResolver = new DefaultDbRefResolver(simpleMongoClientDatabaseFactory);
        MappingMongoConverter mappingConverter = new MappingMongoConverter(dbRefResolver, context);
        try {
            mappingConverter.setCustomConversions(beanFactory.getBean(CustomConversions.class));
        } catch (NoSuchBeanDefinitionException ignore) {
            LOGGER.error(ignore.getMessage());
        }
        mappingConverter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return new MongoTemplate(simpleMongoClientDatabaseFactory, mappingConverter);
    }
}
