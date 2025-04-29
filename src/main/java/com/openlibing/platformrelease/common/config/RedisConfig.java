package com.openlibing.platformrelease.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openlibing.cicd.common.config.ssl.CrtValidUtils;
import com.openlibing.cicd.common.config.ssl.CustomCrtTrustManager;
import com.openlibing.common.security.security.SecurityUtil;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.SocketOptions;
import io.lettuce.core.SslOptions;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.NettyCustomizer;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.epoll.EpollChannelOption;
import io.netty.handler.ssl.SslContextBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.function.Consumer;

/**
 * redis配置类
 *
 * @author duanxuehai
 * @since 2020-12-10
 */
@Configuration
public class RedisConfig {

    @Value("${spring.redis.host}")
    private String host;

    @Value("${spring.redis.port}")
    private String port;

    @Value("${spring.redis.password}")
    private String password;

    @Value("${redis.truststore.password}")
    private String truststorePassword;

    @Value("${crl.Identifier}")
    private String crlIdentifier;

    @Value("${basic.Identifier}")
    private String basicIdentifier;

    @Value("${subject.Identifier}")
    private String subjectIdentifier;

    @Value("${security.part1}")
    private String part1;

    /**
     * redis的链接工厂
     *
     * @return {@link LettuceConnectionFactory}
     */
    @Bean
    public LettuceConnectionFactory redisConnectionFactory() throws Exception {
        // 创建 SslContext customizer
        Consumer<SslContextBuilder> sslContextCustomizer = createSslContextCustomizer();

        // 设置 Redis 连接配置
        RedisStandaloneConfiguration redisStandaloneConfiguration = new RedisStandaloneConfiguration(host, Integer.valueOf(port));
        redisStandaloneConfiguration.setPassword(SecurityUtil.decrypt(password,part1));
        // 配置 Lettuce client 以使用 SSL
        SslOptions sslOptions = SslOptions.builder()
                .jdkSslProvider()
                .sslContext(sslContextCustomizer)
                .build();

        ClientResources clientResources = ClientResources.builder().nettyCustomizer(new NettyCustomizer() {
            @Override
            public void afterBootstrapInitialized(Bootstrap bootstrap) {
                bootstrap.option(EpollChannelOption.TCP_USER_TIMEOUT, 5000); // 设置连接超时时间为5000毫秒
            }
        }).build();

        LettuceClientConfiguration clientConfig = LettuceClientConfiguration.builder()
                .useSsl()
                .and()
                .clientOptions(ClientOptions.builder()
                        .sslOptions(sslOptions)
                        .socketOptions(SocketOptions.builder()
                                .connectTimeout(Duration.ofSeconds(8))
                                .keepAlive(SocketOptions.KeepAliveOptions.builder()
                                        .interval(Duration.ofSeconds(5))
                                        .idle(Duration.ofSeconds(5))
                                        .count(3)
                                        .enable()
                                        .build())
                                .build())
                        .build())
                .clientResources(clientResources)
                .build();
        // 创建并返回 LettuceConnectionFactory
        LettuceConnectionFactory lettuceConnectionFactory = new LettuceConnectionFactory(redisStandaloneConfiguration, clientConfig);
        lettuceConnectionFactory.afterPropertiesSet();
        return lettuceConnectionFactory;
    }

    /**
     * 读取redis认证文件
     *
     * @return
     * @throws Exception
     */
    public Consumer<SslContextBuilder> createSslContextCustomizer() throws Exception {
        // 加载 X.509 证书
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        try (FileInputStream fis = new FileInputStream("/opt/app/openlibing/keys/redis.crt")) {
            X509Certificate certificate = (X509Certificate) certificateFactory.generateCertificate(fis);

            //校验证书
            boolean result = CrtValidUtils.checkEffectiveness(certificate);
            if (!result) {
                throw new IOException("读取redis 证书错误");
            }
            X509Certificate[] certificates = new X509Certificate[]{certificate};

            // 返回一个 Consumer<SslContextBuilder> 来配置 SslContextBuilder

            return sslContextBuilder -> sslContextBuilder.trustManager(new CustomCrtTrustManager(certificates,SecurityUtil.decrypt(crlIdentifier,part1),SecurityUtil.decrypt(basicIdentifier,part1),SecurityUtil.decrypt(subjectIdentifier,part1)));
        }
    }

    /**
     * redis操作使用工具
     *
     * @param redisConnectionFactory redis连接工厂
     * @return {@link RedisTemplate}
     */
    @Bean
    @ConditionalOnClass(LettuceConnectionFactory.class)
    public RedisTemplate<String, String> redisTemplate(LettuceConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);
        // String的序列化
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        // key采用String的序列化方式
        redisTemplate.setKeySerializer(stringSerializer);
        // hash的key采用String的序列化方式
        redisTemplate.setHashKeySerializer(stringSerializer);

        Jackson2JsonRedisSerializer jackson2JsonRedisSerializer = jackson2JsonRedisSerializer();
        // value采用jackson序列化方式
        redisTemplate.setValueSerializer(jackson2JsonRedisSerializer);
        // hash的value也采用jackson序列化方式
        redisTemplate.setHashValueSerializer(jackson2JsonRedisSerializer);
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    /**
     * 序列化。
     *
     * @return Jackson2JsonRedisSerializer
     */
    @Bean
    public Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer() {
        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(Object.class);
        serializer.setObjectMapper(objectMapper());
        return serializer;
    }

    @Bean
    public ObjectMapper objectMapper() {
        // 禁用默认的类型信息，防止反序列化漏洞
        return new ObjectMapper();
    }
}