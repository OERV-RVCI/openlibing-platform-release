package com.openlibing.business.service.impl;

import com.openlibing.business.mapper.base.ReleaseReviewDao;
import com.openlibing.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.business.mapper.config.ReleaseGroupDao;
import com.openlibing.business.mapper.config.ReleaseTemplateDao;
import com.openlibing.business.mapper.config.ReleaseTemplateRepoDao;
import com.openlibing.business.service.ReleaseConfigService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * Description: 发布配置
 *
 * @author lzl
 * @since 2025-03-18 15:36
 */
@Service
public class ReleaseConfigServiceImpl implements ReleaseConfigService {

    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单
    @Resource
    private ReleaseGroupDao releaseGroupDao; // 发布分组
    @Resource
    private ReleaseTemplateDao releaseTemplateDao; // 发布模板
    @Resource
    private ReleaseTemplateRepoDao releaseTemplateRepoDao; // 发布模板仓库关联
    @Resource
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao; // 发布评审单病毒扫描详情

}
