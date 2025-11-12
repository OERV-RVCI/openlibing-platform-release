package com.openlibing.platformrelease.common.config;

import com.openlibing.common.security.security.SecurityUtil;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import redis.clients.jedis.JedisPoolConfig;

@Configuration
public class RedisConfig {
    @Value("${spring.data.redis.host}")
    private String host;

    @Value("${spring.data.redis.port}")
    private String port;

    @Value("${spring.data.redis.password}")
    private String password;

    @Value("${spring.data.redis.lettuce.pool.max-active}")
    private String maxActive;

    @Value("${spring.data.redis.lettuce.pool.max-idle}")
    private String maxIdle;

    @Value("${spring.data.redis.lettuce.pool.min-idle}")
    private String minIdle;

    @Value("${security.part1}")
    private String part1;

    // 配置 Jedis 连接池
    @Bean
    public JedisConnectionFactory jedisConnectionFactory() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(Integer.valueOf(maxActive));
        poolConfig.setMaxIdle(Integer.valueOf(maxIdle));         // 最大空闲连接数
        poolConfig.setMinIdle(Integer.valueOf(minIdle));         // 最小空闲连接数

        JedisConnectionFactory factory = new JedisConnectionFactory(poolConfig);
        factory.setHostName(host);  // Redis 服务的主机名
        factory.setPort(Integer.valueOf(port));            // Redis 服务的端口
        factory.setPassword(SecurityUtil.decrypt(password, part1));

        return factory;
    }

    // 配置 RedisTemplate 用于 Redis 操作
    @Bean
    public RedisTemplate<String, String> redisTemplate() {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(jedisConnectionFactory());
        redisTemplate.setKeySerializer(new StringRedisSerializer()); // 序列化方式
        redisTemplate.setValueSerializer(new StringRedisSerializer()); // 序列化方式
        return redisTemplate;
    }

    /**
     * 配置redisson,用于redisson分布式事务锁
     *
     * @return RedissonClient
     */
    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer().setAddress("redis://" + host + ":" + port).setPassword(SecurityUtil.decrypt(password, part1));
        return Redisson.create(config);
    }
}
