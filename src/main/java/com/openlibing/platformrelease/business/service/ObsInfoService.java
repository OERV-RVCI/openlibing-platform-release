package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.platformrelease.business.entity.ObsInfo;

/**
 * obs_info;(obs_info)表服务接口
 *
 * @date : 2025-6-25
 */
public interface ObsInfoService {

    /**
     * 更新数据
     *
     * @param obsInfo  实例对象
     * @param userName
     * @param userId
     * @return 实例对象
     */
    DataResult update(ObsInfo obsInfo, String userName, String userId);

    /**
     * 下载obs文件
     *
     * @param bucketName
     * @param projectId
     * @param userId
     * @return
     */
    DataResult downloadFile(String objectKey, String bucketName, int projectId, String userId);

    /**
     * 获取桶信息
     *
     * @param obsInfo
     * @param userId
     * @return
     */
    DataResult queryBuket(ObsInfo obsInfo, String userId);

    /**
     * 定时同步桶信息
     */
    void syncProjectOBSBukets();

    /**
     * 手动触发定时任务
     *
     * @return
     */
    DataResult queryBuketCron();

    /**
     * 手动触发定时任务-按社区执行
     *
     * @return
     */
    DataResult queryBuketCronByProjectId(Integer projectId);

    /**
     * 获取桶内信息
     *
     * @return
     */
    DataResult queryBuketFileInfo(ObsInfo obsInfo, String userName, String userId);
}