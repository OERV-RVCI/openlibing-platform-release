package com.openlibing.platformrelease.common.utils;

import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.openeuler.entity.bo.AccountInfo;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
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

    @Value("${account.community}")
    private String accountCommunity;

    @Value("${account_1.info}")
    private String accountInfo;

    private static volatile String staticAccountCommunity;
    private static volatile String staticAccountInfo;

    @PostConstruct
    public void init() {
        staticAccountCommunity = this.accountCommunity;
        staticAccountInfo = this.accountInfo;
    }

    private static String dailyBuildAccount(List<String> projects, String projectName, Map.Entry<String,
        Object> entry) {
        String account = "";
        for (String project : projects) {
            if (projectName.equals(project)) {
                account = entry.getKey();
                break;
            }
        }
        return account;
    }

    /**
     * 获取当前的社区的租户
     *
     * @param projectName 社区名称
     * @return getAccount
     */
    public static String getAccount(String projectName) {
        JSONObject object = JSONObject.parseObject(staticAccountCommunity);
        String account = "";
        for (Map.Entry<String, Object> obj : object.entrySet()) {
            if (obj.getValue() instanceof List) {
                List<String> list = (List<String>) obj.getValue();
                account = dailyBuildAccount(list, projectName, obj);
                if (!"".equals(account)) {
                    break;
                }
            }
        }
        return account;
    }

    /**
     * 获取码云信息
     *
     * @param account 账户
     * @return AccountInfo
     */
    public static AccountInfo getAccountInfo(String account) {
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
