package com.openlibing.platformrelease.openeuler.entity.bo;

import com.alibaba.fastjson2.JSONObject;
import com.netflix.config.DynamicPropertyFactory;
import com.openlibing.common.security.security.SecurityUtil;
import lombok.Data;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 邮件账户信息实体类
 *
 * @author chentao
 * @since: 2022-04-22 10:51
 */
@Data
@ToString
public class EmailBO {

    @Value("${security.part1}")
    private String part1;

    /**
     * 邮件软件/服务器ip
     */
    private String host;

    /**
     * 邮件软件/服务器 端口
     */
    private String port;

    /**
     * 发件人地址
     */
    private String senderAddress;

    /**
     * 发件人账户
     */
    private String senderAccount;

    /**
     * 发件人密码
     */
    private String senderPassword;

    /**
     * 收件人地址
     */
    private List<String> recipientTo;

    /**
     * 抄送人地址
     */
    private List<String> recipientCc;

    /**
     * 密送人地址
     */
    private List<String> recipientBcc;

    /**
     * 邮件主题
     */
    private String title;

    /**
     * 正文
     */
    private Object content;

    /**
     * 附件  附件名-附件二进制
     */
    private List<Map<String, byte[]>> attachments;

    /**
     * 发送时间
     */
    private Date sendDate;

    /**
     * 获取配置中心中的邮件账户信息
     *
     * @return EmailVo
     */
    public EmailBO getAccountInfo() {
        // 设值
        EmailBO emailBO = null;
        // 获取配置中心的邮箱账户配置
        String emailAccount = DynamicPropertyFactory.getInstance()
            .getStringProperty("email_account", "").get();
        if (StringUtils.isBlank(emailAccount)) {
            return emailBO;
        }
        Map<String, Object> emailAccountMap = JSONObject.parseObject(emailAccount);
        // 邮箱软件
        String sendHost = Objects.nonNull(emailAccountMap.get("host"))
            ? emailAccountMap.get("host").toString().trim() : null;
        // 发件人地址
        String sendAddress = Objects.nonNull(emailAccountMap.get("address"))
            ? emailAccountMap.get("address").toString().trim() : null;
        // 发件人账户
        String sendAccount = Objects.nonNull(emailAccountMap.get("account"))
            ? emailAccountMap.get("account").toString().trim() : null;
        // 发件人邮件密码--（授权密码）
        String sendPassword = Objects.nonNull(emailAccountMap.get("password"))
            ? SecurityUtil.decrypt(emailAccountMap.get("password").toString().trim(), part1) : null;
        // 判断配置中心的是否为空
        if (StringUtils.isBlank(sendHost)
            || StringUtils.isBlank(sendAddress)
            || StringUtils.isBlank(sendAccount)
            || StringUtils.isBlank(sendPassword)) {
            return emailBO;
        }
        emailBO = new EmailBO();
        emailBO.setHost(sendHost);
        emailBO.setSenderAddress(sendAddress);
        emailBO.setSenderAccount(sendAccount);
        emailBO.setSenderPassword(sendPassword);
        return emailBO;
    }
}

