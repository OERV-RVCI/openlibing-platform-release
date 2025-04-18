package com.openlibing.platformrelease.common.factory;

import cn.hutool.core.lang.Assert;
import com.openlibing.platformrelease.business.service.SoftwareDownloadService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Description: 工厂模式：软件包下载
 *
 * @author lzl
 * @since 2025-03-26 09:36
 */
@Component
public class SoftwareDownloadFactory {
    private static Map<Integer, SoftwareDownloadService> services = new ConcurrentHashMap<Integer, SoftwareDownloadService>();

    public static SoftwareDownloadService getDownloadType(Integer type) {
        return services.get(type);
    }

    public static void register(Integer type, SoftwareDownloadService softwareDownloadService) {
        Assert.notNull(type, "type can't be null");
        services.put(type, softwareDownloadService);
    }
}
