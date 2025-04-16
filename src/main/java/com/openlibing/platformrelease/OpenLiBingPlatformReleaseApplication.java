package com.openlibing.platformrelease;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableApolloConfig
@EnableEurekaClient
@MapperScan({"com.openlibing.platformrelease.business.mapper"})
@ComponentScan(basePackages = {"com.openlibing"})
public class OpenLiBingPlatformReleaseApplication {
    public OpenLiBingPlatformReleaseApplication() {
    }

    public static void main(String[] args) {
        (new SpringApplicationBuilder()).web(WebApplicationType.SERVLET).allowCircularReferences(true).sources(new Class[]{OpenLiBingPlatformReleaseApplication.class}).run(args);
    }
}
