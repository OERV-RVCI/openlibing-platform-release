package com.openlibing.platformrelease.business.service.impl;

import com.obs.services.ObsClient;
import com.obs.services.exception.ObsException;
import com.obs.services.model.AccessControlList;
import com.obs.services.model.BucketMetadataInfoRequest;
import com.obs.services.model.BucketMetadataInfoResult;
import com.obs.services.model.BucketStorageInfo;
import com.obs.services.model.GrantAndPermission;
import com.obs.services.model.ListObjectsRequest;
import com.obs.services.model.ObjectListing;
import com.obs.services.model.S3Object;
import com.openlibing.common.pojo.response.DataResult;
import com.openlibing.common.security.security.SecurityUtil;
import com.openlibing.common.utils.ObsUtil;
import com.openlibing.platformrelease.business.entity.base.HwProjectEntity;
import com.openlibing.platformrelease.business.enums.BuketStatusEnum;
import com.openlibing.platformrelease.business.mapper.obs.HwProjectInfoMapper;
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

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * obs_info;(obs_info)表服务实现类
 *
 * @date : 2025-6-25
 */
@Service
public class ObsInfoServiceImpl implements ObsInfoService {

    @Value("${obs.endpoint}")
    private String obsEndPoint;

    @Value("${obs.downloadUrl}")
    private String downloadUrl;

