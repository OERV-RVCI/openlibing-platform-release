package com.openlibing.platformrelease;

import com.ctrip.framework.apollo.spring.annotation.EnableApolloConfig;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableApolloConfig
@EnableFeignClients
@MapperScan({"com.openlibing.platformrelease.business.mapper", "com.openlibing.platformrelease.openeuler.mapper"})
@ComponentScan(basePackages = {"com.openlibing"})
public class OpenLiBingPlatformReleaseApplication {
    public OpenLiBingPlatformReleaseApplication() {
    }

    public static void main(String[] args) {
        (new SpringApplicationBuilder()).web(WebApplicationType.SERVLET).allowCircularReferences(true).sources(new Class[]{OpenLiBingPlatformReleaseApplication.class}).run(args);
    }
}
