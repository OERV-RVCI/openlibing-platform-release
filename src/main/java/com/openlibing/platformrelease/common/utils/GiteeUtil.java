package com.openlibing.platformrelease.common.utils;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson2.JSONObject;
import com.openlibing.platformrelease.openeuler.entity.bo.AccountInfo;
import com.openlibing.platformrelease.openeuler.entity.po.IssuePO;
import com.openlibing.platformrelease.openeuler.enums.CommonCollectionName;
import com.openlibing.platformrelease.openeuler.enums.SundryConstantName;
import jakarta.annotation.PostConstruct;
import lombok.SneakyThrows;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 请求gitee的api
 *
 * @author zhangshengnian
 * @since 2022/04/12 17:04
 */
@Component
public class GiteeUtil {
    private static RedisOperateUtils redisOperateUtils = SpringUtil.getBean(RedisOperateUtils.class);

    @Value("${public.network.address}")
    private String networkAddress;

    private static volatile String staticNetworkAddress;

    @PostConstruct
    public void init() {
        staticNetworkAddress = this.networkAddress;
    }

    /**
     * 获取企业的某个issue
     *
     * @param enterpriseName enterpriseName
     * @param issueNumber    issueNumber
     * @return getIssueBody
     */
    @SneakyThrows
    public String getIssueBody(String enterpriseName, String issueNumber) {
        String url = getPublicNetworkAddress(SundryConstantName.GITEE_KEY)
            + "api/v5/enterprises/{enterprise}/issues/{number}";
        url = url.replace("{enterprise}", enterpriseName).replace("{number}", issueNumber);
        String accessToken = getAccessToken();
        url += "?access_token=" + accessToken;
        boolean isKeyExists = redisOperateUtils.hasKey(issueNumber);
        if (isKeyExists) {
            Object responseStr = redisOperateUtils.get(issueNumber);
            HashMap<String, Object> resultMap = JsonUtils.fromJson(responseStr.toString(), HashMap.class);
            return resultMap.get("body").toString();
        }
        Response response = HttpRequestUtil.getResponse(url);
        switch (response.code()) {
            case (404):
                return "404" + url;
            case (401):
                return "401" + url;
            default:
        }
        assert response.body() != null;
        String responseStr = response.body().string();
        redisOperateUtils.set(issueNumber, responseStr, 6, TimeUnit.HOURS);
        HashMap<String, Object> resultMap = JsonUtils.fromJson(responseStr, HashMap.class);
        return resultMap.get("body").toString();
    }

    /**
     * getIssueTitleAndState
     *
     * @param enterpriseName enterpriseName
     * @param issueNumber    issueNumber
     * @param issueUrl       issueUrl
     * @return IssuePO
     */
    @SneakyThrows
    public Optional<IssuePO> getIssueTitleAndState(String enterpriseName, String issueNumber, String issueUrl) {
        String url = getPublicNetworkAddress(SundryConstantName.GITEE_KEY)
            + "api/v5/enterprises/{enterprise}/issues/{number}";
        url = url.replace("{enterprise}", enterpriseName).replace("{number}", issueNumber);
        String accessToken = getAccessToken();
        url += "?access_token=" + accessToken;
        boolean isKeyExists = redisOperateUtils.hasKey(issueNumber);
        if (isKeyExists) {
            Object responseStr = redisOperateUtils.get(issueNumber);
            HashMap<String, Object> resultMap = JsonUtils.fromJson(responseStr.toString(), HashMap.class);
            IssuePO issue = new IssuePO();
            issue.setIssueNumber(issueNumber);
            issue.setTitle(resultMap.get("title").toString());
            issue.setState(resultMap.get("state").toString());
            issue.setIssueUrl(issueUrl + issueNumber);
            return Optional.of(issue);
        }
        Response response = HttpRequestUtil.getResponse(url);
        switch (response.code()) {
            case (404):
                IssuePO issue404 = new IssuePO();
                issue404.setIssueNumber(issueNumber);
                issue404.setTitle("解析失败,找不到目标仓: " + url);
                issue404.setState("404");
                issue404.setIssueUrl(issueUrl + issueNumber);
                return Optional.of(issue404);
            case (401):
                IssuePO issue401 = new IssuePO();
                issue401.setIssueNumber(issueNumber);
                issue401.setTitle("解析失败,无权限连接目标仓: " + url);
                issue401.setState("401");
                issue401.setIssueUrl(issueUrl + issueNumber);
                return Optional.of(issue401);
            default:
        }
        assert response.body() != null;
        String responseStr = response.body().string();
        redisOperateUtils.set(issueNumber, responseStr, 6, TimeUnit.HOURS);
        HashMap<String, Object> resultMap = JsonUtils.fromJson(responseStr, HashMap.class);
        IssuePO issue = new IssuePO();
        issue.setIssueNumber(issueNumber);
        issue.setTitle(resultMap.get("title").toString());
        issue.setState(resultMap.get("state").toString());
        issue.setIssueUrl(issueUrl + issueNumber);
        return Optional.of(issue);
    }

    /**
     * 获取码云token
     *
     * @return token
     */
    public static String getAccessToken() {
        String account = OrganizationUtil.getAccount(CommonCollectionName.OPEN_MAJUN);
        AccountInfo accountInfo = OrganizationUtil.getAccountInfo(account);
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
