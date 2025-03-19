package com.openlibing.business.service.impl;

import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.service.ExternalInterfaceService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * Description: 外部接口
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Service
public class ExternalInterfaceServiceImpl implements ExternalInterfaceService {

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单

}
