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
     * 新增数据
     *
     * @param obsInfo 实例对象
     * @return 实例对象
     */
    ObsInfo insert(ObsInfo obsInfo);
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
     * 通过主键删除数据
     *
     * @param id 主键
     * @return 是否成功
     */
    boolean deleteById(Integer id);

     /**
      * 下载obs文件
      *
      * @param fileName
      * @param bucketName
      * @param projectId
      * @param response
      * @return
      */
     DataResult downloadFile(String fileName, String bucketName, int projectId, HttpServletResponse response);

     /**
      * 获取桶信息
      *
      * @param obsInfo
      * @return
      */
     DataResult queryBuket(ObsInfo obsInfo);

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
     DataResult queryBuketFileInfo(ObsInfo obsInfo);
 }