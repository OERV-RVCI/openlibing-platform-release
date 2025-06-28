package com.openlibing.platformrelease.business.service.impl;

import com.obs.services.ObsClient;
import com.obs.services.exception.ObsException;
import com.obs.services.model.ListObjectsRequest;
import com.obs.services.model.ObjectListing;
import com.obs.services.model.S3Object;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.common.utils.ObsUtil;
import com.openlibing.platformrelease.business.entity.base.HwProjectEntity;
import com.openlibing.platformrelease.business.enums.BuketStatusEnum;
import com.openlibing.platformrelease.business.mapper.obs.HwProjectInfoMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.openlibing.platformrelease.business.entity.ObsInfo;
import com.openlibing.platformrelease.business.mapper.obs.ObsInfoMapper;
import com.openlibing.platformrelease.business.service.ObsInfoService;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * obs_info;(obs_info)表服务实现类
 *
 * @author : http://www.chiner.pro
 * @date : 2025-6-25
 */
@Service
public class ObsInfoServiceImpl implements ObsInfoService {

    @Value("${obs.endpoint}")
    private String obsEndPoint;


    @Value("${security.part1}")
    private String part1;

    @Autowired
    private ObsInfoMapper obsInfoMapper;

    @Autowired
    private HwProjectInfoMapper hwProjectInfoMapper;

    // 日志记录器，用于记录日志信息
    private static final Logger LOGGER = LoggerFactory.getLogger(ObsInfoServiceImpl.class);

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * 通过ID查询单条数据
     *
     * @param id 主键
     * @return 实例对象
     */
    public ObsInfo queryById(Integer id) {
        return obsInfoMapper.queryById(id);
    }

    /**
     * 新增数据
     *
     * @param obsInfo 实例对象
     * @return 实例对象
     */
    public ObsInfo insert(ObsInfo obsInfo) {
        obsInfoMapper.insert(obsInfo);
        return obsInfo;
    }

    /**
     * 更新数据
     *
     * @param obsInfo  实例对象
     * @param userName
     * @param userId
     * @return 实例对象
     */
    public DataResult update(ObsInfo obsInfo, String userName, String userId) {
        int checked = obsInfoMapper.checkBucketPermissionOPT(userId, obsInfo.getProjectId());
        if (checked == 0) {
            return DataResult.successMessage("buket no permission");
        }
        obsInfo.setUpdateTime(sdf.format(new Date()));
        obsInfo.setCreatedBy(userName);
        int update = obsInfoMapper.update(obsInfo);
        if (update > 0) {
            return DataResult.successMessage("buket update success");
        }
        return DataResult.failureMessage("buket update error");
    }

    /**
     * obs对象下载
     *
     * @param fileName
     * @param bucketName
     * @param projectId
     * @param userId
     * @param response
     * @return
     */
    @Override
    public DataResult downloadFile(String fileName, String bucketName, int projectId, String userId, HttpServletResponse response) {
        int checked = obsInfoMapper.checkBucketPermission(userId, projectId);
        if (checked == 0) {
            return DataResult.successMessage("buket no permission");
        }
        getExportData2OBS(fileName, bucketName, projectId, response);
        return DataResult.successMessage("success");
    }

    /**
     * 获取桶列表信息
     *
     * @param obsInfo
     * @param userId
     * @return
     */
    @Override
    public DataResult queryBuket(ObsInfo obsInfo, String userId) {
        int checked = obsInfoMapper.checkBucketPermission(userId, obsInfo.getProjectId());
        if (checked == 0) {
            return DataResult.failureMessage("buket no permission");
        }
        if (StringUtils.isBlank(obsInfo.getType())) {
            obsInfo.setStatus(BuketStatusEnum.YES.getCode());
        }
        obsInfo.setOffset((obsInfo.getPageNum() - 1) * obsInfo.getPageSize());
        List<ObsInfo> obsInfos = obsInfoMapper.queryAllByLimit(obsInfo);
        long count = obsInfoMapper.count(obsInfo);
        Map<String, Object> map = new HashMap<>();
        map.put("count", count);
        map.put("data", obsInfos);
        return DataResult.successData(map);
    }

    @Override
    public void syncProjectOBSBukets() {
        List<HwProjectEntity> hwProjectEntities = hwProjectInfoMapper.queryHwProjectInfo(null);
        hwProjectEntities.forEach(hwProjectEntity -> {
            getOBSBukets(hwProjectEntity);
        });
    }

    @Override
    public DataResult queryBuket1() {
        syncProjectOBSBukets();
        return DataResult.successMessage("success");
    }


