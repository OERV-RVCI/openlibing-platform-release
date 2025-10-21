package com.openlibing.platformrelease.common.aop.log.openeuler;


import com.alibaba.fastjson2.JSON;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule;
import com.openlibing.platformrelease.openeuler.entity.model.lts.*;
import com.openlibing.platformrelease.openeuler.operation.LtsBaseInfoOperation;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.OPERATION_MODULE_LTS_BASE_INFO;

/**
 * Description: 日志切面处理类-lts评审单
 *
 * @author lzl
 * @since 2025-10-22 14:39
 */
@Slf4j
@Component
public class LtsBaseInfoHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Autowired
    private LtsBaseInfoOperation ltsBaseInfoOperation;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_LTS_BASE_INFO, this);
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
        // lts软件发布-新增评审
        if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW.equals(operation)) {
            return "";
        }
        // lts软件发布-修改评审
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW.equals(operation)) {
            if (paramsMap.get("ltsReviewItems") instanceof LtsReviewItems dto) {
                LtsReviewItems oldEntity = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts软件发布-删除评审
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW.equals(operation)) {
            String reviewId = String.valueOf(paramsMap.get("reviewId"));
            List<String> idList = Arrays.stream(reviewId.split(","))
                    .toList();
            List<LtsReviewItems> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                LtsReviewItems oldEntity = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }

        // lts发布设置-新增sig组
        else if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW_SIG.equals(operation)) {
            return "";
        }
        // lts发布设置-修改sig组
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_SIG.equals(operation)) {
            if (paramsMap.get("ltsReviewSigModel") instanceof LtsReviewSigModel dto) {
                LtsReviewSigModel oldEntity = ltsBaseInfoOperation.queryLtsReviewSigById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts发布设置-删除sig组
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW_SIG.equals(operation)) {
            String sigId = String.valueOf(paramsMap.get("sigId"));
            LtsReviewSigModel oldEntity = ltsBaseInfoOperation.queryLtsReviewSigById(sigId);
            return JSON.toJSONString(oldEntity);
        }

        // lts发布设置-新增sig组成员
        else if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW_SIG_MEMBER.equals(operation)) {
            return "";
        }
        // lts发布设置-修改sig组成员
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_SIG_MEMBER.equals(operation)) {
            if (paramsMap.get("ltsReviewSigMemberModel") instanceof LtsReviewSigMemberModel dto) {
                LtsReviewSigMemberModel oldEntity = ltsBaseInfoOperation.queryLtsReviewSigMemberById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts发布设置-删除sig组成员
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW_SIG_MEMBER.equals(operation)) {
            String sigMemberId = String.valueOf(paramsMap.get("sigMemberId"));
            List<String> idList = Arrays.stream(sigMemberId.split(","))
                    .toList();
            List<LtsReviewSigMemberModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                LtsReviewSigMemberModel oldEntity = ltsBaseInfoOperation.queryLtsReviewSigMemberById(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }

        // lts发布设置-新增版本号
        else if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW_VERSION.equals(operation)) {
            return "";
        }
        // lts发布设置-修改版本号
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_VERSION.equals(operation)) {
            if (paramsMap.get("ltsReviewVersionModel") instanceof LtsReviewVersionModel dto) {
                LtsReviewVersionModel oldEntity = ltsBaseInfoOperation.queryLtsReviewVersionById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts发布设置-删除版本号
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW_VERSION.equals(operation)) {
            String versionId = String.valueOf(paramsMap.get("versionId"));
            List<String> idList = Arrays.stream(versionId.split(","))
                    .toList();
            List<LtsReviewVersionModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                LtsReviewVersionModel oldEntity = ltsBaseInfoOperation.queryLtsReviewVersionById(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }


        // lts发布设置-修改评审项
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_FIELD_ITEM.equals(operation)) {
            if (paramsMap.get("ltsReviewFieldItemModel") instanceof LtsReviewFieldItemModel dto) {
                LtsReviewFieldItemModel oldEntity = ltsBaseInfoOperation.queryLtsReviewFieldItemById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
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

        // lts软件发布-新增评审
        if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增lts评审单";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewItems newEntity = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-修改评审
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改lts评审单";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewItems newEntity = ltsBaseInfoOperation.queryLtsReviewItemByReviewId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-删除评审
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除lts评审单";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // lts发布设置-新增sig组
        else if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW_SIG.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增sig组";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewSigModel newEntity = ltsBaseInfoOperation.queryLtsReviewSigById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts发布设置-修改sig组
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_SIG.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改sig组";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewSigModel newEntity = ltsBaseInfoOperation.queryLtsReviewSigById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts发布设置-删除sig组
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW_SIG.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除sig组";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // lts发布设置-新增sig组成员
        else if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW_SIG_MEMBER.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增sig组成员";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewSigMemberModel newEntity = ltsBaseInfoOperation.queryLtsReviewSigMemberById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts发布设置-修改sig组成员
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_SIG_MEMBER.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改sig组成员";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewSigMemberModel newEntity = ltsBaseInfoOperation.queryLtsReviewSigMemberById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts发布设置-删除sig组成员
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW_SIG_MEMBER.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除sig组成员";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // lts发布设置-新增lts评审单版本号
        else if (OpenEulerLogOperationAndModule.ADD_LTS_REVIEW_VERSION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增lts评审单版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewVersionModel newEntity = ltsBaseInfoOperation.queryLtsReviewVersionById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts发布设置-修改lts评审单版本号
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_VERSION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改lts评审单版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewVersionModel newEntity = ltsBaseInfoOperation.queryLtsReviewVersionById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts发布设置-删除lts评审单版本号
        else if (OpenEulerLogOperationAndModule.DELETE_LTS_REVIEW_VERSION.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除lts评审单版本号";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // lts发布设置-修改评审项
        else if (OpenEulerLogOperationAndModule.UPDATE_LTS_REVIEW_FIELD_ITEM.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改lts评审单评审项";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                LtsReviewFieldItemModel newEntity = ltsBaseInfoOperation.queryLtsReviewFieldItemById(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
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