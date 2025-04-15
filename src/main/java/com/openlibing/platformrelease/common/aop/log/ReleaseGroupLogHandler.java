package com.openlibing.platformrelease.common.aop.log;


import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.openlibing.common.aspect.logapi.AbstractLogHandler;
import com.openlibing.common.aspect.logapi.LoggerAspect;
import com.openlibing.common.constants.ResultStatusConstant;
import com.openlibing.common.pojo.vo.LogsDetailVO;
import com.openlibing.platformrelease.business.dto.config.ReleaseGroupDTO;
import com.openlibing.platformrelease.business.entity.config.ReleaseGroupEntity;
import com.openlibing.platformrelease.business.mapper.GetLogsMapper;
import com.openlibing.platformrelease.business.mapper.config.ReleaseGroupDao;
import com.openlibing.platformrelease.business.service.impl.ReleaseBaseServiceImpl;
import com.openlibing.platformrelease.business.service.impl.ReleaseConfigServiceImpl;
import com.openlibing.platformrelease.business.vo.config.ReleaseGroupVo;
import com.openlibing.platformrelease.common.constants.LogOperationAndModule;
import com.openlibing.platformrelease.common.utils.ConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.openlibing.platformrelease.common.constants.LogOperationAndModule.OPERATION_MODULE_RELEASE_GROUP;

/**
 * Description: 日志切面处理类-发布分组
 *
 * @author lzl
 * @since 2025-04-14 14:39
 */
@Slf4j
@Component
public class ReleaseGroupLogHandler extends AbstractLogHandler {
    @Resource
    private GetLogsMapper getLogsMapper;

    @Resource
    private ReleaseGroupDao releaseGroupDao; // 发布分组
    @Autowired
    private ReleaseConfigServiceImpl releaseConfigServiceImpl;
    @Autowired
    private ReleaseBaseServiceImpl releaseBaseServiceImpl;

    /**
     * 注册handler
     */
    @PostConstruct
    public void init() {
        // 从applicationContext中获取LogApiAspect bean
        LoggerAspect logApiAspect = applicationContext.getBean(LoggerAspect.class);
        // 将GroupHandler添加到logHandlerMap中
        logApiAspect.registerLogHandler(OPERATION_MODULE_RELEASE_GROUP, this);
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
        // 新增发布分组
        if (LogOperationAndModule.ADD_RELEASE_GROUP.equals(operation)) {
            return "";
        }
        // 修改发布分组
        else if (LogOperationAndModule.UPDATE_RELEASE_GROUP.equals(operation)) {
            if (paramsMap.get("dto") instanceof ReleaseGroupDTO) {
                ReleaseGroupDTO dto = (ReleaseGroupDTO) paramsMap.get("dto");
                ReleaseGroupEntity oldEntity = releaseGroupDao.selectById(dto.getId());
                return JSON.toJSONString(oldEntity);
            }
        }
        // 删除发布分组
        else if (LogOperationAndModule.DELETE_RELEASE_GROUP.equals(operation)) {
            String id = String.valueOf(paramsMap.get("id"));
            ReleaseGroupEntity oldEntity = releaseGroupDao.selectById(id);
            return JSON.toJSONString(oldEntity);
        }
        // 发布分组排序
        else if (LogOperationAndModule.UPDATE_RELEASE_GROUP_SORT.equals(operation)) {
            Object voListObj = paramsMap.get("voList");
            if (voListObj instanceof List) {
                List<?> voList = (List<?>) voListObj;
                if (!voList.isEmpty() && voList.get(0) instanceof ReleaseGroupVo) {
                    List<ReleaseGroupVo> releaseGroupVos = releaseConfigServiceImpl.flattenTree((List<ReleaseGroupVo>) voList);
                    List<Integer> idList = releaseGroupVos.stream().map(ReleaseGroupVo::getId).collect(Collectors.toList());

                    List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(
                            new LambdaQueryWrapper<ReleaseGroupEntity>()
                                    .in(ReleaseGroupEntity::getId, idList)
                                    .orderByDesc(ReleaseGroupEntity::getSortOrder));

                    List<ReleaseGroupVo> groupVoList = releaseBaseServiceImpl.buildTree(
                            ConvertUtils.sourceToTarget(groupEntityList, ReleaseGroupVo.class), 0);
                    return JSON.toJSONString(groupVoList);
                }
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

        // 新增发布分组
        if (LogOperationAndModule.ADD_RELEASE_GROUP.equals(operation)) {
            if (Integer.toString(ResultStatusConstant.SUCCESS.getCode()).equals(logCode)) {
                logsDetailVO.setIsDetail("true");
                String remark = "新增发布分组";
                logsDetailVO.setRemark(remark);
                logsDetailVO.setOldData("");
                if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                    ReleaseGroupEntity newEntity = releaseGroupDao.selectById(resultMap.get("data").toString());
                    logsDetailVO.setNewData(JSON.toJSONString(newEntity));
                }
            }
        }
        // 修改发布分组
        else if (LogOperationAndModule.UPDATE_RELEASE_GROUP.equals(operation)) {
            if (Integer.toString(ResultStatusConstant.SUCCESS.getCode()).equals(logCode)) {
                logsDetailVO.setIsDetail("true");
                String remark = "修改发布分组";
                logsDetailVO.setRemark(remark);
                logsDetailVO.setOldData(oldDataJsonString);
                if (!ObjectUtils.isEmpty(resultMap.get("data"))) {
                    ReleaseGroupEntity newEntity = releaseGroupDao.selectById(resultMap.get("data").toString());
                    logsDetailVO.setNewData(JSON.toJSONString(newEntity));
                }
            }
        }
        // 删除发布分组
        else if (LogOperationAndModule.DELETE_RELEASE_GROUP.equals(operation)) {
            if (Integer.toString(ResultStatusConstant.SUCCESS.getCode()).equals(logCode)) {
                logsDetailVO.setIsDetail("true");
                String remark = "删除发布分组";
                logsDetailVO.setRemark(remark);
                logsDetailVO.setOldData(oldDataJsonString);
                logsDetailVO.setNewData("");
            }
        }
        // 发布分组排序
        else if (LogOperationAndModule.UPDATE_RELEASE_GROUP_SORT.equals(operation)) {
            if (Integer.toString(ResultStatusConstant.SUCCESS.getCode()).equals(logCode)) {
                logsDetailVO.setIsDetail("true");
                String remark = "发布分组排序";
                logsDetailVO.setRemark(remark);
                logsDetailVO.setOldData(oldDataJsonString);

                Object dataListObj = resultMap.get("data");
                if (dataListObj instanceof List) {
                    List<?> dataListRaw = (List<?>) dataListObj;
                    if (!dataListRaw.isEmpty() && dataListRaw.get(0) instanceof Integer) {
                        List<Integer> dataList = (List<Integer>) dataListRaw;
                        List<ReleaseGroupEntity> groupEntityList = releaseGroupDao.selectList(
                                new LambdaQueryWrapper<ReleaseGroupEntity>()
                                        .in(ReleaseGroupEntity::getId, dataList)
                                        .orderByDesc(ReleaseGroupEntity::getSortOrder));

                        List<ReleaseGroupVo> groupVoList = releaseBaseServiceImpl.buildTree(
                                ConvertUtils.sourceToTarget(groupEntityList, ReleaseGroupVo.class), 0);
                        logsDetailVO.setNewData(JSON.toJSONString(groupVoList));
                    }
                }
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
