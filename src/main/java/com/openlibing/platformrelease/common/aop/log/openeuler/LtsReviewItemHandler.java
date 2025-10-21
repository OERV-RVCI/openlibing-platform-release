package com.openlibing.platformrelease.common.aop.log.openeuler;


import com.alibaba.fastjson2.JSON;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule;
import com.openlibing.platformrelease.openeuler.entity.model.lts.LtsAtTestResultModels;
import com.openlibing.platformrelease.openeuler.entity.vo.lts.LtsAtTestResultVo;
import com.openlibing.platformrelease.openeuler.impl.LtsreviewitemDelegateImpl;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.openlibing.platformrelease.common.constants.OpenEulerLogOperationAndModule.OPERATION_MODULE_LTS_REVIEW_ITEM;

/**
 * Description: 日志切面处理类-lts发布评审模块
 *
 * @author lzl
 * @since 2025-10-22 14:39
 */
@Slf4j
@Component
public class LtsReviewItemHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Autowired
    private LtsreviewitemDelegateImpl ltsreviewitemDelegateImpl;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_LTS_REVIEW_ITEM, this);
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
        // lts发布评审-提交AT测试结果
        if (OpenEulerLogOperationAndModule.UPDATE_LTS_AT_TEST_RESULT.equals(operation)) {
            if (paramsMap.get("ltsAtTestResultModels") instanceof LtsAtTestResultModels dto) {
                List<LtsAtTestResultVo> atTestResultList = ltsreviewitemDelegateImpl.getAtTestResultList(dto.getRoundId());
                return JSON.toJSONString(atTestResultList);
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

        // lts发布评审-提交AT测试结果
        if (OpenEulerLogOperationAndModule.UPDATE_LTS_AT_TEST_RESULT.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "提交AT测试结果";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("result"))) {
                List<LtsAtTestResultVo> newEntity = ltsreviewitemDelegateImpl.getAtTestResultList(resultMap.get("result").toString());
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