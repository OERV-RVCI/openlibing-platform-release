package com.openlibing.cicd.common.config.ssl;

import org.springframework.stereotype.Component;

import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * SSL证书校验
 */

@Component
public class CrtValidUtils {
    public static boolean checkEffectiveness(X509Certificate certificate) {
        boolean result;
        try {
            // 校验证书的有效性
            certificate.checkValidity();  // 验证证书是否过期
            certificate.verify(certificate.getPublicKey());  // 验证证书签名有效性

            // 获取证书有效期
            Date notBefore = certificate.getNotBefore();
            Date notAfter = certificate.getNotAfter();

            // 将证书的生效和失效时间转换为 ZonedDateTime
            ZonedDateTime zonedNotBefore = notBefore.toInstant().atZone(ZoneId.of("Asia/Shanghai"));
            ZonedDateTime zonedNotAfter = notAfter.toInstant().atZone(ZoneId.of("Asia/Shanghai"));
            // 获取当前时间
            // 获取当前 UTC 时间
            Instant utcInstant = Instant.now();
            // 将 UTC 转换为本地时间（以中国时区为例）
            ZonedDateTime localDateTime = utcInstant.atZone(ZoneId.of("Asia/Shanghai"));

            // 比较当前时间和证书的有效期
            if (localDateTime.isAfter(zonedNotBefore) && localDateTime.isBefore(zonedNotAfter)) {
                result  = true ;
            } else {
                result  = false ;
            }
        }catch (Exception e){
            result  = false ;
        }
        return result;
    }
}
