package com.openlibing.platformrelease.openeuler.service;

import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewFileItemModel;
import com.openlibing.platformrelease.openeuler.entity.po.PublishConfig;
import com.openlibing.platformrelease.openeuler.entity.po.PublishPO;
import com.openlibing.platformrelease.openeuler.entity.po.SbomPO;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Publish service
 *
 * @Author xiongfengbo
 * @since 2022/06/01
 */
public interface PublishService {

    /**
     * repo temp
     */
    String REPO_TEMP = "/app-publish/repo/temp";

    /**
     * url split
     */
    String URL_SPLIT = "/";

    /**
     * publishBranch
     *
     * @param files files
     * @param config config
     * @return result
     */
    String publishBranch(List<ReviewFileItemModel> files, PublishConfig config);

    /**
     * getPublishPO
     *
     * @param files files
     * @param config config
     * @return publish model
     */
    PublishPO getPublish(List<ReviewFileItemModel> files, PublishConfig config);

    /**
     * getCommonPublishPO
     *
     * @param config config
     * @return default result
     */
    default PublishPO getCommonPublish(PublishConfig config, String part1) {
        SbomPO sbom = new SbomPO();
        sbom.setPublishSbomUrl(config.getPublishSbomFileUrl());
        sbom.setGenerateSbomUrl(config.getGenerateSbomUrl());
        sbom.setQuerySbomPublishResultUrl(config.getQuerySbomPublishResultUrl());
        PublishPO result = new PublishPO();
        result.setSbom(sbom);
        result.setGpgKeyUrl(config.getGpgUrl());
        result.setKeyFileName(SecurityUtil.decrypt(config.getGpgName(), part1));
        result.setUploadType(config.getUploadType());
        result.setRpmKey(SecurityUtil.decrypt(config.getRpmKey(), part1));
        result.setConflict(config.getConflict());
        result.setObsUrl(config.getObsUrl());
        result.setFileKey(SecurityUtil.decrypt(config.getFileKey(), part1));
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss", Locale.ROOT);
        result.setTempDir(REPO_TEMP + dateFormat.format(new Date()) + URL_SPLIT);
        return result;
    }
}

