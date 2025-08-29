package com.openlibing.platformrelease.common.aop.log;


import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.dto.base.ReleaseFieldItemsReviewDTO;
import com.openlibing.platformrelease.business.dto.decison.ReleaseDecisionDTO;
import com.openlibing.platformrelease.business.entity.base.ReleaseFieldItemsReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewEntity;
import com.openlibing.platformrelease.business.entity.base.ReleaseReviewVirusScanEntity;
import com.openlibing.platformrelease.business.enums.DelFlagEnum;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.business.mapper.base.ReleaseFieldItemsReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewDao;
import com.openlibing.platformrelease.business.mapper.base.ReleaseReviewVirusScanDao;
import com.openlibing.platformrelease.common.constants.LogOperationAndModule;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.OPERATION_MODULE_RELEASE_REVIEW;

/**
 * Description: 日志切面处理类-发布领域
 *
 * @author lzl
 * @since 2025-05-22 14:39
 */
@Slf4j
@Component
public class ReleaseReviewHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Resource
    private ReleaseFieldItemsReviewDao releaseFieldItemReviewDao;// 评审单评审项表
    @Resource
    private ReleaseReviewDao releaseReviewDao;// 发布评审单
    @Resource
    private ReleaseReviewVirusScanDao releaseReviewVirusScanDao; // 发布评审单病毒扫描详情

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_RELEASE_REVIEW, this);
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
        // 评审评审单评审项
        if (LogOperationAndModule.UPDATE_RELEASE_FIELD_ITEMS_REVIEW.equals(operation)) {
            if (paramsMap.get("dto") instanceof ReleaseFieldItemsReviewDTO) {
                ReleaseFieldItemsReviewDTO dto = (ReleaseFieldItemsReviewDTO) paramsMap.get("dto");
                ReleaseFieldItemsReviewEntity oldEntity = releaseFieldItemReviewDao.selectById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // 病毒扫描
        else if (LogOperationAndModule.UPDATE_RELEASE_VIRUS_SCAN_REVIEW.equals(operation)) {
            String reviewId = String.valueOf(paramsMap.get("reviewId"));
            List<ReleaseReviewVirusScanEntity> oldVirusScanEntityList = releaseReviewVirusScanDao.selectList(
                    new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                            .eq(ReleaseReviewVirusScanEntity::getDelFlag, DelFlagEnum.NO.getCode())
                            .eq(ReleaseReviewVirusScanEntity::getReviewId, reviewId)
            );
            return JSON.toJSONString(oldVirusScanEntityList);
        }
        // 发布决策
        else if (LogOperationAndModule.UPDATE_RELEASE_DECISION_REVIEW.equals(operation)) {
            if (paramsMap.get("dto") instanceof ReleaseDecisionDTO) {
                ReleaseDecisionDTO dto = (ReleaseDecisionDTO) paramsMap.get("dto");
                ReleaseReviewEntity oldEntity = releaseReviewDao.selectById(dto.getReviewId());
                ReleaseDecisionDTO oldDecisionDTO = ConvertUtils.sourceToTarget(oldEntity, ReleaseDecisionDTO.class);
                return JSON.toJSONString(oldDecisionDTO);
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

        // 评审评审单评审项
        if (LogOperationAndModule.UPDATE_RELEASE_FIELD_ITEMS_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "评审评审单评审项";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                ReleaseFieldItemsReviewEntity newEntity = releaseFieldItemReviewDao.selectById(resultMap.get("data").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // 病毒扫描
        else if (LogOperationAndModule.UPDATE_RELEASE_VIRUS_SCAN_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "病毒扫描";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                List<ReleaseReviewVirusScanEntity> newVirusScanEntityList = releaseReviewVirusScanDao.selectList(
                        new LambdaQueryWrapper<ReleaseReviewVirusScanEntity>()
                                .eq(ReleaseReviewVirusScanEntity::getDelFlag, DelFlagEnum.NO.getCode())
                                .eq(ReleaseReviewVirusScanEntity::getReviewId, resultMap.get("data").toString())
                );
                logsDetailVO.setNewData(JSON.toJSONString(newVirusScanEntityList));
            }
        }
        // 发布决策
        else if (LogOperationAndModule.UPDATE_RELEASE_DECISION_REVIEW.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "发布决策";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                ReleaseReviewEntity newEntity = releaseReviewDao.selectById(resultMap.get("data").toString());
                ReleaseDecisionDTO newDecisionDTO = ConvertUtils.sourceToTarget(newEntity, ReleaseDecisionDTO.class);
                logsDetailVO.setNewData(JSON.toJSONString(newDecisionDTO));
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
