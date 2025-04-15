package com.openlibing.platformrelease.business.service;

import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;

import java.util.List;

/**
 * Description: 策略模式+工厂模式执行下载软件包
 *
 * @author lzl
 * @since 2025-03-26 09:36
 */
public interface SoftwareDownloadService {

    List<String> softwareDownload(String projectId, ReleaseReviewEntity reviewEntity, String localFolder);
}