    @Value("${obs.huawei}")
    private String obsHuawei;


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
    @Override
    public DataResult update(ObsInfo obsInfo, String userName, String userId) {
        int checked = obsInfoMapper.checkBucketPermissionOPT(userId, obsInfo.getProjectId());
        if (checked == 0) {
            return DataResult.userNotAuthorized("no permission");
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
     * @param bucketName
     * @param projectId
     * @param userId
     * @return
     */
    @Override
    public DataResult downloadFile(String objectKey, String bucketName, int projectId, String userId) {
        int checked = obsInfoMapper.checkBucketPermission(userId, projectId);
        if (checked == 0) {
            return DataResult.userNotAuthorized("no permission");
        }
        return getOBSLoadURL(objectKey, bucketName, projectId);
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
            return DataResult.userNotAuthorized("no permission");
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
        hwProjectEntities.forEach(hwProjectEntity ->
                getOBSBukets(hwProjectEntity)
        );
    }

    /**
     * 根据项目id同步桶信息
     *
     * @param projectId
     */
    public void syncProjectOBSBuketsByProjectId(Integer projectId) {
        List<HwProjectEntity> hwProjectEntities = hwProjectInfoMapper.queryHwProjectInfo(projectId);
        hwProjectEntities.forEach(hwProjectEntity ->
                getOBSBukets(hwProjectEntity)
        );
    }

    /**
     * 手动定时任务获取桶相关信息
     *
     * @return
     */
    @Override
    public DataResult queryBuketCron() {
        syncProjectOBSBukets();
        return DataResult.successMessage("success");
    }

    /**
     * 手动触发定时任务获取桶相关信息-按社区执行
     *
     * @return
     */
    @Override
    public DataResult queryBuketCronByProjectId(Integer projectId) {
        syncProjectOBSBuketsByProjectId(projectId);
        return DataResult.successMessage("success");
    }


    @Override
    public DataResult queryBuketFileInfo(ObsInfo obsInfo, String userName, String userId) {
        int checked = obsInfoMapper.checkBucketPermission(userId, obsInfo.getProjectId());
        if (checked == 0) {
            return DataResult.userNotAuthorized("no permission");
        }
        try {
            List<HwProjectEntity> hwProjectEntities = hwProjectInfoMapper.queryHwProjectInfo(obsInfo.getProjectId());
            if (CollectionUtils.isEmpty(hwProjectEntities)) {
                return DataResult.failureMessage("项目信息不存在");
            }
            ObsInfo obsInfoNew = obsInfoMapper.queryObsInfo(obsInfo);
            if (StringUtils.isBlank(obsInfoNew.getBucketName())) {
                return DataResult.failureMessage("桶信息不存在");
            }
            // 使用桶的区域数据获取obsClient
            hwProjectEntities.get(0).setRegion(obsInfoNew.getLocation());
            ObsClient obsClient = getObsClient(hwProjectEntities.get(0));
            ListObjectsRequest request = new ListObjectsRequest(obsInfo.getBucketName());
            String filePath = obsInfo.getFilePath();
            // prefix如果前缀匹配为空，表示进入目录，如果不为空则是进行前缀搜索
            if (StringUtils.isBlank(obsInfo.getPrefix())) {
                if (StringUtils.isNotBlank(filePath)&&!filePath.endsWith("/")) {
                    filePath += "/";
                }
            } else {
                // 如果路径为空，说明进行桶内第一层搜索，直接搜索
                if (StringUtils.isBlank(obsInfo.getFilePath())) {
                    filePath = obsInfo.getPrefix();
                } else {
                    if (!filePath.endsWith("/")) {
                        filePath += "/";
                    }
                    filePath = filePath + obsInfo.getPrefix();
                }
            }

            if (StringUtils.isNotBlank(filePath)) {
                request.setPrefix(filePath);
            }

            // 只返回当前目录下的第一级数据
            request.setDelimiter("/");
            request.setMaxKeys(obsInfo.getPageSize());
            request.setMarker(obsInfo.getPrevMarker());
            ObjectListing result = obsClient.listObjects(request);
            String finalFilePath = filePath;
            List<S3Object> objectSummaries = result.getObjectSummaries().stream().filter(obj -> {
                // 去掉返回的第一个空的文件夹
                boolean dir = !obj.getObjectKey().equals(finalFilePath);
                return dir;
            }).collect(Collectors.toList());
            HashMap<String, Object> hashMap = new HashMap<>();
            // 合并文件和文件夹
            List<Object> allItems = new ArrayList<>();
            allItems.addAll(result.getCommonPrefixes());
            allItems.addAll(objectSummaries);
            hashMap.put("total", allItems.size());
            hashMap.put("pageData", allItems);
            hashMap.put("nextMarker", result.getNextMarker());
            hashMap.put("isTruncated", result.isTruncated());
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
        LOGGER.info("{} PROJECT OBS BUCKETS SYNC START: ", hwProjectEntity.getProjectId());
        AtomicReference<ObsClient> obsClient = new AtomicReference<>(getObsClient(hwProjectEntity));
        ArrayList<ObsInfo> obsInfos = new ArrayList<>();
        obsClient.get().listBuckets().forEach(bucket -> {
            ObsInfo obsInfo = new ObsInfo();
            obsInfo.setBucketName(bucket.getBucketName());
            obsInfo.setProjectId(hwProjectEntity.getProjectId());
            //  如果项目对应obs的区域和桶的区域不相同，使用桶的区域，获取桶对应的数据
            if (!bucket.getLocation().equals(hwProjectEntity.getRegion())) {
                hwProjectEntity.setRegion(bucket.getLocation());
                obsClient.set(getObsClient(hwProjectEntity));
            }
            // 1. 获取桶存储用量
            try {
                BucketStorageInfo storageInfo = obsClient.get().getBucketStorageInfo(bucket.getBucketName());
                obsInfo.setStorageSize(storageInfo.getSize());
                obsInfo.setObjectNum(storageInfo.getObjectNumber());// 单位:字节
            } catch (ObsException e) {
                LOGGER.warn("buket get storageInfo:{} error" + bucket.getBucketName());
            }

            try {
                // 2. 获取桶存储类型
                BucketMetadataInfoRequest request = new BucketMetadataInfoRequest(bucket.getBucketName());
                BucketMetadataInfoResult metadata = obsClient.get().getBucketMetadata(request);
                obsInfo.setStorageClass(metadata.getBucketStorageClass().getCode());
            } catch (ObsException e) {
                LOGGER.warn("buket get setStorageClass:{} error" + bucket.getBucketName());
            }
            // 默认设置桶不可见
            obsInfo.setStatus(BuketStatusEnum.NO.getCode());
            obsInfo.setCreatedTime(sdf.format(new Date()));
            obsInfo.setUpdateTime(sdf.format(new Date()));
            obsInfo.setLocation(bucket.getLocation());
            obsInfos.add(obsInfo);
        });

        if (!obsInfos.isEmpty()) {
            obsInfoMapper.insertOrUpdateBatch(obsInfos);
        }
        LOGGER.info("{} PROJECT OBS BUCKETS SYNC END: ", hwProjectEntity.getProjectId());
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
    public DataResult getOBSLoadURL(String objectKey, String bucketName, int projectId) {
        // 从对象存储服务器流式下载文件
        List<HwProjectEntity> hwProjectEntities = hwProjectInfoMapper.queryHwProjectInfo(projectId);
        if (CollectionUtils.isEmpty(hwProjectEntities)) {
            return DataResult.failureMessage("项目不存在");
        }
        ObsInfo obsInfo = new ObsInfo();
        obsInfo.setBucketName(bucketName);
        obsInfo.setProjectId(projectId);
        ObsInfo obsInfoNew = obsInfoMapper.queryObsInfo(obsInfo);
        if (StringUtils.isBlank(obsInfoNew.getBucketName())) {
            return DataResult.failureMessage("桶信息不存在");
        }
        hwProjectEntities.get(0).setRegion(obsInfoNew.getLocation());
        String region = obsInfoNew.getLocation();
        hwProjectEntities.get(0).setRegion(region);
        ObsClient obsClient = getObsClient(hwProjectEntities.get(0));
        AccessControlList acl = null;
        try {
            acl = obsClient.getObjectAcl(bucketName, URLDecoder.decode(objectKey, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            LOGGER.warn("objectKey get :{} error" + objectKey);
        }
        Set<GrantAndPermission> grants = acl.getGrants();
        AtomicBoolean isPublicRead = new AtomicBoolean(false);
        if (!grants.isEmpty()) {
            grants.stream().forEach(grant -> {
                if ("ALL_USERS".equals(grant.getGrantee().getIdentifier()) && "READ".equals(grant.getPermission().getPermissionString())) {
                    isPublicRead.set(true);
                }
            });
        }
        String loadUrl = "";
        // 是否桶内第一层的文件
        boolean isFirstFile = false;
        if (isPublicRead.get()) {
            loadUrl = MessageFormat.format(downloadUrl, bucketName, region, objectKey);
        } else {
            if (!objectKey.contains("/")) {
                isFirstFile = true;
            }
            // 去除尾随的/
            if (objectKey.endsWith("/")) {
                objectKey = objectKey.substring(0, objectKey.length() - 1);
            }
            // 查找并移除最后一个/后的内容
            int lastIndex = objectKey.lastIndexOf("/");
            if (lastIndex != -1) {
                objectKey = objectKey.substring(0, lastIndex);
            }
            loadUrl = MessageFormat.format(obsHuawei, region, region, bucketName, objectKey, region);
            // 如果是桶内第一层文件，进入上一层文件夹
            if (isFirstFile) {
                loadUrl = loadUrl.replace("prefix=" + objectKey + "/&", "");
            }
        }
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("isPublicRead", isPublicRead.get());
        hashMap.put("downloadUrl", loadUrl);
        return DataResult.successData(hashMap);
    }
}