    @Override
    public DataResult queryBuketFileInfo(ObsInfo obsInfo, String userName, String userId) {
        int checked = obsInfoMapper.checkBucketPermission(userId, obsInfo.getProjectId());
        if (checked == 0) {
            return DataResult.successMessage("buket no permission");
        }
        try {
            List<HwProjectEntity> hwProjectEntities = hwProjectInfoMapper.queryHwProjectInfo(obsInfo.getProjectId());
            if (CollectionUtils.isEmpty(hwProjectEntities)) {
                return DataResult.failureMessage("项目信息不存在");
            }
            ObsClient obsClient = getObsClient(hwProjectEntities.get(0));
            ListObjectsRequest request = new ListObjectsRequest(obsInfo.getBucketName());
            String filePath = obsInfo.getFilePath();
            if (StringUtils.isNotBlank(filePath)) {
                if (!filePath.endsWith("/")) {
                    filePath += "/";
                }
                request.setPrefix(filePath);
            }
            request.setDelimiter("/");
            ObjectListing result = obsClient.listObjects(request);
            List<S3Object> objectSummaries = result.getObjectSummaries();
            String finalFilePath = filePath;
            objectSummaries = objectSummaries.stream().filter(obj -> {
                // 去掉返回的第一个空的文件夹
                boolean dir = !obj.getObjectKey().equals(finalFilePath);
                // 如果没有搜索直接返回
                if (StringUtils.isBlank(obsInfo.getPrevMarker())) {
                    return dir;
                }
                boolean contains = obj.getObjectKey().contains(obsInfo.getPrevMarker());
                return dir && contains;
            }).collect(Collectors.toList());

            HashMap<String, Object> hashMap = new HashMap<>();
            // 搜索过滤
            List<String> commonPrefixes = result.getCommonPrefixes().stream().filter(obj -> {
                if (StringUtils.isBlank(obsInfo.getPrevMarker())) {
                    return true;
                }
                return obj.contains(obsInfo.getPrevMarker());
            }).collect(Collectors.toList());
            // 合并文件和文件夹
            List<Object> allItems = new ArrayList<>();
            allItems.addAll(commonPrefixes);
            allItems.addAll(objectSummaries);
            hashMap.put("total", allItems.size());
            int fromIndex = (obsInfo.getPageNum() - 1) * obsInfo.getPageSize();
            int toIndex = Math.min(fromIndex + obsInfo.getPageSize(), allItems.size());
            if (fromIndex > toIndex) {
                return DataResult.failureMessage("OBS分页异常");
            }
            hashMap.put("pageData", allItems.subList(fromIndex, toIndex));
            return DataResult.successData(hashMap);
        } catch (ObsException e) {
            return DataResult.failureMessage("OBS操作失败: " + e.getErrorMessage());
        } catch (Exception e) {
            return DataResult.failureMessage("系统异常: " + e.getMessage());
        }
    }


    /**
     * 定时任务获取项目的桶数据
     */
    public void getOBSBukets(HwProjectEntity hwProjectEntity) {
        ObsClient obsClient = getObsClient(hwProjectEntity);
        if (!CollectionUtils.isEmpty(obsClient.listBuckets())) {
            obsClient.listBuckets().forEach(buket -> {
                ObsInfo obsInfo = new ObsInfo();
                obsInfo.setBucketName(buket.getBucketName());
                // 默认桶不开启
                obsInfo.setStatus(BuketStatusEnum.NO.getCode());
                obsInfo.setProjectId(hwProjectEntity.getProjectId());
                obsInfo.setCreatedTime(sdf.format(new Date()));
                obsInfo.setUpdateTime(sdf.format(new Date()));
                obsInfoMapper.insert(obsInfo);
            });
        }
    }

    private ObsClient getObsClient(HwProjectEntity hwProjectEntity) {
        String[] split = obsEndPoint.split("\\.");
        //不同华为项目构建新的endpoint
        String newEndPoint = split[0] + "." + hwProjectEntity.getRegion() + "." + split[2] + "." + split[3];
        ObsClient obsClient = ObsUtil.createObsClient(SecurityUtil.decrypt(hwProjectEntity.getAk(), part1),
                SecurityUtil.decrypt(hwProjectEntity.getSk(), part1), newEndPoint);
        return obsClient;
    }

    /**
     * 对象存储 下载
     *
     * @param objectKey
     * @param projectId
     * @return
     */
    public void getExportData2OBS(String objectKey, String bucketName, int projectId, HttpServletResponse response) {
        // 从对象存储服务器流式下载文件
        List<HwProjectEntity> hwProjectEntities = hwProjectInfoMapper.queryHwProjectInfo(projectId);
        if (CollectionUtils.isEmpty(hwProjectEntities)) {
            return;
        }
        ObsClient obsClient = getObsClient(hwProjectEntities.get(0));
        try (InputStream input = obsClient.getObject(bucketName, objectKey).getObjectContent()) {
            // 设置响应头
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "inline; filename=" + objectKey);
            // 流式传输
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                response.getOutputStream().write(buffer, 0, bytesRead);
            }
            response.flushBuffer();
        } catch (Exception e) {
            LOGGER.error("下载obs对象失败------------：{}", e.getMessage());
        }
    }
}