package com.openlibing.platformrelease.common.aop.log.openeuler;


import com.alibaba.fastjson2.JSON;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule;
import com.openlibing.platformrelease.openeuler.entity.model.ManyFrameworkReviewsModel;
import com.openlibing.platformrelease.openeuler.entity.model.ManyFrameworkReviewsVoModel;
import com.openlibing.platformrelease.openeuler.operation.ManyFrameworkReleaseOperation;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.OPERATION_MODULE_MANY_FRAMEWORK;

/**
 * Description: 日志切面处理类-多架构发布模块
 *
 * @author lzl
 * @since 2025-10-22 14:39
 */
@Slf4j
@Component
public class ManyFrameworkHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Autowired
    private ManyFrameworkReleaseOperation manyFrameworkReleaseOperation;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_MANY_FRAMEWORK, this);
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
        // lts软件发布-新增多架构发布
        if (OpenEulerLogOperationAndModule.ADD_MANY_FRAMEWORK.equals(operation)) {
            return "";
        }
        // lts软件发布-修改多架构发布
        else if (OpenEulerLogOperationAndModule.UPDATE_MANY_FRAMEWORK.equals(operation)) {
            if (paramsMap.get("manyFrameworkReviewsVoModel") instanceof ManyFrameworkReviewsVoModel dto) {
                ManyFrameworkReviewsModel oldEntity = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts软件发布-删除多架构发布
        else if (OpenEulerLogOperationAndModule.DELETE_MANY_FRAMEWORK.equals(operation)) {
            String ids = String.valueOf(paramsMap.get("ids"));
            List<String> idList = Arrays.stream(ids.split(","))
                    .toList();
            List<ManyFrameworkReviewsModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                ManyFrameworkReviewsModel oldEntity = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(id);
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

        // lts软件发布-新增多架构发布
        if (OpenEulerLogOperationAndModule.ADD_MANY_FRAMEWORK.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增多架构发布";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                String ids = resultMap.get("result").toString();
                List<String> idList = Arrays.stream(ids.split(","))
                        .toList();
                List<ManyFrameworkReviewsModel> oldEntityList = new ArrayList<>();
                for (String id : idList) {
                    ManyFrameworkReviewsModel oldEntity = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(id);
                    oldEntityList.add(oldEntity);
                }
                logsDetailVO.setNewData(JSON.toJSONString(oldEntityList));
            }
        }
        // lts软件发布-修改多架构发布
        else if (OpenEulerLogOperationAndModule.UPDATE_MANY_FRAMEWORK.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改多架构发布";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ManyFrameworkReviewsModel newEntity = manyFrameworkReleaseOperation.queryManyFrameworkReviewsById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-删除多架构发布
        else if (OpenEulerLogOperationAndModule.DELETE_MANY_FRAMEWORK.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除多架构发布";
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