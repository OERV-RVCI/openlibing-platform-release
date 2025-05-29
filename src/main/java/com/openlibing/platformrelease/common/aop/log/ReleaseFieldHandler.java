package com.openlibing.platformrelease.common.aop.log;


import com.alibaba.fastjson2.JSON;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.dto.config.ReleaseFieldDTO;
import com.openlibing.platformrelease.business.entity.config.ReleaseFieldEntity;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.business.mapper.config.ReleaseFieldDao;
import com.openlibing.platformrelease.common.constants.LogOperationAndModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import java.util.Map;
import java.util.Objects;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.OPERATION_MODULE_RELEASE_FIELD;

/**
 * Description: 日志切面处理类-发布领域
 *
 * @author lzl
 * @since 2025-05-22 14:39
 */
@Slf4j
@Component
public class ReleaseFieldHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Resource
    private ReleaseFieldDao releaseFieldDao;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_RELEASE_FIELD, this);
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
        // 新增发布领域
        if (LogOperationAndModule.ADD_RELEASE_FIELD.equals(operation)) {
            return "";
        }
        // 修改发布领域
        else if (LogOperationAndModule.UPDATE_RELEASE_FIELD.equals(operation)) {
            if (paramsMap.get("dto") instanceof ReleaseFieldDTO) {
                ReleaseFieldDTO dto = (ReleaseFieldDTO) paramsMap.get("dto");
                ReleaseFieldEntity oldEntity = releaseFieldDao.selectById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // 删除发布领域
        else if (LogOperationAndModule.DELETE_RELEASE_FIELD.equals(operation)) {
            String id = String.valueOf(paramsMap.get("id"));
            ReleaseFieldEntity oldEntity = releaseFieldDao.selectById(id);
            return JSON.toJSONString(oldEntity);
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

        // 新增发布领域
        if (LogOperationAndModule.ADD_RELEASE_FIELD.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "新增发布领域";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData("");
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                ReleaseFieldEntity newEntity = releaseFieldDao.selectById(resultMap.get("data").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // 修改发布领域
        else if (LogOperationAndModule.UPDATE_RELEASE_FIELD.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "修改发布领域";
            logsDetailVO.setRemark(remark);
            logsDetailVO.setOldData(oldDataJsonString);
            if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                ReleaseFieldEntity newEntity = releaseFieldDao.selectById(resultMap.get("data").toString());
                logsDetailVO.setNewData(JSON.toJSONString(newEntity));
            }
        }
        // 删除发布领域
        else if (LogOperationAndModule.DELETE_RELEASE_FIELD.equals(operation)) {
            logsDetailVO.setIsDetail("true");
            String remark = "删除发布领域";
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
