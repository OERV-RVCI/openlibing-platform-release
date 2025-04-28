package com.openlibing.cicd.common.config.ssl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;


public class SecurityRandom {


    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityRandom.class);
    private static SecureRandom random;

    static {
        try {
            random = SecureRandom.getInstanceStrong();
        } catch (NoSuchAlgorithmException e) {
            LOGGER.error("SecureRandom random get exeception ............");
        }
    }

    /**
     * 系统的随机函数统一使用该对象
     *
     * @return
     */
    public static SecureRandom getInstanceStrong() {
        return random;
    }
}