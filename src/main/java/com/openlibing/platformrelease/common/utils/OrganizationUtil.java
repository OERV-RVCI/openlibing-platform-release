package com.openlibing.platformrelease.common.utils;

import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.openeuler.entity.bo.AccountInfo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;

/**
 * 组织及租户相关信息
 *
 * @author duanhaixue
 * @since 2021-10-1
 */
@Component
public class OrganizationUtil {

    @Value("${account_1.info}")
    private String accountInfo;

    private static volatile String staticAccountInfo;

    @PostConstruct
    public void init() {
        staticAccountInfo = this.accountInfo;
    }

    /**
     * 获取码云信息
     *
     * @return AccountInfo
     */
    public static AccountInfo getAccountInfo() {
        // 获取当前租户账号信息信息
        Map<String, Object> infoMap = JSONObject.parseObject(staticAccountInfo);
        AccountInfo accountData = new AccountInfo();
        if (Objects.nonNull(infoMap) && infoMap.size() != 0) {
            accountData.setGiteeAccesstToken(Objects.toString(infoMap.get("gitee.access_token"), null));
            accountData.setGiteeOwner(Objects.toString(infoMap.get("gitee.owner"), null));
            accountData.setGiteePassword(Objects.toString(infoMap.get("gitee.password"), null));
        }
        return accountData;
    }
}
