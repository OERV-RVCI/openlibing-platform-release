package com.openlibing.platformrelease.business.service;

import com.openlibing.common.pojo.response.DataResult;
import jakarta.servlet.http.HttpServletResponse;
import com.openlibing.platformrelease.business.entity.ObsInfo;

 /**
 * obs_info;(obs_info)表服务接口
 * @author : http://www.chiner.pro
 * @date : 2025-6-25
 */
public interface ObsInfoService{
    /** 
     * 通过ID查询单条数据 
     *
     * @param id 主键
     * @return 实例对象
     */
    ObsInfo queryById(Integer id);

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
      * @param fileName
      * @param bucketName
      * @param projectId
      * @param userId
      * @param response
      * @return
      */
     DataResult downloadFile(String fileName, String bucketName, int projectId, String userId, HttpServletResponse response);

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

     DataResult queryBuket1();

     /**
      * 获取桶内信息
      *
      * @return
      */
     DataResult queryBuketFileInfo(ObsInfo obsInfo, String userName, String userId);
 }