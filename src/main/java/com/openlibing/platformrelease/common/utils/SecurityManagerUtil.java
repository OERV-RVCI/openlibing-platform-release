package com.openlibing.platformrelease.common.utils;


import com.openlibing.common.security.security.SecurityUtil;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SecurityManagerUtil {
    private static final Logger log = LoggerFactory.getLogger(SecurityManagerUtil.class);

    @Value("${security.part1}")
    private String part1;

    private static volatile String staticPart1;

    @PostConstruct
    public void init() {
        staticPart1 = this.part1;
    }

    public static String decrypt(String data) {
        if (data == null) {
            log.warn("decrypt input data is null");
            return null;
        }

        try {
            return SecurityUtil.decrypt(data, staticPart1);
        } catch (Exception e) {
            log.error("decrypt error, data: {}", data, e);
            return null;
        }
    }

    public static String encrypt(String data) {
        if (data == null) {
            log.warn("encrypt input data is null");
            return null;
        }

        try {
            return SecurityUtil.encrypt(data, staticPart1);
        } catch (Exception e) {
            log.error("encrypt error, data: {}", data, e);
            return null;
        }
    }

}
