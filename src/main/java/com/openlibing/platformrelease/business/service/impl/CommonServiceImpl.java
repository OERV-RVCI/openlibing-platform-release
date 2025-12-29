/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.service.impl;

import com.openlibing.platformrelease.business.service.CommonService;
import com.openlibing.platformrelease.common.utils.SecurityManagerUtil;
import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Description: 公共方法
 *
 * @since 2025-12-16
 */
@Service
public class CommonServiceImpl implements CommonService {
    /**
     * 邮件软件/服务器ip
     */
    @Value("${commom.email.host}")
    private String host;

    /**
     * 发件人地址
     */
    @Value("${commom.email.address}")
    private String senderAddress;

    /**
     * 发件人账户
     */
    @Value("${commom.email.account}")
    private String senderAccount;

    /**
     * 发件人密码
     */
    @Value("${commom.email.password}")
    private String senderPassword;

    /**
     * 获取配置的公共邮箱信息
     *
     * @return 公共邮箱信息
     */
    @Override
    public EmailBO getEmailAccount() {
        EmailBO emailBO = new EmailBO();
        emailBO.setHost(host);
        emailBO.setSenderAccount(senderAccount);
        emailBO.setSenderAddress(senderAddress);
        emailBO.setSenderPassword(SecurityManagerUtil.decrypt(senderPassword));
        return emailBO;
    }
}
