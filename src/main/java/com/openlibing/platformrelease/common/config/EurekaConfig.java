package com.openlibing.gateway.common.config;

import com.openlibing.common.security.security.SecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.netflix.eureka.EurekaClientConfigBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;

@Configuration
public class EurekaConfig {

    @Value("${eureka.name}")
    private String eurekaName;

    @Value("${eureka.password}")
    private String eurekaPassword;

    @Value("${openlibing.eureka}")
    private String eurekaUrl;

    @Value("${security.part1}")
    private String part1;


    @Bean
    public EurekaClientConfigBean eurekaClientConfig() {
        EurekaClientConfigBean config = new EurekaClientConfigBean();
        // 构建带认证信息的 Service URL
        String serviceUrl = String.format(eurekaUrl, eurekaName, SecurityUtil.decrypt(eurekaPassword,part1));
        HashMap<String,String> serviceMap = new HashMap<String,String>();
        serviceMap.put("defaultZone", serviceUrl);
        config.setServiceUrl(serviceMap);
        return config;
    }
}

