package com.openlibing.platformrelease.common.aop.log.openeuler;


import com.alibaba.fastjson2.JSON;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule;
import com.openlibing.platformrelease.openeuler.entity.model.ReleaseVersionInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.SoftwareRelationModel;
import com.openlibing.platformrelease.openeuler.entity.model.SoftwareRepoManageModel;
import com.openlibing.platformrelease.openeuler.operation.ReleaseConfigurationOperation;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.OPERATION_MODULE_RELEASE_CONFIG;

/**
 * Description: 日志切面处理类-lts发布设置
 *
 * @author lzl
 * @since 2025-10-22 14:39
 */
@Slf4j
@Component
public class ReleaseConfigHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Autowired
    private ReleaseConfigurationOperation releaseConfigurationOperation;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_RELEASE_CONFIG, this);
    }

    /**
     * 修改和删除时, 获取旧数据
     *
     * @param operation 具体操作类型
     * @param paramsMap 请求参数字典
     * @return 旧数据Json字符串
     */
    @Override
    protected String getOldData(String operation, Map<String, Object> paramsMap) {
        // update发布配置-新增版本号
        if (OpenEulerLogOperationAndModule.ADD_RELEASE_VERSION.equals(operation)) {
            return "";
        }
        // update发布配置-修改版本号
        else if (OpenEulerLogOperationAndModule.UPDATE_RELEASE_VERSION.equals(operation)) {
            if (paramsMap.get("releaseVersionInfo") instanceof ReleaseVersionInfoModel dto) {
                Map oldEntity = releaseConfigurationOperation.queryReleaseVersionInfoById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // update发布配置-删除版本号
        else if (OpenEulerLogOperationAndModule.DELETE_RELEASE_VERSION.equals(operation)) {
            String ids = String.valueOf(paramsMap.get("ids"));
            Map oldEntity = releaseConfigurationOperation.queryReleaseVersionInfoById(ids);
            return JSON.toJSONString(oldEntity);
        }
        // update发布配置-批量删除版本号
        else if (OpenEulerLogOperationAndModule.DELETE_RELEASE_VERSION_BATCH.equals(operation)) {
            String ids = String.valueOf(paramsMap.get("ids"));
            List<String> idList = Arrays.stream(ids.split(","))
                    .toList();
            List<Map> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                Map oldEntity = releaseConfigurationOperation.queryReleaseVersionInfoById(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }

        // update发布配置-新增软件包
        else if (OpenEulerLogOperationAndModule.ADD_SOFTWARE_RELATION.equals(operation)) {
            return "";
        }
        // update发布配置-修改软件包
        else if (OpenEulerLogOperationAndModule.UPDATE_SOFTWARE_RELATION.equals(operation)) {
            if (paramsMap.get("softwareRelationModel") instanceof SoftwareRelationModel dto) {
                SoftwareRelationModel oldEntity = releaseConfigurationOperation.querySoftwareRelationById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // update发布配置-删除软件包
        else if (OpenEulerLogOperationAndModule.DELETE_SOFTWARE_RELATION.equals(operation)) {
            String ids = String.valueOf(paramsMap.get("ids"));
            List<String> idList = Arrays.stream(ids.split(","))
                    .toList();
            List<SoftwareRelationModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                SoftwareRelationModel oldEntity = releaseConfigurationOperation.querySoftwareRelationById(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }

        // update发布配置-新增软件包repo源
        else if (OpenEulerLogOperationAndModule.ADD_SOFTWARE_REPO_MANAGE.equals(operation)) {
            return "";
        }
        // update发布配置-修改软件包repo源
        else if (OpenEulerLogOperationAndModule.UPDATE_SOFTWARE_REPO_MANAGE.equals(operation)) {
            if (paramsMap.get("softwareRepoManageModel") instanceof SoftwareRepoManageModel dto) {
                SoftwareRepoManageModel oldEntity = releaseConfigurationOperation.querySoftwareRepoManageById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // update发布配置-删除软件包repo源
        else if (OpenEulerLogOperationAndModule.DELETE_SOFTWARE_REPO_MANAGE.equals(operation)) {
            String ids = String.valueOf(paramsMap.get("ids"));
            List<String> idList = Arrays.stream(ids.split(","))
                    .toList();
            List<SoftwareRepoManageModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                SoftwareRepoManageModel oldEntity = releaseConfigurationOperation.querySoftwareRepoManageById(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }

        return "";
    }

    /**
     * 封装日志数据
     * <p>
     * TODO: 使用了函数副作用修改入参引用值, 后续优化
     *
     * @param operation         操作
     * @param oldDataJsonString 旧数据json字符串
     * @param logsDetailVO      审计日志数据对象
     * @param resultMap         切面返回的结果字典
     */
    @Override
    protected void encapsulatingLogsDetailVO(String operation, String oldDataJsonString, LogsDetailVO logsDetailVO,
                                             Map resultMap) {
        String logCode = Objects.toString(logsDetailVO.getLogCode(),
                Integer.toString(ResultStatusConstant.FAIL.getCode()));
        if (!Integer.toString(ResultStatusConstant.SUCCESS.getCode()).equals(logCode)) {
            return;
        }

        // update发布配置-新增版本号
        if (OpenEulerLogOperationAndModule.ADD_RELEASE_VERSION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                Map newEntity = releaseConfigurationOperation.queryReleaseVersionInfoById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // update发布配置-修改版本号
        else if (OpenEulerLogOperationAndModule.UPDATE_RELEASE_VERSION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                Map newEntity = releaseConfigurationOperation.queryReleaseVersionInfoById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // update发布配置-删除版本号
        else if (OpenEulerLogOperationAndModule.DELETE_RELEASE_VERSION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }
        // update发布配置-删除版本号
        else if (OpenEulerLogOperationAndModule.DELETE_RELEASE_VERSION_BATCH.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "批量删除版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // update发布配置-新增软件包
        else if (OpenEulerLogOperationAndModule.ADD_SOFTWARE_RELATION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增软件包";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                SoftwareRelationModel newEntity = releaseConfigurationOperation.querySoftwareRelationById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // update发布配置-修改软件包
        else if (OpenEulerLogOperationAndModule.UPDATE_SOFTWARE_RELATION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改软件包";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                SoftwareRelationModel newEntity = releaseConfigurationOperation.querySoftwareRelationById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // update发布配置-删除软件包
        else if (OpenEulerLogOperationAndModule.DELETE_SOFTWARE_RELATION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除软件包";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // update发布配置-新增软件包repo源
        else if (OpenEulerLogOperationAndModule.ADD_SOFTWARE_REPO_MANAGE.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增软件包repo源";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                SoftwareRepoManageModel newEntity = releaseConfigurationOperation.querySoftwareRepoManageById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // update发布配置-修改软件包repo源
        else if (OpenEulerLogOperationAndModule.UPDATE_SOFTWARE_REPO_MANAGE.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改软件包repo源";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                SoftwareRepoManageModel newEntity = releaseConfigurationOperation.querySoftwareRepoManageById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // update发布配置-删除软件包repo源
        else if (OpenEulerLogOperationAndModule.DELETE_SOFTWARE_REPO_MANAGE.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除软件包repo源";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }
    }

    /**
     * 保存日志
     *
     * @param tableName    表名
     * @param logsDetailVO 日志数据对象
     */
    @Override
    protected void saveLog(String tableName, LogsDetailVO logsDetailVO) {
        int insert = getLogsMapper.insert(logsDetailVO, tableName);
        if (insert != 1) {
            log.info("insert {} log error", tableName);
        }
    }

}