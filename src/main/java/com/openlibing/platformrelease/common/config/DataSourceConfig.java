package com.openlibing.platformrelease.common.config;

import com.openlibing.cicd.common.config.ssl.CrtValidUtils;
import com.openlibing.cicd.common.config.ssl.CustomCrtTrustManager;
import com.openlibing.cicd.common.config.ssl.SecurityRandom;
import com.openlibing.common.security.security.SecurityUtil;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.sql.DataSource;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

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

    @Value("${crl.Identifier}")
    private String crlIdentifier;

    @Value("${basic.Identifier}")
    private String basicIdentifier;

    @Value("${subject.Identifier}")
    private String subjectIdentifier;

    @Value("${security.part1}")
    private String part1;


    @Bean
    public DataSource dataSource() throws Exception{
        CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
        X509Certificate certificate;
        try(FileInputStream fileInputStream = new FileInputStream("/opt/app/openlibing/keys/mysql.crt")) {
            certificate = (X509Certificate) certificateFactory.generateCertificate(fileInputStream);
            //校验证书
            boolean result = CrtValidUtils.checkEffectiveness(certificate);
            if (!result){
                throw new IOException("读取mysql 证书错误");
            }
        } catch (Exception e){
            e.printStackTrace();
            throw new IOException("mysql 证书错误");
        }
        // 创建自定义 SSLContext 校验证书
        SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
        sslContext.init(null, new TrustManager[] { new CustomCrtTrustManager(new X509Certificate[]{certificate},SecurityUtil.decrypt(crlIdentifier,part1),SecurityUtil.decrypt(basicIdentifier,part1),SecurityUtil.decrypt(subjectIdentifier,part1)) }, SecurityRandom.getInstanceStrong());

        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(url);
        hikariConfig.setUsername(username);
        hikariConfig.setPassword(SecurityUtil.decrypt(password,part1));
        hikariConfig.setDriverClassName(driverClassName);
        hikariConfig.setMinimumIdle(Integer.valueOf(minimumIdle));
        hikariConfig.setPoolName(poolName);
        hikariConfig.setAutoCommit(Boolean.valueOf(autoCommit));
        hikariConfig.setMaximumPoolSize(Integer.valueOf(maximumPoolSize));
        hikariConfig.setConnectionTimeout(Integer.valueOf(connectionTimeout));
        hikariConfig.setIdleTimeout(Integer.valueOf(ideleTimeout));
        hikariConfig.setMaxLifetime(Integer.valueOf(maxLifetime));
        hikariConfig.setConnectionTestQuery(connectionTestQuery);
        hikariConfig.addDataSourceProperty("serverSslCert", "/opt/app/openlibing/keys/mysql.crt");
        // 配置自定义的 SSLContext
        hikariConfig.addDataSourceProperty("sslContext", sslContext);
        return new HikariDataSource(hikariConfig);
    }
}
