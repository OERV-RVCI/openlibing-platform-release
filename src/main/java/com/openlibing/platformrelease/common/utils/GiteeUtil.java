package com.openlibing.platformrelease.common.utils;

import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.openeuler.entity.bo.AccountInfo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 请求gitee的api
 *
 * @author zhangshengnian
 * @since 2022/04/12 17:04
 */
@Component
public class GiteeUtil {

    @Value("${public.network.address}")
    private String networkAddress;

    private static volatile String staticNetworkAddress;

    @PostConstruct
    public void init() {
        staticNetworkAddress = this.networkAddress;
    }

    /**
     * 获取码云token
     *
     * @return token
     */
    public static String getAccessToken() {
        AccountInfo accountInfo = OrganizationUtil.getAccountInfo();
        return SecurityManagerUtil.decrypt(accountInfo.getGiteeAccesstToken());
    }

    /**
     * 获取公网地址
     *
     * @return String 公网地址
     */
    public static String getPublicNetworkAddress(String key) {
        Map<String, String> addressMap = JSONObject.parseObject(staticNetworkAddress, Map.class);
        return addressMap.get(key);
    }
}
