package com.openlibing.platformrelease.common.aop.log.openeuler;


import com.alibaba.fastjson2.JSON;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewFieldItemWriteModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewFieldWriteModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewInfoModel;
import com.openlibing.platformrelease.openeuler.entity.model.ReviewItemModel;
import com.openlibing.platformrelease.openeuler.impl.PublishreviewDelegateImpl;
import com.openlibing.platformrelease.openeuler.operation.PublishReviewOperation;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.*;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.OPERATION_MODULE_PUBLISH_REVIEW;

/**
 * Description: 日志切面处理类-lts发布设置
 *
 * @author lzl
 * @since 2025-10-22 14:39
 */
@Slf4j
@Component
public class PublishReviewHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Autowired
    private PublishReviewOperation publishReviewOperation;

    @Autowired
    private PublishreviewDelegateImpl publishreviewDelegateImpl;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_PUBLISH_REVIEW, this);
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
        // lts软件发布-新增评审领域
        if (OpenEulerLogOperationAndModule.ADD_REVIEW_FIELD.equals(operation)) {
            return "";
        }
        // lts软件发布-修改评审领域
        else if (OpenEulerLogOperationAndModule.UPDATE_REVIEW_FIELD.equals(operation)) {
            if (paramsMap.get("fieldModel") instanceof ReviewFieldWriteModel dto) {
                ReviewFieldWriteModel oldEntity = publishReviewOperation.getFieldByFieldId(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts软件发布-删除评审领域
        else if (OpenEulerLogOperationAndModule.DELETE_REVIEW_FIELD.equals(operation)) {
            String fieldId = String.valueOf(paramsMap.get("fieldId"));
            ReviewFieldWriteModel oldEntity = publishReviewOperation.getFieldByFieldId(fieldId);
            return JSON.toJSONString(oldEntity);
        }

        // lts软件发布-新增评审项
        else if (OpenEulerLogOperationAndModule.ADD_REVIEW_FIELD_ITEM.equals(operation)) {
            return "";
        }
        // lts软件发布-修改评审项
        else if (OpenEulerLogOperationAndModule.UPDATE_REVIEW_FIELD_ITEM.equals(operation)) {
            if (paramsMap.get("itemModel") instanceof ReviewFieldItemWriteModel dto) {
                ReviewFieldItemWriteModel oldEntity = publishReviewOperation.queryReviewFieldItemId(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // lts软件发布-删除评审项
        else if (OpenEulerLogOperationAndModule.DELETE_REVIEW_FIELD_ITEM.equals(operation)) {
            String fieldItemId = String.valueOf(paramsMap.get("fieldItemId"));
            List<String> idList = Arrays.stream(fieldItemId.split(","))
                    .toList();
            List<ReviewFieldItemWriteModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                ReviewFieldItemWriteModel oldEntity = publishReviewOperation.queryReviewFieldItemId(id);
                oldEntityList.add(oldEntity);
            }
            return JSON.toJSONString(oldEntityList);
        }

        // lts软件发布-新增update评审单
        else if (OpenEulerLogOperationAndModule.ADD_REVIEW.equals(operation)) {
            return "";
        }
        // lts软件发布-修改update评审单
        else if (OpenEulerLogOperationAndModule.UPDATE_REVIEW.equals(operation)) {
            if (paramsMap.get("reviewItemModel") instanceof ReviewItemModel dto) {
                ReviewInfoModel reviewInfoModel = dto.getReviewInfo();
                String reviewId = reviewInfoModel.getId();
                ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(reviewId);
                ReviewItemModel reviewItem = new ReviewItemModel();
                reviewItem.setReviewInfo(reviewInfo);
                reviewItem.setReviewFields(publishreviewDelegateImpl.queryReviewFields(reviewId));
                return JSON.toJSONString(reviewItem);
            }
        }
        // lts软件发布-删除update评审单
        else if (OpenEulerLogOperationAndModule.DELETE_REVIEW.equals(operation)) {
            String reviewId = String.valueOf(paramsMap.get("reviewId"));
            List<String> idList = Arrays.stream(reviewId.split(","))
                    .toList();
            List<ReviewInfoModel> oldEntityList = new ArrayList<>();
            for (String id : idList) {
                ReviewInfoModel oldEntity = publishReviewOperation.queryReviewInfoByReviewId(id);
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

        // lts软件发布-新增评审领域
        if (OpenEulerLogOperationAndModule.ADD_REVIEW_FIELD.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增评审领域";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ReviewFieldWriteModel newEntity = publishReviewOperation.getFieldByFieldId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-修改评审领域
        else if (OpenEulerLogOperationAndModule.UPDATE_REVIEW_FIELD.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改评审领域";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ReviewFieldWriteModel newEntity = publishReviewOperation.getFieldByFieldId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-删除评审领域
        else if (OpenEulerLogOperationAndModule.DELETE_REVIEW_FIELD.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除评审领域";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // lts软件发布-新增评审项
        else if (OpenEulerLogOperationAndModule.ADD_REVIEW_FIELD_ITEM.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增评审项";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ReviewFieldItemWriteModel newEntity = publishReviewOperation.queryReviewFieldItemId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-修改评审项
        else if (OpenEulerLogOperationAndModule.UPDATE_REVIEW_FIELD_ITEM.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改评审项";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ReviewFieldItemWriteModel newEntity = publishReviewOperation.queryReviewFieldItemId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // lts软件发布-删除评审项
        else if (OpenEulerLogOperationAndModule.DELETE_REVIEW_FIELD_ITEM.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除评审项";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            logsDetailVO.setNewData("");
        }

        // lts软件发布-新增update评审单
        else if (OpenEulerLogOperationAndModule.ADD_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增update评审单";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ReviewFieldItemWriteModel newEntity = publishReviewOperation.queryReviewFieldItemId(resultMap.get("result").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));

                String reviewId = resultMap.get("result").toString();
                List<String> idList = Arrays.stream(reviewId.split(","))
                        .toList();
                List<ReviewItemModel> oldEntityList = new ArrayList<>();
                for (String id : idList) {
                    ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(id);
                    ReviewItemModel reviewItem = new ReviewItemModel();
                    reviewItem.setReviewInfo(reviewInfo);
                    reviewItem.setReviewFields(publishreviewDelegateImpl.queryReviewFields(resultMap.get("result").toString()));
                    oldEntityList.add(reviewItem);
                }
                logsDetailVO.setNewData(JSON.toJSONString(oldEntityList));
            }
        }
        // lts软件发布-修改update评审单
        else if (OpenEulerLogOperationAndModule.UPDATE_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改update评审单";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                ReviewInfoModel reviewInfo = publishReviewOperation.queryReviewInfoByReviewId(resultMap.get("result").toString());
                ReviewItemModel reviewItem = new ReviewItemModel();
                reviewItem.setReviewInfo(reviewInfo);
                reviewItem.setReviewFields(publishreviewDelegateImpl.queryReviewFields(resultMap.get("result").toString()));
                logsDetailVO.setNewData(JSON.toJSONString(reviewItem));
            }
        }
        // lts软件发布-删除update评审单
        else if (OpenEulerLogOperationAndModule.DELETE_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除update评审单";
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