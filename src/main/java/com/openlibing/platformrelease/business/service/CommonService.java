/*
 * Copyright (c) Huawei Technologies Co., Ltd. 2012-2020. All rights reserved.
 */

package com.openlibing.platformrelease.business.service;

import com.openlibing.platformrelease.openeuler.entity.bo.EmailBO;

/**
 * Description: 公共方法
 *
 * @since 2025-12-16
 */
public interface CommonService {
    /**
     * 获取配置的公共邮箱信息
     *
     * @return 公共邮箱信息
     */
    EmailBO getEmailAccount();
}
